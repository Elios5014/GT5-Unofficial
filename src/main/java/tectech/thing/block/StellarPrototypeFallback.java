package tectech.thing.block;

import static tectech.thing.block.RenderStellarPrototype.smoothStep;

import java.nio.FloatBuffer;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;

import org.joml.Matrix4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GLContext;

import gregtech.common.render.shader.RenderState;

final class StellarPrototypeFallback {

    private static final double TAU = 2 * Math.PI;
    private static final int SEGMENTS = 64;
    private static final int GRID_RADIUS = 10;
    // Inward faces of the four lenses in StellarTidalLayout, relative to the star.
    private static final double[][] FEED_STARTS = { { -7.5, 3, -5 }, { 7.5, 3, -5 }, { -6.5, -2, 1 }, { 7.5, -4, 1 } };
    private final Tessellator mesh = new Tessellator();
    private final FloatBuffer color = BufferUtils.createFloatBuffer(16);

    void render(Matrix4f model, float time, float instability, float radius, float dark, float growth, float collapse) {
        untextured(() -> draw(model, time, instability, radius, dark, growth, collapse));
    }

    void renderTidal(double cx, double cy, double cz, float time, float mass, float instability, float dark) {
        untextured(() -> drawTidal(cx, cy, cz, time, Math.max(0, Math.min(1, mass)),
            Math.max(0, Math.min(1, instability)), dark));
    }

    private void untextured(Runnable draw) {
        int activeTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        boolean lighting = GL11.glIsEnabled(GL11.GL_LIGHTING);
        boolean fog = GL11.glIsEnabled(GL11.GL_FOG);
        int shade = GL11.glGetInteger(GL11.GL_SHADE_MODEL);
        color.clear();
        GL11.glGetFloat(GL11.GL_CURRENT_COLOR, color);
        OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
        boolean lightmap = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        boolean texture = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
        try {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_FOG);
            GL11.glShadeModel(GL11.GL_SMOOTH);
            boolean core = GLContext.getCapabilities().OpenGL32
                && (GL11.glGetInteger(GL32.GL_CONTEXT_PROFILE_MASK) & GL32.GL_CONTEXT_CORE_PROFILE_BIT) != 0;
            if (!core) GL11.glPushClientAttrib(GL11.GL_CLIENT_VERTEX_ARRAY_BIT);
            try {
                draw.run();
            } finally {
                if (!core) GL11.glPopClientAttrib();
            }
        } finally {
            GL11.glColor4f(color.get(0), color.get(1), color.get(2), color.get(3));
            GL11.glShadeModel(shade);
            RenderState.restore(GL11.GL_FOG, fog);
            RenderState.restore(GL11.GL_LIGHTING, lighting);
            RenderState.restore(GL11.GL_TEXTURE_2D, texture);
            OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
            RenderState.restore(GL11.GL_TEXTURE_2D, lightmap);
            OpenGlHelper.setActiveTexture(activeTexture);
        }
    }

    private void drawTidal(double cx, double cy, double cz, float time, float mass, float instability, float dark) {
        mesh.startDrawingQuads();
        float gridLight = 1 - 0.65F * dark;
        for (int line = -GRID_RADIUS; line <= GRID_RADIUS; line++) {
            boolean major = line % 5 == 0;
            double lo = line - (major ? 0.039 : 0.022);
            double hi = line + (major ? 0.039 : 0.022);
            float light = gridLight * (major ? 0.62F : 0.36F);
            for (int step = -2 * GRID_RADIUS; step < 2 * GRID_RADIUS; step++) {
                double a = step * 0.5;
                double b = a + 0.5;
                gridVertex(cx, cy, cz, lo, a, time, mass, instability, light);
                gridVertex(cx, cy, cz, lo, b, time, mass, instability, light);
                gridVertex(cx, cy, cz, hi, b, time, mass, instability, light);
                gridVertex(cx, cy, cz, hi, a, time, mass, instability, light);
                gridVertex(cx, cy, cz, a, lo, time, mass, instability, light);
                gridVertex(cx, cy, cz, b, lo, time, mass, instability, light);
                gridVertex(cx, cy, cz, b, hi, time, mass, instability, light);
                gridVertex(cx, cy, cz, a, hi, time, mass, instability, light);
            }
        }
        if (dark < 1) {
            for (double[] start : FEED_STARTS) {
                double angle = Math.atan2(start[2], start[0]);
                double reach = Math.hypot(start[0], start[2]);
                for (int step = 0; step < 32; step++) {
                    float a = step / 32F;
                    float b = (step + 1) / 32F;
                    for (int plane = 0; plane < 2; plane++) {
                        for (int side = -1; side <= 1; side += 2) {
                            feedVertex(cx, cy, cz, a, 0, plane, angle, reach, start[1], time, mass, instability, dark);
                            feedVertex(cx, cy, cz, b, 0, plane, angle, reach, start[1], time, mass, instability, dark);
                            feedVertex(cx, cy, cz, b, side, plane, angle, reach, start[1], time, mass, instability,
                                dark);
                            feedVertex(cx, cy, cz, a, side, plane, angle, reach, start[1], time, mass, instability,
                                dark);
                        }
                    }
                }
            }
        }
        mesh.draw();
    }

    private void gridVertex(double cx, double cy, double cz, double x, double z, float time, float mass,
        float instability, float light) {
        double r2 = x * x + z * z;
        double well = (0.65 + 2.45 * mass) * Math.exp(-r2 / 24);
        double ripple = 0.62 * instability * Math.exp(-r2 / 64) * Math.sin(2 * time - 0.7 * x + 0.35 * z);
        float edge = 1 - smoothStep(8, GRID_RADIUS, (float) Math.max(Math.abs(x), Math.abs(z)));
        float sweep = (float) (0.85 + 0.15 * Math.sin(time - 0.52 * Math.sqrt(r2)));
        mesh.setColorRGBA_F(0.20F, 0.80F, 1, light * edge * sweep);
        mesh.addVertex(cx + x, cy - 1.8 - well + ripple, cz + z);
    }

    private void feedVertex(double cx, double cy, double cz, float s, int side, int plane, double heading,
        double reach, double height, float time, float mass, float instability, float dark) {
        double arch = Math.sin(Math.PI * s);
        double angle = heading + arch * (0.36 + 0.22 * instability * Math.sin(2 * time + heading - 5 * s));
        double r = reach * (1 - s);
        double y = height * (1 - s) - (0.6 + 1.3 * mass) * arch;
        double width = side * (0.23 - 0.13 * s) * (1 - s * s);
        float pulse = (float) (0.78 + 0.22 * Math.cos(TAU * s - 2 * time + heading));
        float light = side == 0 ? 0.88F * (1 - dark) * pulse : 0;
        mesh.setColorRGBA_F(0.42F, 0.92F, 1, light);
        double dx = plane == 0 ? -width * Math.sin(angle) : 0;
        double dz = plane == 0 ? width * Math.cos(angle) : 0;
        mesh.addVertex(cx + r * Math.cos(angle) + dx, cy + y + (plane == 1 ? width : 0),
            cz + r * Math.sin(angle) + dz);
    }

    private void draw(Matrix4f model, float time, float instability, float radius, float dark, float growth,
        float collapse) {
        float live = 1 - dark;
        int stream = rgb(0.25F + 0.75F * instability, 0.83F - 0.37F * instability, 1 - 0.80F * instability);
        mesh.startDrawingQuads();
        if (live > 0) {
            band(model, radius * 0.92, radius + 0.21, 1, 0, stream, 0.66F * live, 0, time);
            float reach = 0.93F - 0.43F * smoothStep(0, 0.22F, collapse);
            for (int arm = 0; arm < 4; arm++) {
                double angle = arm * TAU / 4 + time;
                for (int i = 0; i < 24; i++) {
                    float s0 = i / 24F;
                    float s1 = (i + 1) / 24F;
                    streamVertex(model, s0, -1, angle, reach, radius, time, live, stream, instability);
                    streamVertex(model, s1, -1, angle, reach, radius, time, live, stream, instability);
                    streamVertex(model, s1, 1, angle, reach, radius, time, live, stream, instability);
                    streamVertex(model, s0, 1, angle, reach, radius, time, live, stream, instability);
                }
            }
        }
        if (dark > 0) {
            double outer = 0.34 + 0.60 * growth;
            double inner = radius + 0.035;
            for (int i = 0; i < 3; i++) {
                double from = inner + (outer - inner) * i / 3;
                double to = inner + (outer - inner) * (i + 0.8) / 3;
                double mid = (from + to) / 2;
                int heat = i == 0 ? 0xFFE2A3 : i == 1 ? 0xFF9338 : 0xFF5720;
                band(model, from, mid, 0.34, 0.34, heat, 0, 0.94F * dark, time + i);
                band(model, mid, to, 0.34, 0.34, heat, 0.94F * dark, 0, time + i);
            }
            band(model, radius, radius + 0.017, 1, 0, 0xFFF0CB, dark, 0.7F * dark, time);
            band(model, radius + 0.017, radius + 0.065, 1, 0, 0xFF6B25, 0.7F * dark, 0, time);
        }
        float flash = smoothStep(0.10F, 0.17F, collapse) * (1 - smoothStep(0.19F, 0.35F, collapse));
        if (flash > 0) {
            double front = 0.12 + 0.79 * smoothStep(0.10F, 0.35F, collapse);
            band(model, front - 0.055, front, 1, 0, 0xFFC688, 0, flash, time);
            band(model, front, front + 0.035, 1, 0, 0xFFECB5, flash, 0, time);
        }
        // Paint the opaque center last so it masks the accretion disk behind it.
        int center = rgb(0.014F + 0.986F * live, 0.009F + 0.94F * live, 0.025F + 0.70F * live);
        for (int i = 0; i < SEGMENTS; i++) {
            double a = i * TAU / SEGMENTS;
            double b = (i + 1) * TAU / SEGMENTS;
            vertex(model, 0, a, 1, 0, center, 1);
            coreEdge(model, radius, a, time, live, instability);
            coreEdge(model, radius, b, time, live, instability);
            vertex(model, 0, b, 1, 0, center, 1);
        }
        mesh.draw();
    }

    private void coreEdge(Matrix4f model, float radius, double angle, float time, float live, float instability) {
        double wave = Math.sin(7 * angle - 3 * time + Math.sin(3 * angle + 2 * time));
        float heat = (float) (0.5 + 0.5 * wave);
        int rim = rgb(0.014F + 0.986F * live, 0.009F + (0.23F + 0.55F * heat) * live,
            0.025F + (0.04F + 0.25F * heat) * live);
        vertex(model, radius * (1 + live * (0.035 + 0.045 * instability) * wave), angle, 1, 0, rim, 1);
    }

    private void streamVertex(Matrix4f model, float s, int side, double angle, float reach, float radius, float time,
        float live, int rgb, float instability) {
        double r = radius * 0.93 + (reach - radius * 0.93) * s;
        double aim = angle + (3 + 2 * instability) * s + 0.18 * Math.sin(9 * s + 2 * time);
        float pulse = (float) (0.34 + 0.66 * Math.pow(0.5 + 0.5 * Math.sin(21 * s + 5 * time), 2));
        vertex(model, r, aim + side * (0.085 - 0.035 * s), 1, 0, rgb,
            live * pulse * (1 - smoothStep(0.63F, 1, s)));
    }

    private void band(Matrix4f model, double inner, double outer, double flatten, double tilt, int rgb,
        float innerAlpha, float outerAlpha, float time) {
        for (int i = 0; i < SEGMENTS; i++) {
            double a = i * TAU / SEGMENTS;
            double b = (i + 1) * TAU / SEGMENTS;
            float left = shimmer(a, time);
            float right = shimmer(b, time);
            vertex(model, inner, a, flatten, tilt, rgb, innerAlpha * left);
            vertex(model, outer, a, flatten, tilt, rgb, outerAlpha * left);
            vertex(model, outer, b, flatten, tilt, rgb, outerAlpha * right);
            vertex(model, inner, b, flatten, tilt, rgb, innerAlpha * right);
        }
    }

    private static float shimmer(double angle, float time) {
        return (float) (0.69 + 0.20 * Math.sin(5 * angle - 3 * time) + 0.11 * Math.sin(9 * angle - 7 * time));
    }

    private void vertex(Matrix4f m, double radius, double angle, double flatten, double tilt, int rgb, float alpha) {
        double u = radius * Math.cos(angle);
        double v = radius * Math.sin(angle) * flatten;
        double x = u * Math.cos(tilt) - v * Math.sin(tilt);
        double y = u * Math.sin(tilt) + v * Math.cos(tilt);
        mesh.setColorRGBA(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, Math.round(255 * alpha));
        mesh.addVertex(m.m00() * x + m.m10() * y + m.m30(), m.m01() * x + m.m11() * y + m.m31(),
            m.m02() * x + m.m12() * y + m.m32());
    }

    private static int rgb(float r, float g, float b) {
        return Math.round(r * 255) << 16 | Math.round(g * 255) << 8 | Math.round(b * 255);
    }
}
