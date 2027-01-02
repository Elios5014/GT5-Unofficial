package tectech.thing.metaTileEntity.multi.stellar;

import java.nio.FloatBuffer;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.MinecraftForgeClient;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;

import com.gtnewhorizon.gtnhlib.client.renderer.shader.ShaderProgram;
import com.gtnewhorizon.gtnhlib.client.renderer.vao.IVertexArrayObject;

import gregtech.GTMod;
import gregtech.api.casing.Casings;
import gregtech.api.util.GTUtility;
import gregtech.common.config.Client;
import gregtech.common.render.shader.MeshBuilder;
import gregtech.common.render.shader.RenderState;
import gregtech.common.render.shader.ShaderHandle;
import gregtech.common.render.shader.ShaderRecipe;
import gregtech.common.render.shader.Uniform;
import gregtech.common.render.shader.VertexAttribute;
import tectech.Reference;
import tectech.TecTech;
import tectech.rendering.EOH.EOHRenderingUtils;
import tectech.util.StructureVBO;

/** Draws the star, the energy ring, the spacetime grid, and the modules while they are out of their docks. */
public class RenderStellarReactor extends TileEntitySpecialRenderer {

    private static final ShaderRecipe HULL = ShaderRecipe.of(Reference.MODID, "stellarHull")
        .required("u_StarPosition", "u_Up", "u_StarLight", "u_Glow")
        .sampler("u_Texture", 0)
        .modelUniform("u_ModelMatrix")
        .attribute("a_Position", VertexAttribute.POSITION)
        .attribute("a_UV", VertexAttribute.UV);
    private static final Uniform HULL_STAR_POSITION = HULL.uniform("u_StarPosition");
    private static final Uniform HULL_UP = HULL.uniform("u_Up");
    private static final Uniform HULL_STAR_LIGHT = HULL.uniform("u_StarLight");
    private static final Uniform HULL_GLOW = HULL.uniform("u_Glow");

    private static final ShaderRecipe STAR = ShaderRecipe.of(Reference.MODID, "stellarStar")
        .required("u_Time", "u_Hot", "u_Edge", "u_Camera", "u_Agitation", "u_Spots")
        .modelUniform("u_ModelMatrix")
        .attribute("a_Position", VertexAttribute.POSITION);
    private static final Uniform STAR_TIME = STAR.uniform("u_Time");
    private static final Uniform STAR_HOT = STAR.uniform("u_Hot");
    private static final Uniform STAR_EDGE = STAR.uniform("u_Edge");
    private static final Uniform STAR_CAMERA = STAR.uniform("u_Camera");
    private static final Uniform STAR_AGITATION = STAR.uniform("u_Agitation");
    private static final Uniform STAR_SPOTS = STAR.uniform("u_Spots");

    private static final ShaderRecipe FIELD = ShaderRecipe.of(Reference.MODID, "stellarField")
        .required("u_Mode", "u_Time", "u_State", "u_Color", "u_Edge", "u_Shape")
        .modelUniform("u_ModelMatrix")
        .attribute("a_Position", VertexAttribute.POSITION)
        .attribute("a_UV", VertexAttribute.UV);
    private static final Uniform FIELD_MODE = FIELD.uniform("u_Mode");
    private static final Uniform FIELD_TIME = FIELD.uniform("u_Time");
    private static final Uniform FIELD_STATE = FIELD.uniform("u_State");
    private static final Uniform FIELD_COLOR = FIELD.uniform("u_Color");
    private static final Uniform FIELD_EDGE = FIELD.uniform("u_Edge");
    private static final Uniform FIELD_SHAPE = FIELD.uniform("u_Shape");

    private static final ShaderRecipe TOOL = ShaderRecipe.of(Reference.MODID, "stellarCraft")
        .required("u_Camera", "u_Time", "u_Process", "u_Work", "u_Light")
        .modelUniform("u_ModelMatrix")
        .attribute("a_Position", VertexAttribute.POSITION);
    private static final Uniform TOOL_CAMERA = TOOL.uniform("u_Camera");
    private static final Uniform TOOL_TIME = TOOL.uniform("u_Time");
    private static final Uniform TOOL_PROCESS = TOOL.uniform("u_Process");
    private static final Uniform TOOL_WORK = TOOL.uniform("u_Work");
    private static final Uniform TOOL_LIGHT = TOOL.uniform("u_Light");

    // Modes of the field shader
    private static final int RING = 0, SHEET = 1, LATTICE = 2, TETHER = 3, CORONA = 4, ARC = 5;

    /** Blocks for each unit of length in the field shader. */
    private static final float SCALE = 4.07F;
    private static final float ORBIT_RADIUS = StellarFlight.ORBIT_RADIUS, DOCK_RADIUS = 54F,
        DOCK_HEIGHT = -MTEStellarReactor.STAR_ABOVE_DOCKS;
    private static final float NOSE = 13.5F / SCALE;

    // At the maximum mass of Tier I
    private static final float GRID_PULL = 0.35F;
    private static final float RING_BEND = 0.4F;
    private static final Vector3f HOT = new Vector3f(0.95F, 0.99F, 1F);
    private static final Vector3f COLD_EDGE = new Vector3f(1F, 0.32F, 0.06F);
    /** Surface and hot spots of a dwarf star made of one core only: White Dwarf, Black Dwarf, then Universium. */
    private static final Vector3f[] CORE_EDGES = { new Vector3f(0.5F, 0.72F, 1F), new Vector3f(0.85F, 0.38F, 0.02F),
        new Vector3f(0.36F, 0.18F, 1F) };
    private static final Vector3f[] CORE_HOTS = { new Vector3f(0.97F, 0.99F, 1F), new Vector3f(1F, 0.68F, 0.18F),
        new Vector3f(0.72F, 0.62F, 1F) };
    private static final Vector3f WHITE_HOT_EDGE = new Vector3f(0.82F, 0.9F, 1F);
    private static final Vector3f EDGE = new Vector3f(0.05F, 0.58F, 1F);
    private static final Vector3f HOT_EDGE = new Vector3f(0.72F, 0.22F, 1F);
    /** Temperatures of these colors, in megakelvins. */
    private static final float COLD = 20, NORMAL = 80, HOTTEST = 190;
    private static final Vector3f[] TETHER_COLORS = { new Vector3f(0.2F, 0.75F, 0.95F), new Vector3f(0.75F, 0.92F, 1F),
        new Vector3f(1F, 0.45F, 0.15F), new Vector3f(0.4F, 0.45F, 1F), new Vector3f(0.24F, 1F, 0.66F) };
    private static final int UNIVERSIUM = 3;
    /** Part of the flash of a lost star during which it still shrinks. */
    private static final float IMPLOSION = 0.4F;

    private static ShaderHandle hullShader, starShader, fieldShader, toolShader;
    private static IVertexArrayObject sphere, ribbon, sheet, lattice, tether, toolBox;
    /** For a plain module, then for each anchor. */
    private static final IVertexArrayObject[] MODULE_HULLS = new IVertexArrayObject[5],
        MODULE_LIGHTS = new IVertexArrayObject[5];
    /** It turns around the Universium anchor. */
    private static IVertexArrayObject universiumRingHull, universiumRingLights;
    private static boolean ready;

    private final Matrix4f model = new Matrix4f();
    private final Matrix4f inverse = new Matrix4f();
    private final Vector3f vector = new Vector3f();
    private final Vector3f edge = new Vector3f();
    /** Of the surface of the star. */
    private final Vector3f hot = new Vector3f();
    /** Dark spots of a dwarf star, from 0 to 1. */
    private float spots;

    private static boolean warned;

    public static void reload() {
        ready = false;
        release();
        try {
            hullShader = HULL.bake();
            starShader = STAR.bake();
            fieldShader = FIELD.bake();
            toolShader = TOOL.bake();
            if (!hullShader.isValid() || !starShader.isValid() || !fieldShader.isValid() || !toolShader.isValid()) {
                TecTech.LOGGER.error("Failed to initialize Stellar Confinement Reactor shaders");
                release();
                return;
            }
            buildModule(0, StellarReactorShapes.PLAIN_MODULE);
            buildModule(1, StellarReactorShapes.WHITE_DWARF_ANCHOR);
            buildModule(2, StellarReactorShapes.BLACK_DWARF_ANCHOR);
            buildModule(UNIVERSIUM, StellarReactorShapes.UNIVERSIUM_ANCHOR);
            buildModule(4, StellarReactorShapes.STRANGE_MATTER_ANCHOR);
            universiumRingHull = buildHull(StellarReactorShapes.UNIVERSIUM_RING);
            universiumRingLights = buildLights(StellarReactorShapes.UNIVERSIUM_RING);
            sphere = EOHRenderingUtils.buildSphere(starShader, 64, 48);
            ribbon = buildPlane(480, 4, 0);
            tether = buildPlane(48, 8, 0);
            sheet = buildPlane(192, 192, 70);
            lattice = buildLattice();
            toolBox = buildToolBox();
            ready = true;
        } catch (RuntimeException e) {
            TecTech.LOGGER.error("Failed to initialize Stellar Confinement Reactor renderer", e);
            release();
        }
    }

    private static void release() {
        for (ShaderHandle shader : new ShaderHandle[] { hullShader, starShader, fieldShader, toolShader }) {
            if (shader != null) shader.release();
        }
        for (IVertexArrayObject mesh : new IVertexArrayObject[] { sphere, ribbon, sheet, lattice, tether, toolBox,
            universiumRingHull, universiumRingLights }) {
            if (mesh != null) mesh.delete();
        }
        for (int i = 0; i < MODULE_HULLS.length; i++) {
            if (MODULE_HULLS[i] != null) MODULE_HULLS[i].delete();
            if (MODULE_LIGHTS[i] != null) MODULE_LIGHTS[i].delete();
            MODULE_HULLS[i] = MODULE_LIGHTS[i] = null;
        }
        hullShader = starShader = fieldShader = toolShader = null;
        sphere = ribbon = sheet = lattice = tether = toolBox = universiumRingHull = universiumRingLights = null;
    }

    /** The light panels are a mesh of their own, because they glow in the dark. */
    private static void buildModule(int index, String[][] shape) {
        MODULE_HULLS[index] = buildHull(shape);
        MODULE_LIGHTS[index] = buildLights(shape);
    }

    private static IVertexArrayObject buildHull(String[][] shape) {
        StructureVBO hull = map(new StructureVBO(), 'H', Casings.StellarHullPlating);
        map(hull, 'T', Casings.StellarFrameCasing);
        map(hull, 'K', Casings.StellarKeelPlating);
        map(hull, 'V', Casings.StellarVentCasing);
        map(hull, 'B', Casings.ElectromagneticallyIsolatedCasing);
        map(hull, 'C', Casings.CondensateGuidanceCoil);
        map(hull, 'S', Casings.FineStructureConstantManipulator);
        map(hull, 'X', Casings.WhiteDwarfVentCasing);
        map(hull, 'P', Casings.BlackDwarfVentCasing);
        map(hull, 'U', Casings.UniversiumHullPlating);
        map(hull, 'Z', Casings.UniversiumVentCasing);
        map(hull, 'Q', Casings.StrangeMatterHullPlating);
        map(hull, 'N', Casings.StrangeMatterVentCasing);
        return hull.assignStructure(shape)
            .build(hullShader.vertexFormat());
    }

    private static IVertexArrayObject buildLights(String[][] shape) {
        StructureVBO lights = map(new StructureVBO(), 'L', Casings.StellarLightPanel);
        map(lights, 'W', Casings.WhiteDwarfLightPanel);
        map(lights, 'O', Casings.BlackDwarfLightPanel);
        map(lights, 'Y', Casings.UniversiumLightPanel);
        map(lights, 'M', Casings.StrangeMatterLightPanel);
        return lights.assignStructure(shape)
            .build(hullShader.vertexFormat());
    }

    private static StructureVBO map(StructureVBO structure, char letter, Casings casing) {
        Block block = casing.getBlock();
        return structure.addMapping(letter, block, casing.getBlockMeta());
    }

    /** The shader fades the sheet out at a radius of 33. */
    private static final double VISIBLE_SHEET = 33.5;

    /** Flat mesh in the XZ plane. Shapes that only use its UV pass a size of 0. */
    private static IVertexArrayObject buildPlane(int columns, int rows, float size) {
        try (MeshBuilder mesh = MeshBuilder.of(fieldShader, columns * rows * 6)) {
            for (int i = 0; i < columns; i++) {
                for (int j = 0; j < rows; j++) {
                    if (size * Math.hypot((i + 0.5) / columns - 0.5, (j + 0.5) / rows - 0.5) > VISIBLE_SHEET) continue;
                    planeVertex(mesh, (double) i / columns, (double) j / rows, size);
                    planeVertex(mesh, (double) (i + 1) / columns, (double) j / rows, size);
                    planeVertex(mesh, (double) (i + 1) / columns, (double) (j + 1) / rows, size);
                    planeVertex(mesh, (double) i / columns, (double) (j + 1) / rows, size);
                }
            }
            return mesh.build();
        }
    }

    private static void planeVertex(MeshBuilder mesh, double u, double v, float size) {
        mesh.vertex((u - 0.5) * size, 0, (v - 0.5) * size, u, v);
    }

    /** Lines along the three axes, each made of two crossed strips. */
    private static IVertexArrayObject buildLattice() {
        final int cells = 5, segments = 40;
        final double spacing = 3.5, half = cells * spacing, thickness = 0.012;
        try (MeshBuilder mesh = MeshBuilder.of(fieldShader, (2 * cells + 1) * (2 * cells + 1) * segments * 36)) {
            double[] from = new double[3];
            for (int i = -cells; i <= cells; i++) {
                for (int j = -cells; j <= cells; j++) {
                    if (Math.hypot(i, j) > cells + 0.2) continue;
                    for (int axis = 0; axis < 3; axis++) {
                        for (int k = 0; k < segments; k++) {
                            for (int strip = 1; strip <= 2; strip++) {
                                for (int corner = 0; corner < 4; corner++) {
                                    int end = corner == 1 || corner == 2 ? 1 : 0;
                                    from[axis] = -half + 2 * half * (k + end) / segments;
                                    from[(axis + 1) % 3] = (i + 0.5) * spacing;
                                    from[(axis + 2) % 3] = (j + 0.5) * spacing;
                                    from[(axis + strip) % 3] += corner < 2 ? -thickness : thickness;
                                    mesh.vertex(from[0], from[1], from[2], 0, 0);
                                }
                            }
                        }
                    }
                }
            }
            return mesh.build();
        }
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        if (!(tile instanceof TileEntityStellarReactor reactor)) return;
        // The glows come after the translucent blocks of the world, or those behind would cover them
        boolean glows = MinecraftForgeClient.getRenderPass() == 1;
        if (!glows) StellarSounds.hum(reactor);
        if (!ready) {
            if (!warned) GTUtility.sendChatTrans(Minecraft.getMinecraft().thePlayer, "tt.stellar_reactor.no_shaders");
            warned = true;
            return;
        }

        float lift = reactor.lift(partialTicks);
        float power = reactor.power(partialTicks);
        float orbit = reactor.orbit(partialTicks);
        double mass = reactor.mass(partialTicks);
        float stress = reactor.stress(partialTicks);
        // The surface gets restless from 30%, and flares leap out from 70%
        float agitation = ramp(stress, 0.25F, 0.8F);
        float flare = ramp(stress, 0.65F, 0.85F);
        setColors(reactor.isStar() ? reactor.mix() : 0, reactor.temperature());
        // An overheating Tier I core turns white
        if (!reactor.isStar()) edge.lerp(WHITE_HOT_EDGE, agitation);
        // Twice as strong for the heaviest dwarf star
        float strength = (float) (0.5 + 0.5 * Math.min(1, mass) + Math.log10(Math.max(1, mass)));
        float starRadius = (float) StellarTier.radius(mass) / SCALE * power;
        float time = GTMod.clientProxy()
            .getAnimationRenderTicks() / 20F;
        float cx = (float) x + 0.5F, cy = (float) y + 0.5F, cz = (float) z + 0.5F;
        // A lost star shrinks onto itself, then bursts
        float collapse = reactor.collapseProgress(partialTicks);
        float lostRadius = reactor.collapseRadius() / SCALE * power;
        if (collapse < IMPLOSION) {
            float done = collapse / IMPLOSION;
            starRadius = lostRadius * (1 - done * done * done);
            edge.set(WHITE_HOT_EDGE);
            agitation = flare = 1;
        }

        final boolean blendWas = GL11.glIsEnabled(GL11.GL_BLEND);
        final boolean depthWas = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        final boolean cullWas = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        final boolean alphaWas = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        final boolean depthMaskWas = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        final long blendFuncWas = RenderState.savedBlendFunc();

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_CULL_FACE);

        if (!glows) {
            renderModules(reactor, cx, cy, cz, lift, power, orbit, time, partialTicks);
            if (power > 0 && starRadius > 0) renderStar(cx, cy, cz, starRadius, hot, time, agitation);
        } else if (power > 0) {
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
            renderFields(reactor, cx, cy, cz, lift, power, orbit, time, strength, starRadius, flare, partialTicks);
            if (collapse >= IMPLOSION && collapse < 1) renderBurst(cx, cy, cz, power, lostRadius, collapse);
        }
        ShaderProgram.clear();

        RenderState.restore(GL11.GL_BLEND, blendWas);
        RenderState.restore(GL11.GL_DEPTH_TEST, depthWas);
        RenderState.restore(GL11.GL_CULL_FACE, cullWas);
        RenderState.restore(GL11.GL_ALPHA_TEST, alphaWas);
        GL11.glDepthMask(depthMaskWas);
        RenderState.restoreBlendFunc(blendFuncWas);
    }

    /** Orange, then blue, then violet. */
    private void setEdgeColor(float temperature) {
        if (temperature < NORMAL) {
            COLD_EDGE.lerp(EDGE, Math.max(0, (temperature - COLD) / (NORMAL - COLD)), edge);
        } else {
            EDGE.lerp(HOT_EDGE, Math.min(1, (temperature - NORMAL) / (HOTTEST - NORMAL)), edge);
        }
    }

    private static float ramp(float value, float from, float to) {
        return Math.max(0, Math.min(1, (value - from) / (to - from)));
    }

    /**
     * The colors of the star.
     *
     * @param mix of a dwarf star, see {@link TileEntityStellarReactor#mix()}, or 0 for a Tier I core
     */
    private void setColors(int mix, float temperature) {
        if (mix == 0) {
            setEdgeColor(temperature);
            hot.set(HOT);
            spots = 0;
            return;
        }
        edge.zero();
        hot.zero();
        float total = 0;
        for (int i = 0; i < CORE_EDGES.length; i++) {
            float share = share(mix, i);
            // Squared, so that the largest share clearly sets the color
            float weight = (share - 0.15F) * (share - 0.15F);
            total += weight;
            edge.add(CORE_EDGES[i].x * weight, CORE_EDGES[i].y * weight, CORE_EDGES[i].z * weight);
            hot.add(CORE_HOTS[i].x * weight, CORE_HOTS[i].y * weight, CORE_HOTS[i].z * weight);
        }
        edge.div(total);
        hot.div(total);
        spots = ramp(share(mix, DwarfStar.BLACK), 0.25F, 0.55F);
    }

    private static float share(int mix, int core) {
        return (mix >> 8 * (2 - core) & 255) / 100F;
    }

    /** Moves the model matrix to a module, with +Z towards the star. */
    private void placeModule(int index, float cx, float cy, float cz, float lift, float orbit, float lead, float time) {
        float approach = StellarFlight.approach(lift);
        double angle = index * Math.PI / 2 + orbit + lead * approach;
        float latitude = StellarFlight.latitude(index, orbit);
        float radius = DOCK_RADIUS + (ORBIT_RADIUS * (float) Math.cos(latitude) - DOCK_RADIUS) * approach;
        float bob = (float) Math.sin(time * 0.7 + index * 1.7) * 1.3F * lift;
        float height = DOCK_HEIGHT * (1 - StellarFlight.climb(lift))
            + ORBIT_RADIUS * (float) Math.sin(latitude) * approach
            + bob;
        float px = (float) Math.cos(angle) * radius;
        float pz = (float) Math.sin(angle) * radius;
        // Level in the dock, pointed at the star in orbit
        model.translation(cx + px, cy + height, cz + pz)
            .rotateTowards(-px, -height * lift, -pz, 0, 1, 0);
    }

    private void renderModules(TileEntityStellarReactor reactor, float cx, float cy, float cz, float lift, float power,
        float orbit, float time, float partialTicks) {
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        bindTexture(TextureMap.locationBlocksTexture);
        hullShader.use();
        GL20.glUniform4f(hullShader.loc(HULL_STAR_LIGHT), edge.x, edge.y, edge.z, power * 1.6F);
        for (int i = 0; i < 4; i++) {
            placeModule(i, cx, cy, cz, lift, orbit, reactor.lead(reactor.module(i), partialTicks), time);
            // StructureVBO lays the depth of a shape along X, and is one block too high
            model.rotateY((float) -Math.PI / 2)
                .translate(0, -1, 0);
            int type = reactor.module(i);
            renderHull(MODULE_HULLS[type], MODULE_LIGHTS[type], cx, cy, cz);
            if (type == UNIVERSIUM) {
                // Around the axis of the module, and straight again when it lands
                model.translate(0, 1, 0)
                    .rotateX((float) Math.IEEEremainder(0.35 * time, 2 * Math.PI) * lift)
                    .translate(0, -1, 0);
                renderHull(universiumRingHull, universiumRingLights, cx, cy, cz);
            }
        }
    }

    private void renderHull(IVertexArrayObject hull, IVertexArrayObject lights, float cx, float cy, float cz) {
        hullShader.uploadModel(model);
        model.invert(inverse);
        inverse.transformPosition(cx, cy, cz, vector);
        GL20.glUniform3f(hullShader.loc(HULL_STAR_POSITION), vector.x, vector.y, vector.z);
        inverse.transformDirection(0, 1, 0, vector);
        GL20.glUniform3f(hullShader.loc(HULL_UP), vector.x, vector.y, vector.z);

        GL20.glUniform1f(hullShader.loc(HULL_GLOW), 0);
        hull.render();
        GL20.glUniform1f(hullShader.loc(HULL_GLOW), 1);
        lights.render();
    }

    private static final Vector3f ALARM = new Vector3f(1F, 0.05F, 0.02F);
    private static final FloatBuffer VIEW_BUFFER = BufferUtils.createFloatBuffer(16);
    private static final RenderStellarReactor HOLOGRAM = new RenderStellarReactor();

    /** The color of a dwarf star as 0xRRGGBB, for the plain disk that replaces it without shaders. */
    static int dwarfColor(int mix) {
        HOLOGRAM.setColors(mix, 0);
        Vector3f color = HOLOGRAM.edge;
        return (int) (color.x * 255) << 16 | (int) (color.y * 255) << 8 | (int) (color.z * 255);
    }

    /**
     * The star alone, for the hologram of the control room. The caller restores the GL state.
     *
     * @param radius in blocks
     * @param mix    of a dwarf star, or 0
     * @param alarm  how red it is, from 0 to 1
     * @return false without shaders
     */
    static boolean drawStar(float x, float y, float z, float radius, int mix, float temperature, float alarm,
        float time) {
        if (!ready) return false;
        HOLOGRAM.setColors(mix, temperature);
        HOLOGRAM.edge.lerp(ALARM, alarm);
        HOLOGRAM.hot.lerp(ALARM, alarm);
        HOLOGRAM.renderStar(x, y, z, radius / SCALE, HOLOGRAM.hot, time, 0);
        ShaderProgram.clear();
        return true;
    }

    /** A box of 11 blocks, seen from the inside so that the camera may enter it. */
    private static IVertexArrayObject buildToolBox() {
        try (MeshBuilder mesh = MeshBuilder.of(toolShader, 36)) {
            for (int axis = 0; axis < 3; axis++) {
                for (int side = 0; side < 2; side++) {
                    for (int corner = 0; corner < 4; corner++) {
                        // The order of the corners decides which face is the front one
                        int at = side == 0 ? corner : 3 - corner;
                        double[] point = new double[3];
                        point[axis] = side;
                        point[(axis + 1) % 3] = at == 1 || at == 2 ? 1 : 0;
                        point[(axis + 2) % 3] = at >= 2 ? 1 : 0;
                        mesh.vertex(11 * point[0] - 5.5, 11 * point[1], 11 * point[2] - 5.5, 0, 0);
                    }
                }
            }
            return mesh.build();
        }
    }

    /**
     * The tool of a craft module.
     *
     * @param yaw   from south to the back of the module, in radians
     * @param time  how far the tool has turned, in seconds of work
     * @param work  from 0 when it waits to 1 when it works
     * @param light of the world around it, from 0 to 1
     */
    static void drawTool(float x, float y, float z, float yaw, int process, float time, float work, float light) {
        if (!ready) return;
        final boolean blendWas = GL11.glIsEnabled(GL11.GL_BLEND);
        final boolean depthWas = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
        final boolean cullWas = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        final boolean alphaWas = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
        final boolean depthMaskWas = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);

        Matrix4f model = HOLOGRAM.model.translation(x, y, z)
            .rotateY(yaw);
        // The eye is not at the origin in third person
        VIEW_BUFFER.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, VIEW_BUFFER);
        Vector3f camera = HOLOGRAM.inverse.set(VIEW_BUFFER)
            .mul(model)
            .invert()
            .transformPosition(0, 0, 0, HOLOGRAM.vector);
        toolShader.use();
        toolShader.uploadModel(model);
        GL20.glUniform3f(toolShader.loc(TOOL_CAMERA), camera.x, camera.y, camera.z);
        GL20.glUniform1f(toolShader.loc(TOOL_TIME), time);
        GL20.glUniform1f(toolShader.loc(TOOL_PROCESS), process);
        GL20.glUniform1f(toolShader.loc(TOOL_WORK), work);
        GL20.glUniform1f(toolShader.loc(TOOL_LIGHT), light);
        toolBox.render();
        ShaderProgram.clear();

        RenderState.restore(GL11.GL_BLEND, blendWas);
        RenderState.restore(GL11.GL_DEPTH_TEST, depthWas);
        RenderState.restore(GL11.GL_CULL_FACE, cullWas);
        RenderState.restore(GL11.GL_ALPHA_TEST, alphaWas);
        GL11.glDepthMask(depthMaskWas);
    }

    private void renderStar(float cx, float cy, float cz, float starRadius, Vector3f hot, float time, float agitation) {
        model.translation(cx, cy, cz)
            .scale(starRadius * SCALE);
        starShader.use();
        starShader.uploadModel(model);
        model.invert(inverse);
        inverse.transformPosition(0, 0, 0, vector);
        GL20.glUniform3f(starShader.loc(STAR_CAMERA), vector.x, vector.y, vector.z);
        GL20.glUniform1f(starShader.loc(STAR_TIME), time);
        GL20.glUniform3f(starShader.loc(STAR_HOT), hot.x, hot.y, hot.z);
        GL20.glUniform3f(starShader.loc(STAR_EDGE), edge.x, edge.y, edge.z);
        GL20.glUniform1f(starShader.loc(STAR_AGITATION), agitation);
        GL20.glUniform1f(starShader.loc(STAR_SPOTS), spots);
        sphere.render();
    }

    private void renderFields(TileEntityStellarReactor reactor, float cx, float cy, float cz, float lift, float power,
        float orbit, float time, float strength, float starRadius, float flare, float partialTicks) {
        fieldShader.use();
        GL20.glUniform1f(fieldShader.loc(FIELD_TIME), time);
        GL20.glUniform4f(
            fieldShader.loc(FIELD_STATE),
            GRID_PULL * strength * power,
            RING_BEND * strength,
            power,
            starRadius);
        GL20.glUniform3f(fieldShader.loc(FIELD_EDGE), edge.x, edge.y, edge.z);

        if (Client.render.renderStellarReactorGrid) {
            model.translation(cx, cy, cz)
                .scale(SCALE);
            renderField(SHEET, sheet, HOT, 0, 0, 0);
            renderField(LATTICE, lattice, HOT, 0, 0, 0);
        }

        // Flares make the ring shake
        float shake = 0.2F * flare;
        model.translation(cx + shake * (float) Math.sin(time * 37), cy + shake * (float) Math.sin(time * 47), cz)
            .rotateY(-orbit)
            .scale(SCALE);
        renderField(RING, ribbon, vector.set(0.05F, 0.58F, 0.82F), 1.25F, 0, 0.5F);
        renderField(RING, ribbon, vector.set(0.35F, 0.2F, 1F), 0.34F, 3.2F, -0.8F);
        renderField(RING, ribbon, vector.set(0.1F, 0.75F, 1F), 0.26F, 6.4F, 1.1F);

        for (int i = 0; i < 4; i++) {
            placeModule(i, cx, cy, cz, lift, orbit, reactor.lead(reactor.module(i), partialTicks), time);
            model.scale(SCALE);
            float length = ORBIT_RADIUS / SCALE - NOSE - starRadius * 0.92F;
            renderField(TETHER, tether, TETHER_COLORS[reactor.module(i)], NOSE, length, 0.2F);
        }

        renderArcs(reactor, cx, cy, cz, time);

        faceCamera(cx, cy, cz);
        renderField(CORONA, tether, HOT, flare, 0, 0);
    }

    /** From the star to the craft modules that it feeds, in its color, and brighter for the fast ones. */
    private void renderArcs(TileEntityStellarReactor reactor, float cx, float cy, float cz, float time) {
        reactor.fadeFeeds(time);
        for (int i = 0; i < 4; i++) {
            float strength = reactor.feedStrength(i);
            if (strength < 0.01F) continue;
            float[] end = StellarModuleShapes.receiver(reactor.feedProcess(i).shape);
            model.translation(cx, cy, cz)
                .rotateY((float) Math.PI / 2 * (1 - i))
                .scale(SCALE);
            float distance = MTEStellarReactor.METALWORKS_DISTANCE - StellarModuleShapes.C + end[2];
            // The lowest layer of a module is two blocks under the controller of the reactor
            float drop = -MTEStellarReactor.STAR_B + 2.5F - end[1];
            // Dim ones appear at once, and the fast ones are brighter
            edge.mul(Math.min(1, 6 * strength) * (0.5F + 0.9F * strength), vector);
            for (int strand = 0; strand < 3; strand++) {
                renderField(
                    ARC,
                    tether,
                    vector,
                    distance / SCALE,
                    drop / SCALE,
                    (StellarModuleShapes.A - end[0]) / SCALE,
                    strand);
            }
        }
    }

    private void faceCamera(float cx, float cy, float cz) {
        model.translation(cx, cy, cz)
            .rotateTowards(-cx, -cy, -cz, 0, 1, 0)
            .scale(SCALE);
    }

    /** The flash of a lost star, after its implosion. */
    private void renderBurst(float cx, float cy, float cz, float power, float radius, float collapse) {
        float spread = (collapse - IMPLOSION) / (1 - IMPLOSION);
        float fade = 1 - spread;
        GL20.glUniform4f(fieldShader.loc(FIELD_STATE), 0, 0, power * fade, radius * (0.3F + 1.2F * spread));
        GL20.glUniform3f(fieldShader.loc(FIELD_EDGE), WHITE_HOT_EDGE.x, WHITE_HOT_EDGE.y, WHITE_HOT_EDGE.z);
        faceCamera(cx, cy, cz);
        renderField(CORONA, tether, HOT, 0, fade, 0);
    }

    private void renderField(int mode, IVertexArrayObject mesh, Vector3f color, float shapeX, float shapeY,
        float shapeZ) {
        renderField(mode, mesh, color, shapeX, shapeY, shapeZ, 0);
    }

    private void renderField(int mode, IVertexArrayObject mesh, Vector3f color, float shapeX, float shapeY,
        float shapeZ, float shapeW) {
        fieldShader.uploadModel(model);
        GL20.glUniform1f(fieldShader.loc(FIELD_MODE), mode);
        GL20.glUniform3f(fieldShader.loc(FIELD_COLOR), color.x, color.y, color.z);
        GL20.glUniform4f(fieldShader.loc(FIELD_SHAPE), shapeX, shapeY, shapeZ, shapeW);
        mesh.render();
    }
}
