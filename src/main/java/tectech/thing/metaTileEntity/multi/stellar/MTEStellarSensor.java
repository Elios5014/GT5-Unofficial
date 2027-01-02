package tectech.thing.metaTileEntity.multi.stellar;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumberCompact;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.Nullable;

import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.interfaces.IDataCopyable;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechDeviceInformation;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.util.GTUtility;
import gregtech.common.tileentities.machines.MTEHeatSensor;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import tectech.thing.gui.MTEStellarSensorGui;

/**
 * Tells automation everything about the machine. It sends one reading as redstone, and tells them all to scanners and
 * computers.
 */
public class MTEStellarSensor extends MTEHeatSensor implements IDataCopyable {

    /** What a reading is about. Players pick it first. */
    public enum Subject {

        COOLANT,
        DTR,
        WHITE,
        BLACK,
        UNIVERSIUM,
        STAR,
        SAFETY;

        public static final Subject[] VALUES = values();

        public String key() {
            return "tt.stellar_sensor.subject." + name().toLowerCase(Locale.ROOT);
        }
    }

    /** What to do about a flow. */
    public enum Advice {

        MORE(EnumChatFormatting.RED),
        FINE(EnumChatFormatting.GREEN),
        LESS(EnumChatFormatting.GOLD);

        public final EnumChatFormatting color;

        Advice(EnumChatFormatting color) {
            this.color = color;
        }

        public String key() {
            return "tt.stellar_sensor.advice." + name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * Everything that can be told about the machine. {@link #NONE} stands for what it does not have now. Those with a
     * subject can drive redstone, two for each at most. Scanners and computers get them all.
     */
    public enum Reading {

        /** Of the ideal one, which is 100%. More coolant lowers it. */
        TEMPERATURE_RATIO(Subject.COOLANT, "%", true, 100, 50, 150),
        /** Of the ideal one, which is 100%. More DTR raises it. */
        PRESSURE_RATIO(Subject.DTR, "%", false, 100, 150, 50),
        /** What arrives. The ratio is of what the star wants for its job, which is 100%. */
        WHITE_FLOW(Subject.WHITE, "L/s", false, 1.6, 0, 4.8),
        WHITE_RATIO(Subject.WHITE, "%", false, 100, 0, 200),
        BLACK_FLOW(Subject.BLACK, "L/s", false, 1.6, 0, 4.8),
        BLACK_RATIO(Subject.BLACK, "%", false, 100, 0, 200),
        UNIVERSIUM_FLOW(Subject.UNIVERSIUM, "L/s", false, 1.6, 0, 4.8),
        UNIVERSIUM_RATIO(Subject.UNIVERSIUM, "%", false, 100, 0, 200),
        LIT(Subject.STAR),
        READY(Subject.STAR),
        INSTABILITY(Subject.SAFETY, "%", true, 10, 0, 100),
        TIME_LEFT(Subject.SAFETY, "s", false, 60, 120, 0),

        COOLANT_ERROR("%"),
        COOLANT_STOCK("L"),
        DTR_ERROR("%"),
        DTR_STOCK("L"),
        WHITE_STOCK("L"),
        FUSION_ERROR("%"),
        BLACK_STOCK("L"),
        CRAFT_ERROR("%"),
        UNIVERSIUM_STOCK("L"),
        CORE_MISSING,
        ENERGY("EU"),
        HEAT("%"),
        COOLANT_LOW,
        COOLANT_HIGH,
        DTR_LOW,
        DTR_HIGH,
        OVERHEATING,
        STOPPING,
        CONDENSING,
        PAUSED,
        COOLDOWN("s"),
        LOAD("%"),
        /** Its name holds the unit. */
        MASS(""),
        MASS_TARGET(""),
        TEMPERATURE("MK"),
        DENSITY("%"),
        COOLANT("L/s"),
        COOLANT_TARGET("L/s"),
        DTR("L/s"),
        DTR_TARGET("L/s"),
        WINDOW("%"),
        STRANGE_STOCK("L"),
        FUSION_IDEAL("%"),
        CRAFT_IDEAL("%"),
        CYCLE("%"),
        POWER("EU/t"),
        EXPORT("EU/t"),
        HORIZON("L/s"),
        YIELD("%"),
        FUSION_USE("%"),
        FUSION_SPEED("x"),
        CRAFT_USE("%"),
        /** The craft module on that side of the star, 0 while it waits. */
        NORTH_SPEED("x"),
        SOUTH_SPEED("x"),
        WEST_SPEED("x"),
        EAST_SPEED("x"),
        /** Shares of the star. */
        WHITE("%"),
        BLACK("%"),
        UNIVERSIUM("%");

        public static final Reading[] VALUES = values();

        /** Null if it cannot drive redstone. */
        public final Subject subject;
        public final String unit;
        /** Where the signal goes on at first, above or below the limit. */
        private final boolean above;
        private final double limit;
        /** Where the analog signal is 0 and 15 at first. */
        private final double from, to;

        /** Either 0 or 1. */
        Reading() {
            this(null, null, true, 0, 0, 1);
        }

        /** Either 0 or 1. */
        Reading(Subject subject) {
            this(subject, null, true, 0, 0, 1);
        }

        Reading(String unit) {
            this(null, unit, true, 0, 0, 1);
        }

        Reading(Subject subject, String unit, boolean above, double limit, double from, double to) {
            this.subject = subject;
            this.unit = unit;
            this.above = above;
            this.limit = limit;
            this.from = from;
            this.to = to;
        }

        public boolean isSwitch() {
            return unit == null;
        }

        public String key() {
            return "tt.stellar_sensor." + name().toLowerCase(Locale.ROOT);
        }

        /** A lang key for switches. */
        private String format(double value) {
            if (value == NONE) return "--";
            if (isSwitch()) return "tt.stellar_sensor." + (value > 0 ? "yes" : "no");
            // To the unit for flows and stocks, which are whole numbers anyway
            double rounded = Math.round(10 * value) / 10D;
            return (Math.abs(value) < 1e9 ? formatNumber(rounded) : formatNumberCompact(value))
                + (unit.isEmpty() ? "" : " " + unit);
        }

        /** For what has an ideal of 100%, or null. */
        @Nullable
        public Advice advise(double value) {
            if (value == NONE) return null;
            double missing = switch (this) {
                case TEMPERATURE_RATIO -> value - 100;
                case PRESSURE_RATIO, WHITE_RATIO, BLACK_RATIO, UNIVERSIUM_RATIO -> 100 - value;
                default -> Double.NaN;
            };
            if (Double.isNaN(missing)) return null;
            return missing > TOLERANCE ? Advice.MORE : missing < -TOLERANCE ? Advice.LESS : Advice.FINE;
        }

        /** With its unit. */
        public String text(double value) {
            return StatCollector.translateToLocal(format(value));
        }
    }

    /** In percent around the ideal, for what the GUI says only. */
    private static final int TOLERANCE = 5;
    public static final double NONE = Double.NEGATIVE_INFINITY;
    /** The reactor needs a few seconds to find its hatches after a restart. Until then the last signal stays. */
    private static final int STARTUP_TICKS = 200, SILENCE_TICKS = 40;

    private Reading reading = Reading.TEMPERATURE_RATIO;
    private boolean analog;
    /** Where the analog signal is 0 and 15, in any order. */
    private double from, to;
    /** What it reads now. */
    private double value = NONE;
    /** Every reading of the last second, or null. */
    private double[] values;
    private long silentAt;

    public MTEStellarSensor(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
        useDefaults();
    }

    public MTEStellarSensor(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
        useDefaults();
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTEStellarSensor(mName, mTier, mDescriptionArray, mTextures);
    }

    public Reading getReading() {
        return reading;
    }

    public void setReading(Reading reading) {
        if (this.reading == reading) return;
        this.reading = reading;
        value = values == null ? NONE : values[reading.ordinal()];
        // The old settings were for something else
        useDefaults();
        markDirty();
    }

    private void useDefaults() {
        threshold = reading.limit;
        inverted = !reading.above;
        analog = false;
        from = reading.from;
        to = reading.to;
    }

    public double getValue() {
        return value;
    }

    public double getValue(Reading reading) {
        return values == null ? NONE : values[reading.ordinal()];
    }

    /** @param values in the order of {@link Reading} */
    void update(double[] values) {
        this.values = values;
        value = values[reading.ordinal()];
        silentAt = getWorldTime() + SILENCE_TICKS;
    }

    private long getWorldTime() {
        return getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime();
    }

    @Override
    public void onPostTick(IGregTechTileEntity tileEntity, long tick) {
        if (tileEntity.isServerSide()) {
            if (silentAt == 0) silentAt = getWorldTime() + STARTUP_TICKS;
            if (getWorldTime() > silentAt) {
                values = null;
                value = NONE;
            }
        }
        super.onPostTick(tileEntity, tick);
    }

    public double getFrom() {
        return from;
    }

    public void setFrom(double from) {
        this.from = from;
        markDirty();
    }

    public double getTo() {
        return to;
    }

    public void setTo(double to) {
        this.to = to;
        markDirty();
    }

    public boolean isAnalog() {
        return analog;
    }

    public void setAnalog(boolean analog) {
        this.analog = analog;
        markDirty();
    }

    /** Nothing to read, no signal. */
    @Override
    public int getSignal() {
        if (value == NONE) return 0;
        if (!analog) return value > threshold ^ inverted ? 15 : 0;
        double part = to == from ? value > to ? 1 : 0 : (value - from) / (to - from);
        return (int) Math.round(15 * Math.max(0, Math.min(1, part)));
    }

    @Override
    public ModularPanel buildUI(PosGuiData data, PanelSyncManager syncManager, UISettings uiSettings) {
        return new MTEStellarSensorGui(this).build(data, syncManager, uiSettings);
    }

    /** It has no slots, so the buttons get the room. */
    @Override
    public boolean supportsInventoryRow() {
        return false;
    }

    @Override
    public boolean doesBindPlayerInventory() {
        return false;
    }

    /** For scanners: every reading, but no switch that is off. */
    @Override
    public boolean isGivingInformation() {
        return true;
    }

    @Override
    public String[] getInfoData() {
        List<String> lines = new ArrayList<>();
        for (Reading each : Reading.VALUES) {
            double value = getValue(each);
            if (value == NONE || each.isSwitch() && value == 0) continue;
            lines.add(
                IGregTechDeviceInformation.encode(
                    "tt.stellar_sensor.info",
                    IGregTechDeviceInformation.translatable(each.key()),
                    each.isSwitch() ? IGregTechDeviceInformation.translatable(each.format(value))
                        : each.format(value)));
        }
        return lines.toArray(GTValues.emptyStringArray);
    }

    /** Raw numbers under fixed names, without what the machine does not have now. */
    @Override
    public Map<String, String> getInfoMap() {
        Map<String, String> info = new LinkedHashMap<>();
        for (Reading each : Reading.VALUES) {
            if (getValue(each) != NONE) info.put(
                each.name()
                    .toLowerCase(Locale.ROOT),
                String.valueOf(getValue(each)));
        }
        return info;
    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        tag.setInteger("reading", reading.ordinal());
        tag.setDouble("value", value);
        tag.setInteger("signal", getSignal());
    }

    @Override
    public void getWailaBody(ItemStack itemStack, List<String> list, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        super.getWailaBody(itemStack, list, accessor, config);
        NBTTagCompound tag = accessor.getNBTData();
        if (!tag.hasKey("reading")) return;
        Reading read = Reading.VALUES[tag.getInteger("reading")];
        list.add(
            StatCollector.translateToLocalFormatted(
                "tt.stellar_sensor.info",
                StatCollector.translateToLocal(read.key()),
                read.text(tag.getDouble("value"))));
        list.add(StatCollector.translateToLocalFormatted("tt.stellar_controller.signal", tag.getInteger("signal")));
    }

    // region data stick

    @Override
    public void onLeftclick(IGregTechTileEntity tileEntity, EntityPlayer player) {
        ItemStack stick = player.getHeldItem();
        if (!(player instanceof EntityPlayerMP) || !ItemList.Tool_DataStick.isStackEqual(stick, false, true)) return;
        stick.setTagCompound(getCopiedData(player));
        stick.setStackDisplayName(EnumChatFormatting.RESET + getStackForm(1).getDisplayName() + " Config");
        GTUtility.sendChatTrans(player, "GT5U.machines.controller_hatch.saved");
    }

    @Override
    public boolean onRightclick(IGregTechTileEntity tileEntity, EntityPlayer player, ForgeDirection side, float x,
        float y, float z) {
        ItemStack stick = player.getHeldItem();
        if (!ItemList.Tool_DataStick.isStackEqual(stick, false, true))
            return super.onRightclick(tileEntity, player, side, x, y, z);
        if (!pasteCopiedData(player, stick.getTagCompound())) return false;
        if (player instanceof EntityPlayerMP) GTUtility.sendChatTrans(player, "GT5U.machines.controller_hatch.loaded");
        return true;
    }

    @Override
    public String getCopiedDataIdentifier(EntityPlayer player) {
        return "stellar-sensor";
    }

    @Override
    public NBTTagCompound getCopiedData(EntityPlayer player) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("type", getCopiedDataIdentifier(player));
        saveConfig(tag);
        return tag;
    }

    @Override
    public boolean pasteCopiedData(EntityPlayer player, NBTTagCompound tag) {
        if (tag == null || !getCopiedDataIdentifier(player).equals(tag.getString("type"))) return false;
        loadConfig(tag);
        markDirty();
        return true;
    }

    // endregion

    private void saveConfig(NBTTagCompound tag) {
        tag.setString("reads", reading.name());
        tag.setBoolean("analog", analog);
        tag.setDouble("limit", threshold);
        tag.setDouble("from", from);
        tag.setDouble("to", to);
        tag.setBoolean("invert", inverted);
    }

    private void loadConfig(NBTTagCompound tag) {
        for (Reading each : Reading.VALUES) {
            if (each.subject == null || !each.name()
                .equals(tag.getString("reads"))) continue;
            setReading(each);
            analog = tag.getBoolean("analog");
            threshold = tag.getDouble("limit");
            from = tag.getDouble("from");
            to = tag.getDouble("to");
            inverted = tag.getBoolean("invert");
        }
    }

    @Override
    public String[] getDescription() {
        String[] lines = new String[5];
        for (int i = 0; i < lines.length; i++) {
            lines[i] = StatCollector.translateToLocal("tt.stellar_sensor.tooltip." + i);
        }
        return lines;
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        saveConfig(tag);
        tag.setDouble("value", value);
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        // For a reading that no longer exists
        useDefaults();
        loadConfig(tag);
        value = tag.hasKey("value") ? tag.getDouble("value") : NONE;
    }
}
