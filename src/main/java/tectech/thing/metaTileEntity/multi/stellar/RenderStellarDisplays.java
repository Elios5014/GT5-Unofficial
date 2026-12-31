package tectech.thing.metaTileEntity.multi.stellar;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumberCompact;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.GTMod;
import tectech.thing.metaTileEntity.multi.stellar.StellarReadout.Constant;
import tectech.thing.metaTileEntity.multi.stellar.StellarReadout.Gauge;

/** Draws the hologram of the control room and the wall screens. Flat things are laid out in pixels, with y down. */
@SideOnly(Side.CLIENT)
final class RenderStellarDisplays {

    private static final int WHITE = 0xFFFFFF, GREY = 0x808890, GREEN = 0x40E060, ORANGE = 0xFFA020, RED = 0xFF3030,
        CYAN = 0x30D0FF, VIOLET = 0xC060FF;
    /** White Dwarf, Black Dwarf and Universium. */
    private static final int[] CORES = { 0xF0F4FF, 0xE0A030, 0x5070FF };
    /** Blocks for each pixel. */
    private static final float HOLOGRAM_SCALE = 0.025F, SCREEN_SCALE = 1F / 96;
    /** Of the hologram of the heaviest dwarf star, in blocks. */
    private static final float STAR_RADIUS = 0.75F;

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
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        // It hides the screens behind the labels, and stays behind the labels itself
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glPolygonOffset(1, 1);
        quad(-90, 68, 90, 70 + 10 * labels.length, 0, 0x101418, 190);
        GL11.glPolygonOffset(0, 0);
        GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        for (int i = 0; i < labels.length; i++) {
            Gauge gauge = hologram.gauges()[labels[i].ordinal()];
            String text = shortName(labels[i]) + " " + value(gauge.value());
            if (!Float.isNaN(gauge.target()) && labels[i] != Constant.INSTABILITY) {
                text += " / " + value(gauge.target());
            }
            fitted(text + " " + labels[i].unit, 70 + 10 * i, 1, 176, i < colors.length ? colors[i] : WHITE);
        }
        if (alarm) {
            String key = hologram.dwarf() ? "tt.stellar_display.unstable" : "tt.stellar_display.overheating";
            fitted(
                StatCollector.translateToLocalFormatted(key, hologram.secondsLeft()),
                -86,
                2,
                240,
                mix(RED, WHITE, pulse * 0.5F));
        }
        end();
    }

    static void screen(StellarReadout.Screen screen, ForgeDirection facing, double x, double y, double z) {
        Constant constant = screen.constant();
        Gauge gauge = screen.gauge();
        int color = color(gauge.severity(constant), CYAN);

        begin();
        GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
        switch (facing) {
            case NORTH -> GL11.glRotatef(180, 0, 1, 0);
            case WEST -> GL11.glRotatef(-90, 0, 1, 0);
            case EAST -> GL11.glRotatef(90, 0, 1, 0);
            case UP -> GL11.glRotatef(-90, 1, 0, 0);
            case DOWN -> GL11.glRotatef(90, 1, 0, 0);
            default -> {}
        }
        GL11.glTranslatef(0, 0, 0.503F);
        GL11.glScalef(SCREEN_SCALE, -SCREEN_SCALE, SCREEN_SCALE);
        flat();

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        quad(-45, -45, 45, 45, 0, 0x080C12, 255);
        curve(screen, color);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glTranslatef(0, 0, 0.2F);

        // Long names take two lines, smaller if one is still too wide
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String name = StatCollector.translateToLocal(constant.key());
        @SuppressWarnings("unchecked")
        List<String> lines = font.listFormattedStringToWidth(name, Math.max(86, font.getStringWidth(name) * 3 / 5));
        for (int i = 0; i < lines.size(); i++) fitted(lines.get(i), -43 + 8 * i, 0.9F, 86, WHITE);
        float top = -43 + 8 * lines.size() + 1;

        if (gauge.known()) {
            fitted(value(gauge.value()) + " " + constant.unit, top, 2.2F, 86, color);
            if (!Float.isNaN(gauge.target()) && constant != Constant.INSTABILITY) {
                fitted(text("target", value(gauge.target())), top + 19, 1, 86, WHITE);
            }
            if (!Float.isNaN(gauge.high())) {
                String low = Float.isNaN(gauge.low()) ? "0" : value(gauge.low());
                fitted(text("window", low, value(gauge.high())), top + 27, 0.9F, 86, GREEN);
            }
        } else {
            fitted(text("none"), top + 4, 1, 86, GREY);
        }
        end();
    }

    /** The last five minutes, at the bottom of a screen, with the safe window behind it. */
    private static void curve(StellarReadout.Screen screen, int color) {
        final float left = -42, right = 42, bottom = 43, height = 28;
        Gauge gauge = screen.gauge();
        float[] history = screen.history();
        float max = gauge.max();
        for (float sample : history) max = Math.max(max, sample);
        quad(left, bottom - height, right, bottom, 0.05F, 0x182028, 255);
        if (!(max > 0)) return;

        if (!Float.isNaN(gauge.high())) {
            float low = Float.isNaN(gauge.low()) ? 0 : gauge.low();
            float from = bottom - height * Math.min(1, gauge.high() / max);
            quad(left, from, right, bottom - height * Math.max(0, low / max), 0.1F, GREEN, 70);
        }
        if (!Float.isNaN(gauge.target()) && screen.constant() != Constant.INSTABILITY) {
            float target = bottom - height * Math.min(1, gauge.target() / max);
            quad(left, target - 0.4F, right, target + 0.4F, 0.15F, WHITE, 180);
        }
        GL11.glLineWidth(2);
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawing(GL11.GL_LINES);
        tessellator.setColorRGBA_I(color, 255);
        // The newest sample is on the right
        float step = (right - left) / 59;
        for (int i = 1; i < history.length; i++) {
            if (Float.isNaN(history[i - 1]) || Float.isNaN(history[i])) continue;
            float x = right - step * (history.length - 1 - i);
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

    private static String value(float value) {
        if (Float.isNaN(value)) return "--";
        return value >= 1e6F ? formatNumberCompact((long) value) : formatNumber(Math.round(value));
    }

    private static String shortName(Constant constant) {
        return StatCollector.translateToLocal(constant.key() + ".short");
    }

    private static String text(String key, Object... values) {
        return StatCollector.translateToLocalFormatted("tt.stellar_display." + key, values);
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
