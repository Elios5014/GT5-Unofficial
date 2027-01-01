package tectech.thing.metaTileEntity.multi.stellar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import com.google.common.io.ByteArrayDataInput;

import cpw.mods.fml.common.network.ByteBufUtils;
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
        COOLANT("L/s"),
        DTR("L/s"),
        INSTABILITY("%"),
        ENERGY("EU"),
        YIELD("%"),
        MASS("");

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

    /** The hatches of one fluid, in the wall of the control room. Its sign is just above them. */
    enum Bay {

        COOLANT(-1, 2, 3, 0x30D0FF),
        DTR(-1, -2, 3, 0xC060FF),
        WHITE(1, -3, 2, 0xF0F4FF),
        BLACK(1, -1, 2, 0xE0A030),
        UNIVERSIUM(1, 1, 2, 0x5070FF),
        STRANGE(1, 3, 2, 0x40E0A0);

        /** What its hatches hold. */
        enum State {

            /** Its anchor is not there. */
            UNUSED,
            NO_HATCH,
            EMPTY,
            WRONG_FLUID,
            FED;

            static final State[] VALUES = values();

            String key() {
                return "tt.stellar_bay.state." + name().toLowerCase(Locale.ROOT);
            }
        }

        static final Bay[] VALUES = values();
        /** From the controller to the wall. */
        static final int WALL = 10;

        /** Offsets from the controller. */
        final int a, c;
        /** Of the sign, in blocks. */
        final int width;
        final int color;

        Bay(int side, int c, int width, int color) {
            a = side * WALL;
            this.c = c;
            this.width = width;
            this.color = color;
        }

        boolean isCore() {
            return ordinal() >= WHITE.ordinal();
        }

        /** The number of its anchor. */
        int core() {
            return ordinal() - WHITE.ordinal();
        }

        String key() {
            return "tt.stellar_bay." + name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * The mix that a job wants.
     *
     * @param core  that drives it, see {@link DwarfStar#mix}
     * @param job   its lang key
     * @param ideal percent of that core
     * @param bonus to the speed now
     * @param best  bonus with the ideal mix
     */
    record Aim(int core, String job, int ideal, float bonus, float best) {

        void write(ByteBuf buffer) {
            buffer.writeByte(core);
            ByteBufUtils.writeUTF8String(buffer, job);
            buffer.writeByte(ideal);
            buffer.writeFloat(bonus);
            buffer.writeFloat(best);
        }

        static Aim read(ByteBuf buffer) {
            return new Aim(
                buffer.readByte(),
                ByteBufUtils.readUTF8String(buffer),
                buffer.readByte(),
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
     * @param bays        the {@link Bay.State} of each {@link Bay}
     * @param berths      the craft module of each dock, see {@link MTEStellarReactor#readBerth}
     * @param aims        of the jobs to show, or empty
     */
    record Hologram(boolean dwarf, int secondsLeft, float mass, float temperature, byte[] mix, Gauge[] gauges,
        byte[] bays, byte[] berths, List<Aim> aims) {

        byte[] encode() {
            return bytes(buffer -> {
                buffer.writeBoolean(dwarf);
                buffer.writeInt(secondsLeft);
                buffer.writeFloat(mass);
                buffer.writeFloat(temperature);
                buffer.writeBytes(mix);
                for (Gauge gauge : gauges) gauge.write(buffer);
                buffer.writeBytes(bays);
                buffer.writeBytes(berths);
                buffer.writeByte(aims.size());
                for (Aim aim : aims) aim.write(buffer);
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
            byte[] bays = new byte[Bay.VALUES.length];
            buffer.readBytes(bays);
            byte[] berths = new byte[4];
            buffer.readBytes(berths);
            List<Aim> aims = new ArrayList<>();
            for (int i = buffer.readByte(); i > 0; i--) aims.add(Aim.read(buffer));
            return new Hologram(dwarf, secondsLeft, mass, temperature, mix, gauges, bays, berths, aims);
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
