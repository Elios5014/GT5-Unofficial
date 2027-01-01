package tectech.thing.metaTileEntity.multi.stellar;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumberCompact;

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

import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;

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

    /** Pages of the GUI. */
    public enum Group {

        ALERTS,
        STAR,
        FLOWS,
        MIX,
        WORK;

        public static final Group[] VALUES = values();

        public String key() {
            return "tt.stellar_sensor.group." + name().toLowerCase(Locale.ROOT);
        }
    }

    /** Everything that can be told about the machine. {@link #NONE} stands for what it does not have now. */
    public enum Reading {

        LIT,
        READY,
        CORE_MISSING,
        COOLANT_LOW,
        COOLANT_HIGH,
        DTR_LOW,
        DTR_HIGH,
        OVERHEATING,
        STOPPING,
        CONDENSING,
        PAUSED,

        INSTABILITY(Group.STAR, "%", 100),
        TIME_LEFT(Group.STAR, "s", 120),
        COOLDOWN(Group.STAR, "s", 3 * DwarfStar.COOLDOWN_SECONDS),
        LOAD(Group.STAR, "%", 100),
        MASS(Group.STAR, "Suns", 27),
        MASS_TARGET(Group.STAR, "Suns", 27),
        TEMPERATURE(Group.STAR, "MK", 3_500),
        HEAT(Group.STAR, "%", 100),
        DENSITY(Group.STAR, "%", 100),

        COOLANT(Group.FLOWS, "L/s", 20_000),
        COOLANT_TARGET(Group.FLOWS, "L/s", 20_000),
        COOLANT_ERROR(Group.FLOWS, "%", -100, 100),
        DTR(Group.FLOWS, "L/s", 60_000),
        DTR_TARGET(Group.FLOWS, "L/s", 60_000),
        DTR_ERROR(Group.FLOWS, "%", -100, 100),
        WINDOW(Group.FLOWS, "%", 30),
        COOLANT_STOCK(Group.FLOWS, "L", 1_000_000),
        DTR_STOCK(Group.FLOWS, "L", 1_000_000),
        WHITE_STOCK(Group.FLOWS, "L", 1_000_000),
        BLACK_STOCK(Group.FLOWS, "L", 1_000_000),
        UNIVERSIUM_STOCK(Group.FLOWS, "L", 1_000_000),
        STRANGE_STOCK(Group.FLOWS, "L", 1_000_000),

        WHITE(Group.MIX, "%", 100),
        BLACK(Group.MIX, "%", 100),
        UNIVERSIUM(Group.MIX, "%", 100),
        FUSION_IDEAL(Group.MIX, "%", 100),
        FUSION_ERROR(Group.MIX, "%", -20, 20),
        CRAFT_IDEAL(Group.MIX, "%", 100),
        CRAFT_ERROR(Group.MIX, "%", -20, 20),
        CYCLE(Group.MIX, "%", 100),

        POWER(Group.WORK, "EU/t", 2e16),
        EXPORT(Group.WORK, "EU/t", 2e16),
        ENERGY(Group.WORK, "EU", StellarTier.ENERGY_CAPACITY),
        HORIZON(Group.WORK, "L/s", 40),
        YIELD(Group.WORK, "%", 120),
        FUSION_USE(Group.WORK, "%", 100),
        FUSION_SPEED(Group.WORK, "x", 256),
        CRAFT_USE(Group.WORK, "%", 100),
        /** The craft module on that side of the star, 0 while it waits. */
        NORTH_SPEED(Group.WORK, "x", 640),
        SOUTH_SPEED(Group.WORK, "x", 640),
        WEST_SPEED(Group.WORK, "x", 640),
        EAST_SPEED(Group.WORK, "x", 640);

        public static final Reading[] VALUES = values();

        public final Group group;
        public final String unit;
        /** What the analog signal goes through at first. */
        private final double min, max;

        /** Either 0 or 1. */
        Reading() {
            this(Group.ALERTS, null, 0, 1);
        }

        Reading(Group group, String unit, double max) {
            this(group, unit, 0, max);
        }

        Reading(Group group, String unit, double min, double max) {
            this.group = group;
            this.unit = unit;
            this.min = min;
            this.max = max;
        }

        public boolean isSwitch() {
            return group == Group.ALERTS;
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
            return (Math.abs(value) < 1e9 ? formatNumber(rounded) : formatNumberCompact(value)) + " " + unit;
        }

        /** With its unit. */
        public String text(double value) {
            return StatCollector.translateToLocal(format(value));
        }
    }

    public static final double NONE = Double.NEGATIVE_INFINITY;
    /** The reactor needs a few seconds to find its hatches after a restart. Until then the last signal stays. */
    private static final int STARTUP_TICKS = 200, SILENCE_TICKS = 40;

    private Reading reading = Reading.INSTABILITY;
    private boolean analog;
    /** Where the analog signal reaches 15. It starts at the threshold. */
    private double full = reading.max;
    /** What it reads now. */
    private double value = NONE;
    /** Every reading of the last second, or null. */
    private double[] values;
    private long silentAt;

    public MTEStellarSensor(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier);
    }

    public MTEStellarSensor(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, description, textures);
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
        // The old limits were in another unit
        threshold = reading.min;
        full = reading.max;
        markDirty();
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

    public double getFull() {
        return full;
    }

    public void setFull(double full) {
        this.full = full;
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
        if (!analog) return value > (reading.isSwitch() ? 0 : threshold) ^ inverted ? 15 : 0;
        double part = full == threshold ? value > threshold ? 1 : 0 : (value - threshold) / (full - threshold);
        int signal = (int) Math.round(15 * Math.max(0, Math.min(1, part)));
        return inverted ? 15 - signal : signal;
    }

    @Override
    public ModularPanel buildUI(PosGuiData data, PanelSyncManager syncManager, UISettings uiSettings) {
        return new MTEStellarSensorGui(this).build(data, syncManager, uiSettings);
    }

    /** It has no slots, so the list gets the room. */
    @Override
    public boolean supportsInventoryRow() {
        return false;
    }

    @Override
    public boolean doesBindPlayerInventory() {
        return false;
    }

    /** All the readings at once, for scanners and computers. */
    @Override
    public boolean isGivingInformation() {
        return true;
    }

    @Override
    public String[] getInfoData() {
        String[] lines = new String[Reading.VALUES.length];
        for (Reading each : Reading.VALUES) {
            String text = each.format(getValue(each));
            if (each.isSwitch() && values != null) text = IGregTechDeviceInformation.translatable(text);
            lines[each.ordinal()] = IGregTechDeviceInformation
                .encode("tt.stellar_sensor.info", IGregTechDeviceInformation.translatable(each.key()), text);
        }
        return lines;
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
        tag.setDouble("from", threshold);
        tag.setDouble("full", full);
        tag.setBoolean("invert", inverted);
    }

    private void loadConfig(NBTTagCompound tag) {
        for (Reading each : Reading.VALUES) {
            if (!each.name()
                .equals(tag.getString("reads"))) continue;
            setReading(each);
            analog = tag.getBoolean("analog");
            threshold = tag.getDouble("from");
            full = tag.getDouble("full");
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
        loadConfig(tag);
        value = tag.hasKey("value") ? tag.getDouble("value") : NONE;
    }
}
