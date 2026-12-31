package tectech.thing.metaTileEntity.multi.stellar;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.Consumer;

import com.google.common.io.ByteArrayDataInput;

import gregtech.api.enums.GTValues;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.net.GTPacketClientMTERendererData;
import gregtech.common.render.IMTERenderer;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/** The constants of a star, as the control room displays get them. No data means that there is nothing to draw. */
public final class StellarReadout {

    public enum Constant {

        TEMPERATURE("MK"),
        COOLANT("mB/t"),
        DTR("mB/t"),
        INSTABILITY("%"),
        ENERGY("EU"),
        YIELD("%");

        static final Constant[] VALUES = values();

        final String unit;

        Constant(String unit) {
            this.unit = unit;
        }

        String key() {
            return "tt.stellar_display." + name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * One constant, with its safe window from low to high. NaN stands for what it does not have.
     *
     * @param max of the scale
     */
    record Gauge(float value, float target, float low, float high, float max) {

        static final Gauge NONE = new Gauge(Float.NaN, Float.NaN, Float.NaN, Float.NaN, Float.NaN);

        boolean known() {
            return !Float.isNaN(value);
        }

        /** 0 when fine, 1 when wrong, 2 when far off. */
        int severity(Constant constant) {
            if (!known() || Float.isNaN(high)) return 0;
            if (constant == Constant.INSTABILITY) return value >= high ? 2 : value > 0 ? 1 : 0;
            if (Float.isNaN(target)) return value >= max ? 2 : value > high ? 1 : 0;
            float error = Math.abs(value - target), window = high - target;
            return error <= window ? 0 : error <= 2 * window ? 1 : 2;
        }

        void write(ByteBuf buffer) {
            buffer.writeFloat(value);
            buffer.writeFloat(target);
            buffer.writeFloat(low);
            buffer.writeFloat(high);
            buffer.writeFloat(max);
        }

        static Gauge read(ByteBuf buffer) {
            return new Gauge(
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat(),
                buffer.readFloat());
        }
    }

    /**
     * What the hologram shows.
     *
     * @param secondsLeft before the star is lost, or 0 when there is no alarm
     * @param mix         percents of the cores, in the order of {@link DwarfStar#mix}
     * @param gauges      one for each {@link Constant}
     */
    record Hologram(boolean dwarf, int secondsLeft, float mass, float temperature, byte[] mix, Gauge[] gauges) {

        byte[] encode() {
            return bytes(buffer -> {
                buffer.writeBoolean(dwarf);
                buffer.writeInt(secondsLeft);
                buffer.writeFloat(mass);
                buffer.writeFloat(temperature);
                buffer.writeBytes(mix);
                for (Gauge gauge : gauges) gauge.write(buffer);
            });
        }

        static Hologram decode(ByteBuf buffer) {
            if (!buffer.isReadable()) return null;
            boolean dwarf = buffer.readBoolean();
            int secondsLeft = buffer.readInt();
            float mass = buffer.readFloat();
            float temperature = buffer.readFloat();
            byte[] mix = new byte[3];
            buffer.readBytes(mix);
            Gauge[] gauges = new Gauge[Constant.VALUES.length];
            for (int i = 0; i < gauges.length; i++) gauges[i] = Gauge.read(buffer);
            return new Hologram(dwarf, secondsLeft, mass, temperature, mix, gauges);
        }
    }

    /**
     * What a wall screen shows.
     *
     * @param history oldest first
     */
    record Screen(Constant constant, boolean dwarf, Gauge gauge, float[] history) {

        byte[] encode() {
            return bytes(buffer -> {
                buffer.writeByte(constant.ordinal());
                buffer.writeBoolean(dwarf);
                gauge.write(buffer);
                buffer.writeByte(history.length);
                for (float sample : history) buffer.writeFloat(sample);
            });
        }

        static Screen decode(ByteBuf buffer) {
            if (!buffer.isReadable()) return null;
            Constant constant = Constant.VALUES[buffer.readByte()];
            boolean dwarf = buffer.readBoolean();
            Gauge gauge = Gauge.read(buffer);
            float[] history = new float[buffer.readByte()];
            for (int i = 0; i < history.length; i++) history[i] = buffer.readFloat();
            return new Screen(constant, dwarf, gauge, history);
        }
    }

    static final byte[] NOTHING = new byte[0];

    private StellarReadout() {}

    private static byte[] bytes(Consumer<ByteBuf> writer) {
        ByteBuf buffer = Unpooled.buffer();
        writer.accept(buffer);
        return Arrays.copyOf(buffer.array(), buffer.writerIndex());
    }

    static void write(ByteBuf buffer, byte[] data) {
        buffer.writeShort(data.length);
        buffer.writeBytes(data);
    }

    static ByteBuf read(ByteBuf buffer) {
        byte[] data = new byte[buffer.readShort()];
        buffer.readBytes(data);
        return Unpooled.wrappedBuffer(data);
    }

    static ByteBuf read(ByteArrayDataInput buffer) {
        byte[] data = new byte[buffer.readShort()];
        buffer.readFully(data);
        return Unpooled.wrappedBuffer(data);
    }

    /** To the players who have the chunk. A block update would also rebuild it on their side. */
    static void send(IMTERenderer renderer, IGregTechTileEntity tile) {
        int x = tile.getXCoord(), z = tile.getZCoord();
        GTValues.NW.sendPacketToAllPlayersInRange(
            tile.getWorld(),
            new GTPacketClientMTERendererData(x, tile.getYCoord(), z, renderer),
            x,
            z);
    }
}
