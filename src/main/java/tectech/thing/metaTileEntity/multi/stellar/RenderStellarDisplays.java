package tectech.thing.metaTileEntity.multi.stellar;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumberCompact;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.GTMod;
import tectech.thing.metaTileEntity.multi.stellar.StellarReadout.Bay;
import tectech.thing.metaTileEntity.multi.stellar.StellarReadout.Constant;
import tectech.thing.metaTileEntity.multi.stellar.StellarReadout.Gauge;

/** Draws the hologram of the control room and the panes beside it. Flat things are laid out in pixels, with y down. */
@SideOnly(Side.CLIENT)
final class RenderStellarDisplays {

    private static final int WHITE = 0xFFFFFF, GREY = 0x808890, GREEN = 0x40E060, ORANGE = 0xFFA020, RED = 0xFF3030,
        CYAN = 0x30D0FF, VIOLET = 0xC060FF;
    /** White Dwarf, Black Dwarf and Universium. */
    private static final int[] CORES = { 0xF0F4FF, 0xE0A030, 0x5070FF };
    /** Blocks for each pixel. */
    private static final float HOLOGRAM_SCALE = 0.025F;
    /** Of the hologram of the heaviest dwarf star, in blocks. */
    private static final float STAR_RADIUS = 0.75F;

    /** From the hologram to the middle of a pane, in blocks, and how far a pane turns towards the viewer. */
    private static final float PANE_DISTANCE = 3.95F, PANE_ANGLE = 25;
    /** Blocks for each pixel of a sign above the hatches. */
    private static final float SIGN_SCALE = 0.02F;
    /** In pixels. */
    private static final float AIM_HEIGHT = 35;
    /** What the panes show, for Tier I and for the stars after it. */
    private static final Constant[] LEFT = { Constant.TEMPERATURE, Constant.COOLANT },
        RIGHT = { Constant.ENERGY, Constant.YIELD },
        DWARF_LEFT = { Constant.TEMPERATURE, Constant.COOLANT, Constant.DTR },
        DWARF_RIGHT = { Constant.INSTABILITY, Constant.MASS, Constant.YIELD };

    private RenderStellarDisplays() {}

    static void hologram(StellarReadout.Hologram hologram, double x, double y, double z) {
        float time = GTMod.clientProxy()
            .getAnimationRenderTicks() / 20F;
        boolean alarm = hologram.secondsLeft() > 0;
        float pulse = alarm ? 0.5F + 0.5F * (float) Math.sin(time * 8) : 0;
        float radius = hologram.mass() <= 0 ? 0
            : (float) Math.max(
                0.15,
                Math.min(
                    STAR_RADIUS,
                    STAR_RADIUS * StellarTier.radius(hologram.mass()) / StellarTier.radius(StellarTier.DWARF.maxMass)));

        byte[] shares = hologram.mix();
        int mix = hologram.dwarf() ? shares[0] << 16 | shares[1] << 8 | shares[2] : 0;

        begin();
        // The same colors as the star outside
        boolean drawn = radius <= 0 || RenderStellarReactor
            .drawStar((float) x, (float) y, (float) z, radius, mix, hologram.temperature(), pulse, time);

        GL11.glTranslated(x, y, z);
        GL11.glRotatef(-RenderManager.instance.playerViewY, 0, 1, 0);
        GL11.glScalef(-HOLOGRAM_SCALE, -HOLOGRAM_SCALE, HOLOGRAM_SCALE);
        flat();
        // Without shaders, a plain disk
        if (!drawn) {
            int color = mix == 0 ? 0x80C0FF : RenderStellarReactor.dwarfColor(mix);
            arc(0, radius / HOLOGRAM_SCALE, 0, 360, color, 255);
        }

        // Outer, middle and inner ring
        Constant[] rings = hologram.dwarf() ? new Constant[] { Constant.COOLANT, Constant.DTR, Constant.INSTABILITY }
            : new Constant[] { Constant.TEMPERATURE, Constant.COOLANT, Constant.ENERGY };
        int[] colors = { CYAN, VIOLET, hologram.dwarf() ? GREEN : WHITE };
        for (int i = 0; i < rings.length; i++) {
            Gauge gauge = hologram.gauges()[rings[i].ordinal()];
            colors[i] = color(gauge.severity(rings[i]), colors[i]);
            if (alarm) colors[i] = mix(colors[i], RED, pulse);
            ring(gauge, 64 - 10 * i, colors[i]);
        }
        // The mix of the cores, in the open bottom of the rings
        if (hologram.dwarf()) {
            float from = 220;
            for (int i = 0; i < CORES.length; i++) {
                float to = from - 0.8F * hologram.mix()[i];
                arc(52, 62, to + 1, from - 1, CORES[i], 255);
                from = to;
            }
        }

        Constant[] labels = hologram.dwarf() ? rings
            : new Constant[] { Constant.TEMPERATURE, Constant.COOLANT, Constant.ENERGY, Constant.YIELD };
        glass(-90, 68, 90, 70 + 10 * labels.length, 190);
        for (int i = 0; i < labels.length; i++) {
            Gauge gauge = hologram.gauges()[labels[i].ordinal()];
            String text = name(labels[i]) + " " + value(gauge.value());
            if (!Float.isNaN(gauge.target()) && labels[i] != Constant.INSTABILITY) {
                text += " / " + value(gauge.target());
            }
            fitted(text + " " + labels[i].unit, 70 + 10 * i, 1, 176, i < colors.length ? colors[i] : WHITE);
        }
        for (int i = 0; i < hologram.aims()
            .size(); i++)
            aim(
                hologram.aims()
                    .get(i),
                hologram,
                -94 - AIM_HEIGHT * i);
        if (alarm) {
            String key = hologram.dwarf() ? "tt.stellar_display.unstable" : "tt.stellar_display.overheating";
            fitted(
                StatCollector.translateToLocalFormatted(key, hologram.secondsLeft()),
                -86 - AIM_HEIGHT * hologram.aims()
                    .size(),
                2,
                240,
                mix(RED, WHITE, pulse * 0.5F));
        }
        end();
    }

    /** A scale from 20% to 60% of one core, with where the star is and where the job wants it. */
    private static void aim(StellarReadout.Aim aim, StellarReadout.Hologram hologram, float top) {
        int share = hologram.mix()[aim.core()];
        boolean close = Math.abs(share - aim.ideal()) <= 2;
        int color = close ? GREEN : ORANGE;
        glass(-90, top, 90, top + AIM_HEIGHT - 2, 190);
        String title = StatCollector.translateToLocal(aim.job()) + ": "
            + StatCollector.translateToLocal(Bay.VALUES[Bay.WHITE.ordinal() + aim.core()].key());
        left(title, -86, top + 3, 1, 118, WHITE);
        left("x" + value(aim.bonus()) + " / x" + value(aim.best()), 36, top + 3, 1, 50, color);
        float now = scale(share), ideal = scale(aim.ideal());
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        quad(-84, top + 15, 84, top + 19, 0, GREY, 110);
        if (!close) quad(Math.min(now, ideal), top + 15, Math.max(now, ideal), top + 19, 0, ORANGE, 160);
        quad(ideal - 1, top + 13, ideal + 1, top + 21, 0, WHITE, 255);
        quad(now - 2.5F, top + 13, now + 2.5F, top + 21, 0, CORES[aim.core()], 255);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        String numbers = share + " %" + (close ? "" : " > " + aim.ideal() + " %");
        fitted(numbers, top + 23, 1, 160, color);
    }

    private static float scale(int percent) {
        return -84 + 168 * (percent - 20) / 40F;
    }

    /**
     * Two panes of glass, on both sides of the hologram and turned towards its viewer.
     *
     * @param yaw     degrees from south to where the viewer stands
     * @param history of each constant, oldest first
     */
    static void panes(StellarReadout.Hologram hologram, float[][] history, float yaw, double x, double y, double z) {
        begin();
        flat();
        GL11.glTranslated(x, y, z);
        GL11.glRotatef(yaw, 0, 1, 0);
        for (int side = -1; side <= 1; side += 2) {
            Constant[] rows = hologram.dwarf() ? side < 0 ? DWARF_LEFT : DWARF_RIGHT : side < 0 ? LEFT : RIGHT;
            GL11.glPushMatrix();
            GL11.glTranslatef(side * PANE_DISTANCE, 0, 0);
            GL11.glRotatef(-side * PANE_ANGLE, 0, 1, 0);
            GL11.glScalef(HOLOGRAM_SCALE, -HOLOGRAM_SCALE, HOLOGRAM_SCALE);
            glass(-64, -60, 64, 60, 225);
            float height = 120F / rows.length;
            for (int i = 0; i < rows.length; i++) {
                row(
                    rows[i],
                    hologram.gauges()[rows[i].ordinal()],
                    history[rows[i].ordinal()],
                    -60 + height * (i + 0.5F));
            }
            GL11.glPopMatrix();
        }
        end();
    }

    /**
     * The name of a group of hatches, and what is wrong with them.
     *
     * @param bay or null for the hatches of the front wall
     * @param yaw degrees from south to where the viewer stands
     */
    static void sign(Bay bay, StellarReadout.Hologram hologram, float yaw, double x, double y, double z) {
        begin();
        flat();
        GL11.glTranslated(x, y, z);
        GL11.glRotatef(yaw, 0, 1, 0);
        // On the face of the wall
        GL11.glTranslatef(0, 0, 0.52F);
        GL11.glScalef(SIGN_SCALE, -SIGN_SCALE, SIGN_SCALE);
        float half = (bay == null ? 5 : bay.width) / 2F / SIGN_SCALE - 2;
        glass(-half, -21, half, 21, 235);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        quad(-half, 18, half, 21, 0.1F, bay == null ? GREY : bay.color, 255);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glTranslatef(0, 0, 0.2F);
        if (bay == null) {
            fitted(StatCollector.translateToLocal("tt.stellar_bay.other"), -15, 1.6F, 2 * half - 8, 0xE8EEF2);
            fitted(StatCollector.translateToLocal("tt.stellar_bay.other.detail"), 3, 1.2F, 2 * half - 8, GREY);
        } else {
            Bay.State state = Bay.State.VALUES[hologram.bays()[bay.ordinal()]];
            fitted(StatCollector.translateToLocal(bay.key()), -15, 1.6F, 2 * half - 8, 0xE8EEF2);
            int color = switch (state) {
                case FED -> GREEN;
                case UNUSED -> GREY;
                // A lit star is about to suffer from it
                default -> hologram.dwarf() ? RED : ORANGE;
            };
            fitted(bayText(bay, state, hologram), 3, 1.2F, 2 * half - 8, color);
        }
        end();
    }

    /**
     * The panel beside a dock: its module, what it gives to the star, and the craft module on its berth.
     *
     * @param yaw degrees from south to where the viewer stands
     */
    static void dock(int dock, StellarReadout.Hologram hologram, float yaw, double x, double y, double z) {
        Bay bay = Bay.VALUES[Bay.WHITE.ordinal() + dock];
        Bay.State state = Bay.State.VALUES[hologram.bays()[bay.ordinal()]];
        boolean anchor = state != Bay.State.UNUSED;
        int accent = anchor ? bay.color : 0x80C0FF;
        begin();
        flat();
        GL11.glTranslated(x, y, z);
        GL11.glRotatef(yaw, 0, 1, 0);
        // On the face of the console
        GL11.glTranslatef(0, 0, 0.52F);
        GL11.glScalef(SIGN_SCALE, -SIGN_SCALE, SIGN_SCALE);
        glass(-122, -72, 122, 72, 235);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        quad(-122, -72, 122, -68, 0.1F, accent, 255);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glTranslatef(0, 0, 0.2F);
        fitted(StatCollector.translateToLocal(anchor ? bay.key() : "tt.stellar_dock.plain"), -60, 2, 228, 0xE8EEF2);

        if (!anchor) {
            Gauge gauge = hologram.gauges()[Constant.TEMPERATURE.ordinal()];
            fitted(value(gauge.value()) + " MK", -32, 3, 228, color(gauge.severity(Constant.TEMPERATURE), 0xE8EEF2));
        } else {
            boolean fed = state == Bay.State.FED, shared = dock < hologram.mix().length;
            int color = fed ? GREEN : hologram.dwarf() ? RED : ORANGE;
            fitted(
                hologram.dwarf() && fed && shared ? hologram.mix()[dock] + " %"
                    : StatCollector.translateToLocal(state.key()),
                -32,
                3,
                228,
                color);
            for (StellarReadout.Aim aim : hologram.aims()) {
                if (aim.core() != dock) continue;
                GL11.glPushMatrix();
                GL11.glTranslatef(0, 0, 0.2F);
                aim(aim, hologram, 0);
                GL11.glPopMatrix();
            }
        }

        int berth = hologram.berths()[dock];
        String craft = berth == 0 ? StatCollector.translateToLocal("tt.stellar_dock.free")
            : StatCollector.translateToLocal(MTEStellarMetalworks.Process.VALUES[berth / 2 - 1].key());
        if (berth > 0) craft += ", "
            + StatCollector.translateToLocal(berth % 2 == 1 ? "tt.stellar_dock.works" : "tt.stellar_dock.waits");
        fitted(craft, 48, 1.6F, 228, berth % 2 == 1 ? GREEN : GREY);
        end();
    }

    private static String bayText(Bay bay, Bay.State state, StellarReadout.Hologram hologram) {
        if (state == Bay.State.FED && bay == Bay.COOLANT) return flow(Constant.COOLANT, hologram);
        if (state == Bay.State.FED && hologram.dwarf()) {
            if (bay == Bay.DTR) return flow(Constant.DTR, hologram);
            if (bay.core() < hologram.mix().length) return hologram.mix()[bay.core()] + " %";
        }
        return StatCollector.translateToLocal(state.key());
    }

    private static String flow(Constant constant, StellarReadout.Hologram hologram) {
        Gauge gauge = hologram.gauges()[constant.ordinal()];
        String target = Float.isNaN(gauge.target()) ? "" : " / " + value(gauge.target());
        return value(gauge.value()) + target + " " + constant.unit;
    }

    /** The name and the value on the left, the last five minutes on the right. */
    private static void row(Constant constant, Gauge gauge, float[] history, float middle) {
        // Color is kept for what needs attention
        int severity = gauge.severity(constant);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        curve(constant, gauge, history, middle + 13, color(severity, 0x7FA8B8));
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glPushMatrix();
        GL11.glTranslatef(0, 0, 0.2F);
        String unit = constant.unit.isEmpty() ? "" : ", " + constant.unit;
        left(name(constant) + unit, -56, middle - 14, 1, 72, GREY);
        left(value(gauge.value()), -56, middle - 1, 2, 60, color(severity, 0xE8EEF2));
        GL11.glPopMatrix();
    }

    /** Over a thin line for the target. */
    private static void curve(Constant constant, Gauge gauge, float[] history, float bottom, int color) {
        final float left = 12, right = 56, height = 24;
        float max = gauge.max();
        for (float sample : history) if (sample > max) max = sample;
        if (!(max > 0)) return;

        // The instability has no target but zero
        float mark = constant == Constant.INSTABILITY ? 0 : gauge.target();
        if (!Float.isNaN(mark)) {
            float target = bottom - height * Math.min(1, mark / max);
            quad(left, target - 0.3F, right, target + 0.3F, 0.1F, GREY, 110);
        }
        GL11.glLineWidth(2);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawing(GL11.GL_LINES);
        tessellator.setColorRGBA_I(color, 255);
        // The newest sample is on the right
        float step = (right - left) / (history.length - 1);
        for (int i = 1; i < history.length; i++) {
            if (Float.isNaN(history[i - 1]) || Float.isNaN(history[i])) continue;
            float x = left + step * i;
            tessellator.addVertex(x - step, bottom - height * Math.max(0, history[i - 1]) / max, 0.2);
            tessellator.addVertex(x, bottom - height * Math.max(0, history[i]) / max, 0.2);
        }
        tessellator.draw();
    }

    /** A gauge over three quarters of a circle, with its target at the top for the flows. */
    private static void ring(Gauge gauge, float radius, int color) {
        arc(radius - 6, radius, -135, 135, GREY, 70);
        if (!gauge.known() || !(gauge.max() > 0)) return;
        if (!Float.isNaN(gauge.high())) {
            float low = Float.isNaN(gauge.low()) ? 0 : gauge.low();
            arc(radius - 7, radius + 1, angle(low, gauge.max()), angle(gauge.high(), gauge.max()), GREEN, 80);
        }
        arc(radius - 5, radius - 1, -135, angle(gauge.value(), gauge.max()), color, 255);
        float mark = !Float.isNaN(gauge.target()) && gauge.target() > 0 ? gauge.target() : gauge.high();
        if (!Float.isNaN(mark)) {
            float at = angle(mark, gauge.max());
            arc(radius - 8, radius + 2, at - 1.2F, at + 1.2F, WHITE, 255);
        }
    }

    /** In degrees, clockwise from the top. */
    private static float angle(float value, float max) {
        return -135 + 270 * Math.max(0, Math.min(1, value / max));
    }

    private static void arc(float inner, float outer, float from, float to, int color, int alpha) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        int steps = Math.max(1, (int) Math.ceil((to - from) / 6));
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_I(color, alpha);
        for (int i = 0; i < steps; i++) {
            double a = Math.toRadians(from + (to - from) * i / steps);
            double b = Math.toRadians(from + (to - from) * (i + 1) / steps);
            tessellator.addVertex(inner * Math.sin(a), -inner * Math.cos(a), 0);
            tessellator.addVertex(outer * Math.sin(a), -outer * Math.cos(a), 0);
            tessellator.addVertex(outer * Math.sin(b), -outer * Math.cos(b), 0);
            tessellator.addVertex(inner * Math.sin(b), -inner * Math.cos(b), 0);
        }
        tessellator.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    /** Hides what is behind it, even the windows drawn later, and stays behind what is drawn on it. */
    private static void glass(float left, float top, float right, float bottom, int alpha) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glPolygonOffset(1, 1);
        quad(left, top, right, bottom, 0, 0x0A0D12, alpha);
        GL11.glPolygonOffset(0, 0);
        GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    private static void quad(float left, float top, float right, float bottom, float z, int color, int alpha) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA_I(color, alpha);
        tessellator.addVertex(left, top, z);
        tessellator.addVertex(left, bottom, z);
        tessellator.addVertex(right, bottom, z);
        tessellator.addVertex(right, top, z);
        tessellator.draw();
    }

    /** Centered text, shrunk when it is wider than allowed. */
    private static void fitted(String text, float top, float scale, float maxWidth, int color) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int width = font.getStringWidth(text);
        float fit = Math.min(scale, maxWidth / Math.max(1, width));
        GL11.glPushMatrix();
        GL11.glTranslatef(0, top, 0);
        GL11.glScalef(fit, fit, 1);
        font.drawString(text, -width / 2, 0, color);
        GL11.glPopMatrix();
    }

    /** Text from the left, shrunk when it is wider than allowed. */
    private static void left(String text, float x, float top, float scale, float maxWidth, int color) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int width = font.getStringWidth(text);
        float fit = Math.min(scale, maxWidth / Math.max(1, width));
        GL11.glPushMatrix();
        // On the same baseline whatever the size
        GL11.glTranslatef(x, top + 7 * (scale - fit), 0);
        GL11.glScalef(fit, fit, 1);
        font.drawString(text, 0, 0, color);
        GL11.glPopMatrix();
    }

    private static String value(float value) {
        if (Float.isNaN(value)) return "--";
        return value >= 1e6F ? formatNumberCompact((long) value) : formatNumber(Math.round(10 * value) / 10D);
    }

    private static String name(Constant constant) {
        return StatCollector.translateToLocal(constant.key());
    }

    private static int color(int severity, int fine) {
        return severity == 2 ? RED : severity == 1 ? ORANGE : fine;
    }

    private static int mix(int from, int to, float part) {
        int result = 0;
        for (int shift = 0; shift <= 16; shift += 8) {
            int a = from >> shift & 255, b = to >> shift & 255;
            result |= (int) (a + (b - a) * part) << shift;
        }
        return result;
    }

    private static float lastLightX, lastLightY;

    /** Saves everything that the displays change, and draws at full brightness. */
    private static void begin() {
        lastLightX = OpenGlHelper.lastBrightnessX;
        lastLightY = OpenGlHelper.lastBrightnessY;
        GL11.glPushMatrix();
        GL11.glPushAttrib(
            GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_CURRENT_BIT
                | GL11.GL_TEXTURE_BIT
                | GL11.GL_LINE_BIT);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240, 240);
    }

    /** After the star, which is opaque. */
    private static void flat() {
        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GL11.glDepthMask(false);
    }

    private static void end() {
        GL11.glPopAttrib();
        GL11.glPopMatrix();
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastLightX, lastLightY);
    }
}
