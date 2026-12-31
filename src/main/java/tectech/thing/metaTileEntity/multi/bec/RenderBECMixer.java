package tectech.thing.metaTileEntity.multi.bec;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Draws what happens in the vessel of the {@link MTEBECMixer}: a stream from each BEC hatch, which swirls into a
 * glowing core. Positions are in the axes of the structure, from the center of the vessel.
 */
@SideOnly(Side.CLIENT)
final class RenderBECMixer {

    /** The conduits of the hatches end here, and the glass is not closer than this. */
    private static final float MOUTH = 4.5F;
    private static final float CORE_END = 1.9F;
    private static final int SEGMENTS = 48, STRANDS = 3;
    /** The smallest one covers the coils in the middle of the vessel. */
    private static final float[] SHELLS = { 2.35F, 2.7F, 3.15F };
    private static final int[] SHELL_ALPHA = { 130, 65, 30 };
    private static final int LATITUDES = 16, LONGITUDES = 32;
    /** Unit sphere, three values for each point. */
    private static final float[] SPHERE = new float[(LATITUDES + 1) * (LONGITUDES + 1) * 3];
    /** The strand being drawn. */
    private static final float[] PATH = new float[(SEGMENTS + 1) * 3];

    static {
        int i = 0;
        for (int latitude = 0; latitude <= LATITUDES; latitude++) {
            double polar = Math.PI * latitude / LATITUDES;
            for (int longitude = 0; longitude <= LONGITUDES; longitude++) {
                double angle = 2 * Math.PI * longitude / LONGITUDES;
                SPHERE[i++] = (float) (Math.sin(polar) * Math.cos(angle));
                SPHERE[i++] = (float) Math.cos(polar);
                SPHERE[i++] = (float) (Math.sin(polar) * Math.sin(angle));
            }
        }
    }

    private RenderBECMixer() {}

    /**
     * @param axes   world directions of the A, B and C axes of the structure, one after the other
     * @param x      of the center of the vessel, from the camera, like y and z
     * @param level  from 0 when stopped to 1 when running
     * @param phase  of the swirl, in radians
     * @param colors of the stream on the negative A side, of the other one, and of the output
     */
    static void render(float[] axes, float x, float y, float z, float level, float phase, int[] colors) {
        float fade = level * level * (3 - 2 * level);
        float lastLightX = OpenGlHelper.lastBrightnessX;
        float lastLightY = OpenGlHelper.lastBrightnessY;

        GL11.glPushMatrix();
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_CURRENT_BIT
                | GL11.GL_LIGHTING_BIT);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_BLEND);
        // Light only adds up, so the order does not matter
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE, GL11.GL_ZERO);
        GL11.glShadeModel(GL11.GL_SMOOTH);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);

        // To the frame of the structure. The camera moves into it too.
        float a = -(x * axes[0] + y * axes[1] + z * axes[2]);
        float b = -(x * axes[3] + y * axes[4] + z * axes[5]);
        float c = -(x * axes[6] + y * axes[7] + z * axes[8]);
        GL11.glTranslatef(x, y, z);
        int output = glow(colors[2]);
        int[] sides = { glow(colors[0]), glow(colors[1]) };
        int[] threads = { mix(sides[0], 0xFFFFFF, 0.3F), mix(sides[1], 0xFFFFFF, 0.3F) };
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        for (int side = 0; side < 2; side++) {
            for (int strand = 0; strand < STRANDS; strand++) {
                trace(axes, side, strand, phase);
                // A wide soft glow, then a thin bright thread
                ribbon(tessellator, axes, a, b, c, 0.45F, sides[side], output, level, 45 * fade, phase);
                ribbon(tessellator, axes, a, b, c, 0.1F, threads[side], output, level, 150 * fade, phase);
            }
        }
        for (int i = 0; i < SHELLS.length; i++) {
            float breath = 1 + 0.03F * (float) Math.sin(phase * 2 + i * 2);
            float radius = SHELLS[i] * (0.6F + 0.4F * fade) * breath;
            shell(tessellator, axes, a, b, c, radius, output, SHELL_ALPHA[i] * fade, i % 2 == 0 ? phase : -phase);
        }
        tessellator.draw();

        GL11.glPopAttrib();
        GL11.glPopMatrix();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastLightX, lastLightY);
    }

    /** Fills {@link #PATH}: straight out of the conduit, then around the core, twisted with the other strands. */
    private static void trace(float[] axes, int side, int strand, float phase) {
        for (int i = 0; i <= SEGMENTS; i++) {
            float s = (float) i / SEGMENTS;
            double angle = side * Math.PI + 1.6 * Math.PI * s * s;
            double twist = 9 * s - phase * 2 + strand * 2 * Math.PI / STRANDS;
            double spread = 0.35 * Math.sin(Math.PI * s);
            double radius = MOUTH + (CORE_END - MOUTH) * s + spread * Math.cos(twist);
            // The first stream comes from the negative side
            PATH[3 * i] = (float) (-radius * Math.cos(angle));
            PATH[3 * i + 1] = (float) (radius * Math.sin(angle));
            PATH[3 * i + 2] = (float) (spread * Math.sin(twist));
        }
    }

    /**
     * A strip along {@link #PATH} which faces the camera at (a, b, c), with waves running towards the core. It only
     * reaches the core when the machine runs at full level.
     */
    private static void ribbon(Tessellator tessellator, float[] axes, float a, float b, float c, float width, int color,
        int output, float level, float alpha, float phase) {
        float previousA = 0, previousB = 0, previousC = 0, previousSideA = 0, previousSideB = 0, previousSideC = 0;
        int previousColor = 0, previousAlpha = 0;
        int last = (int) (level * SEGMENTS);
        for (int i = 0; i <= last; i++) {
            float s = (float) i / SEGMENTS;
            float pa = PATH[3 * i], pb = PATH[3 * i + 1], pc = PATH[3 * i + 2];
            int next = 3 * Math.min(SEGMENTS, i + 1), before = 3 * Math.max(0, i - 1);
            float ta = PATH[next] - PATH[before];
            float tb = PATH[next + 1] - PATH[before + 1];
            float tc = PATH[next + 2] - PATH[before + 2];
            float va = a - pa, vb = b - pb, vc = c - pc;
            float sa = tb * vc - tc * vb, sb = tc * va - ta * vc, sc = ta * vb - tb * va;
            float length = (float) Math.sqrt(sa * sa + sb * sb + sc * sc);
            float scale = length > 1e-5F ? width * (1 - 0.4F * s) / length : 0;
            sa *= scale;
            sb *= scale;
            sc *= scale;
            float wave = 0.65F + 0.35F * (float) Math.sin(22 * s - phase * 5);
            int tint = mix(color, output, s * s * s);
            int opacity = (int) (alpha * wave);
            if (i > 0) {
                tessellator.setColorRGBA_I(previousColor, previousAlpha);
                vertex(
                    tessellator,
                    axes,
                    previousA - previousSideA,
                    previousB - previousSideB,
                    previousC - previousSideC);
                vertex(
                    tessellator,
                    axes,
                    previousA + previousSideA,
                    previousB + previousSideB,
                    previousC + previousSideC);
                tessellator.setColorRGBA_I(tint, opacity);
                vertex(tessellator, axes, pa + sa, pb + sb, pc + sc);
                vertex(tessellator, axes, pa - sa, pb - sb, pc - sc);
            }
            previousA = pa;
            previousB = pb;
            previousC = pc;
            previousSideA = sa;
            previousSideB = sb;
            previousSideC = sc;
            previousColor = tint;
            previousAlpha = opacity;
        }
    }

    /** A sphere which fades towards its outline, with two bands turning around the B axis. */
    private static void shell(Tessellator tessellator, float[] axes, float a, float b, float c, float radius, int color,
        float alpha, float phase) {
        for (int latitude = 0; latitude < LATITUDES; latitude++) {
            for (int longitude = 0; longitude < LONGITUDES; longitude++) {
                int point = latitude * (LONGITUDES + 1) + longitude;
                glowVertex(tessellator, axes, point, a, b, c, radius, color, alpha, phase);
                glowVertex(tessellator, axes, point + 1, a, b, c, radius, color, alpha, phase);
                glowVertex(tessellator, axes, point + LONGITUDES + 2, a, b, c, radius, color, alpha, phase);
                glowVertex(tessellator, axes, point + LONGITUDES + 1, a, b, c, radius, color, alpha, phase);
            }
        }
    }

    private static void glowVertex(Tessellator tessellator, float[] axes, int point, float a, float b, float c,
        float radius, int color, float alpha, float phase) {
        float na = SPHERE[3 * point], nb = SPHERE[3 * point + 1], nc = SPHERE[3 * point + 2];
        float va = a - na * radius, vb = b - nb * radius, vc = c - nc * radius;
        float facing = (na * va + nb * vb + nc * vc) / (float) Math.sqrt(va * va + vb * vb + vc * vc);
        // The far half stays dark
        facing = Math.max(0, facing);
        float band = 0.75F
            + 0.25F * (float) Math.sin(2 * Math.PI * 3 * (point % (LONGITUDES + 1)) / LONGITUDES + 4 * nb - 2 * phase);
        tessellator.setColorRGBA_I(color, (int) (alpha * facing * facing * band));
        vertex(tessellator, axes, na * radius, nb * radius, nc * radius);
    }

    private static void vertex(Tessellator tessellator, float[] axes, float a, float b, float c) {
        tessellator.addVertex(
            a * axes[0] + b * axes[3] + c * axes[6],
            a * axes[1] + b * axes[4] + c * axes[7],
            a * axes[2] + b * axes[5] + c * axes[8]);
    }

    /** The same hue at full brightness. Dark light would not show. */
    private static int glow(int color) {
        int red = color >> 16 & 0xFF, green = color >> 8 & 0xFF, blue = color & 0xFF;
        int top = Math.max(1, Math.max(red, Math.max(green, blue)));
        return red * 255 / top << 16 | green * 255 / top << 8 | blue * 255 / top;
    }

    private static int mix(int from, int to, float amount) {
        int red = (int) ((from >> 16 & 0xFF) * (1 - amount) + (to >> 16 & 0xFF) * amount);
        int green = (int) ((from >> 8 & 0xFF) * (1 - amount) + (to >> 8 & 0xFF) * amount);
        int blue = (int) ((from & 0xFF) * (1 - amount) + (to & 0xFF) * amount);
        return red << 16 | green << 8 | blue;
    }
}
