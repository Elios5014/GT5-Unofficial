package tectech.thing.block;

import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

import com.gtnewhorizon.gtnhlib.client.renderer.vao.IVertexArrayObject;
import com.gtnewhorizon.gtnhlib.client.renderer.vao.VAOManager;

import gregtech.GTLoggers;
import gregtech.common.render.shader.MeshBuilder;
import gregtech.common.render.shader.RenderState;
import gregtech.common.render.shader.ShaderHandle;
import gregtech.common.render.shader.ShaderRecipe;
import gregtech.common.render.shader.Uniform;
import gregtech.common.render.shader.VertexAttribute;
import tectech.Reference;

public final class RenderStellarPrototype extends TileEntitySpecialRenderer {

    private static final boolean FORCE_FALLBACK = Boolean.getBoolean("gt.render.stellar.forceFallback");
    private static final ShaderRecipe STELLAR = ShaderRecipe.of(Reference.MODID, "stellarPrototype")
        .required("u_Time", "u_Instability", "u_Phase")
        .modelUniform("u_ModelMatrix")
        .attribute("a_Position", VertexAttribute.POSITION)
        .attribute("a_UV", VertexAttribute.UV);
    private static final Uniform TIME = STELLAR.uniform("u_Time");
    private static final Uniform INSTABILITY = STELLAR.uniform("u_Instability");
    private static final Uniform PHASE = STELLAR.uniform("u_Phase");

    private static ShaderHandle shader;
    private static IVertexArrayObject quad;
    private static boolean shaderDrawFailed;
    private final Matrix4f model = new Matrix4f();
    private final StellarPrototypeFallback fallback = new StellarPrototypeFallback();

    public static void reload() {
        releaseShader();
        shaderDrawFailed = false;
        if (FORCE_FALLBACK || !GLContext.getCapabilities().OpenGL20) return;

        int arrayBuffer = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        try {
            shader = STELLAR.bake();
            if (!shader.isValid()) return;
            try (MeshBuilder mesh = MeshBuilder.of(shader, 6)) {
                mesh.vertex(-1, -1, 0, 0, 0);
                mesh.vertex(1, -1, 0, 1, 0);
                mesh.vertex(1, 1, 0, 1, 1);
                mesh.vertex(-1, 1, 0, 0, 1);
                quad = mesh.build();
            }
        } catch (RuntimeException e) {
            releaseShader();
            GTLoggers.GT_SHADER_LOGGER.warn("Stellar prototype shader setup failed; using geometry fallback", e);
        } finally {
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, arrayBuffer);
        }
    }

    private static void releaseShader() {
        if (quad != null) {
            quad.delete();
            quad = null;
        }
        if (shader != null) {
            shader.release();
            shader = null;
        }
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTick) {
        if (!(tile instanceof TileEntityStellarPrototype star) || !star.visible() || !tile.hasWorldObj()) return;
        float time = (tile.getWorldObj().getTotalWorldTime() % 160 + partialTick) * (float) (Math.PI / 80);
        float instability = star.instability();
        float collapse = star.collapse(partialTick);
        float dark = smoothStep(0.13F, 0.23F, collapse);
        float growth = smoothStep(0.21F, 1, collapse);
        float radius = 0.34F - 0.24F * smoothStep(0, 0.18F, collapse) + 0.20F * growth;
        boolean tidal = star.isTidal();
        float yOffset = tidal ? 6.5F : 3.2F;
        float zOffset = tidal ? -12.5F : 0.5F;

        RenderManager camera = RenderManager.instance;
        model.translation((float) x + 0.5F, (float) y + yOffset, (float) z + zOffset)
            .rotateY((float) Math.toRadians(180 - camera.playerViewY))
            .rotateX((float) Math.toRadians(-camera.playerViewX))
            .scale(3);

        boolean gl20 = GLContext.getCapabilities().OpenGL20;
        int program = gl20 ? GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM) : 0;
        int vao = VAOManager.VAO == null ? 0 : VAOManager.VAO.getCurrentBinding();
        boolean vbo = GLContext.getCapabilities().OpenGL15;
        int arrayBuffer = vbo ? GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING) : 0;
        boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        boolean alphaTest = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        boolean depthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int depthFunc = GL11.glGetInteger(GL11.GL_DEPTH_FUNC);
        long blendFunc = RenderState.savedBlendFunc();
        int equationRgb = GL11.glGetInteger(GL14.GL_BLEND_EQUATION);
        int equationAlpha = gl20 ? GL11.glGetInteger(GL20.GL_BLEND_EQUATION_ALPHA) : equationRgb;
        try {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            GL11.glDepthMask(false);
            GL14.glBlendEquation(GL14.GL_FUNC_ADD);
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE,
                GL11.GL_ONE_MINUS_SRC_ALPHA);
            if (tidal) {
                useGeometry(gl20, vbo);
                fallback.renderTidal(x + 0.5, y + yOffset, z + zOffset, time, star.mass(partialTick), instability, dark);
            }
            if (quad != null && !shaderDrawFailed) {
                try {
                    shader.use();
                    shader.uploadModel(model);
                    GL20.glUniform1f(shader.loc(TIME), time);
                    GL20.glUniform1f(shader.loc(INSTABILITY), instability);
                    GL20.glUniform4f(shader.loc(PHASE), radius, dark, growth, collapse);
                    quad.render();
                    return;
                } catch (RuntimeException e) {
                    shaderDrawFailed = true;
                    GTLoggers.GT_SHADER_LOGGER.warn("Stellar prototype shader draw failed; using geometry fallback", e);
                }
            }
            useGeometry(gl20, vbo);
            fallback.render(model, time, instability, radius, dark, growth, collapse);
        } finally {
            if (gl20) GL20.glUseProgram(program);
            if (VAOManager.VAO != null) VAOManager.VAO.glBindVertexArray(vao);
            if (vbo) GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, arrayBuffer);
            if (gl20) GL20.glBlendEquationSeparate(equationRgb, equationAlpha);
            else GL14.glBlendEquation(equationRgb);
            RenderState.restoreBlendFunc(blendFunc);
            RenderState.restore(GL11.GL_BLEND, blend);
            RenderState.restore(GL11.GL_DEPTH_TEST, depth);
            RenderState.restore(GL11.GL_CULL_FACE, cull);
            RenderState.restore(GL11.GL_ALPHA_TEST, alphaTest);
            GL11.glDepthFunc(depthFunc);
            GL11.glDepthMask(depthMask);
        }
    }

    private static void useGeometry(boolean gl20, boolean vbo) {
        if (gl20) GL20.glUseProgram(0);
        if (VAOManager.VAO != null) VAOManager.VAO.glBindVertexArray(0);
        if (vbo) GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
    }

    static float smoothStep(float start, float end, float value) {
        float t = Math.max(0, Math.min(1, (value - start) / (end - start)));
        return t * t * (3 - 2 * t);
    }
}
