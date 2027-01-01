package tectech.thing.metaTileEntity.multi.bec;

import java.nio.FloatBuffer;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import com.gtnewhorizon.gtnhlib.client.renderer.shader.ShaderProgram;
import com.gtnewhorizon.gtnhlib.client.renderer.vao.IVertexArrayObject;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.CondensateType;
import gregtech.common.render.shader.RenderState;
import gregtech.common.render.shader.ShaderHandle;
import gregtech.common.render.shader.ShaderRecipe;
import gregtech.common.render.shader.Uniform;
import gregtech.common.render.shader.VertexAttribute;
import tectech.Reference;
import tectech.TecTech;
import tectech.rendering.EOH.EOHRenderingUtils;

/**
 * Draws what happens in the vessel of the {@link MTEBECMixer}: the two condensates wind around a core, each with its
 * own look, and the core becomes the product as the recipe progresses.
 */
@SideOnly(Side.CLIENT)
public final class RenderBECMixer {

    private static final ShaderRecipe MIXER = ShaderRecipe.of(Reference.MODID, "becMixer")
        .required("u_Camera", "u_Flow", "u_Level", "u_Merge", "u_Kinds", "u_First", "u_Second", "u_Product")
        .modelUniform("u_ModelMatrix")
        .attribute("a_Position", VertexAttribute.POSITION);
    private static final Uniform CAMERA = MIXER.uniform("u_Camera");
    private static final Uniform FLOW = MIXER.uniform("u_Flow");
    private static final Uniform LEVEL = MIXER.uniform("u_Level");
    private static final Uniform MERGE = MIXER.uniform("u_Merge");
    private static final Uniform KINDS = MIXER.uniform("u_Kinds");
    private static final Uniform FIRST = MIXER.uniform("u_First");
    private static final Uniform SECOND = MIXER.uniform("u_Second");
    private static final Uniform PRODUCT = MIXER.uniform("u_Product");

    // Kinds of substance() in the shader
    private static final int METAL = 0, PLASMA = 1, NEUTRON = 2, COSMIC = 3, RIPPLES = 4, HORIZON = 5, PRISM = 6;

    private static final FloatBuffer VIEW = BufferUtils.createFloatBuffer(16);
    private static final Matrix4f MODEL = new Matrix4f(), INVERSE = new Matrix4f();
    private static final Vector3f EYE = new Vector3f();

    private static ShaderHandle shader;
    private static IVertexArrayObject sphere;

    private RenderBECMixer() {}

    public static void reload() {
        if (shader != null) shader.release();
        if (sphere != null) sphere.delete();
        sphere = null;
        shader = MIXER.bake();
        if (shader.isValid()) sphere = EOHRenderingUtils.buildSphere(shader, 32, 24);
        else TecTech.LOGGER.error("Failed to initialize the BEC Mixer shader");
    }

    /**
     * @param axes    world directions of the A, B and C axes of the structure, one after the other
     * @param x       of the center of the vessel, from the camera, like y and z
     * @param level   from 0 when stopped to 1 when running
     * @param flow    how far the condensates have flowed
     * @param merge   how much of the core has become the product, from 0 to 1
     * @param first   the condensate on the negative A side, null if unknown
     * @param second  the other one
     * @param product color of the fluid that comes out, or -1 for an item
     */
    static void render(float[] axes, float x, float y, float z, float level, float flow, float merge,
        CondensateType first, CondensateType second, int product) {
        if (sphere == null) return;
        final boolean blendWas = GL11.glIsEnabled(GL11.GL_BLEND);
        final boolean depthWas = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        final boolean cullWas = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        final boolean alphaWas = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        final boolean depthMaskWas = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        final long blendFuncWas = RenderState.savedBlendFunc();
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        // Drawn before the glass: the panes in front go over it, and its depth hides those behind
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);

        MODEL.set(axes[0], axes[1], axes[2], 0, axes[3], axes[4], axes[5], 0, axes[6], axes[7], axes[8], 0, x, y, z, 1);
        // The eye is not at the origin in third person
        VIEW.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, VIEW);
        INVERSE.set(VIEW)
            .mul(MODEL)
            .invert()
            .transformPosition(0, 0, 0, EYE);

        int firstColor = color(first), secondColor = color(second);
        shader.use();
        shader.uploadModel(MODEL);
        GL20.glUniform3f(shader.loc(CAMERA), EYE.x, EYE.y, EYE.z);
        GL20.glUniform1f(shader.loc(FLOW), flow);
        GL20.glUniform1f(shader.loc(LEVEL), level * level * (3 - 2 * level));
        GL20.glUniform1f(shader.loc(MERGE), merge);
        GL20.glUniform2f(shader.loc(KINDS), kind(first), kind(second));
        GL20.glUniform3f(shader.loc(FIRST), red(firstColor), green(firstColor), blue(firstColor));
        GL20.glUniform3f(shader.loc(SECOND), red(secondColor), green(secondColor), blue(secondColor));
        if (product == -1) {
            GL20.glUniform4f(
                shader.loc(PRODUCT),
                (red(firstColor) + red(secondColor)) / 2,
                (green(firstColor) + green(secondColor)) / 2,
                (blue(firstColor) + blue(secondColor)) / 2,
                0);
        } else {
            int shown = visible(product);
            GL20.glUniform4f(shader.loc(PRODUCT), red(shown), green(shown), blue(shown), 1);
        }
        // From inside the vessel, over the coils that the core surrounds. Same limit as in the shader
        if (EYE.lengthSquared() < 21) GL11.glDepthRange(0, 0);
        sphere.render();
        GL11.glDepthRange(0, 1);
        ShaderProgram.clear();

        RenderState.restore(GL11.GL_BLEND, blendWas);
        RenderState.restore(GL11.GL_DEPTH_TEST, depthWas);
        RenderState.restore(GL11.GL_CULL_FACE, cullWas);
        RenderState.restore(GL11.GL_ALPHA_TEST, alphaWas);
        GL11.glDepthMask(depthMaskWas);
        RenderState.restoreBlendFunc(blendFuncWas);
    }

    private static int kind(CondensateType type) {
        if (type == null) return METAL;
        return switch (type) {
            case QuarkGluonPlasma, PhononMedium, DimensionallyShiftedSuperfluid -> PLASMA;
            case Neutronium, CosmicNeutronium, MagMatter -> NEUTRON;
            case Universium, Space -> COSMIC;
            case Eternity, Time, SpaceTime -> RIPPLES;
            case Horizon -> HORIZON;
            case ChromaticGlass, StrangeMatter -> PRISM;
            default -> METAL;
        };
    }

    /** That of the fluid, unless it is white or almost black. */
    private static int color(CondensateType type) {
        if (type == null) return 0xFFFFFF;
        return switch (type) {
            case QuarkGluonPlasma -> 0xFFB040;
            case CosmicNeutronium -> 0x7F93B8;
            case Universium -> 0x6A4CFF;
            case Eternity -> 0xFFB978;
            default -> visible(CondensateType.getRenderColor(type.getEntangledFluid()));
        };
    }

    /** The same hue, bright enough to glow. */
    private static int visible(int color) {
        int red = color >> 16 & 0xFF, green = color >> 8 & 0xFF, blue = color & 0xFF;
        int brightest = Math.max(red, Math.max(green, blue));
        if (brightest >= 160) return color;
        if (brightest == 0) return 0xA0A0A0;
        return red * 160 / brightest << 16 | green * 160 / brightest << 8 | blue * 160 / brightest;
    }

    private static float red(int color) {
        return (color >> 16 & 0xFF) / 255F;
    }

    private static float green(int color) {
        return (color >> 8 & 0xFF) / 255F;
    }

    private static float blue(int color) {
        return (color & 0xFF) / 255F;
    }
}
