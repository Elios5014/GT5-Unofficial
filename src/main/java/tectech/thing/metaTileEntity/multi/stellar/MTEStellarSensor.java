package tectech.thing.metaTileEntity.multi.stellar;

import java.util.function.ToDoubleFunction;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;

import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.common.tileentities.machines.MTEHeatSensor;
import tectech.thing.gui.MTEStellarSensorGui;

/** Tells automation what is wrong with a star. It works like a heat sensor, for one reading at a time. */
public class MTEStellarSensor extends MTEHeatSensor {

    public enum Reading {

        INSTABILITY,
        COOLANT_LOW,
        COOLANT_HIGH,
        DTR_LOW,
        DTR_HIGH,
        CORE_MISSING,
        READY,
        COOLANT,
        DTR,
        MASS,
        WHITE,
        BLACK,
        UNIVERSIUM,
        YIELD,
        /** How far the mix is from what the chosen craft wants, 50 on the spot. */
        AIM;

        public static final Reading[] VALUES = values();

        /** Either 0 or 100, unlike the others. */
        public boolean isSwitch() {
            return switch (this) {
                case COOLANT_LOW, COOLANT_HIGH, DTR_LOW, DTR_HIGH, CORE_MISSING, READY -> true;
                default -> false;
            };
        }

        public String key() {
            return "tt.stellar_sensor." + name().toLowerCase();
        }
    }

    private Reading reading = Reading.INSTABILITY;
    private boolean analog;
    /** Every reading of the last second, for the GUI. */
    private final int[] values = new int[Reading.VALUES.length];
    private long lastUpdate = Long.MIN_VALUE / 2;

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
        this.reading = reading;
        // The GUI has no threshold for them
        if (reading.isSwitch()) setThreshold(0);
        markDirty();
    }

    /** From 0 to 100, or -1 when no star tells it anything. */
    public int getValue(Reading reading) {
        long age = getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime() - lastUpdate;
        return age > 40 ? -1 : values[reading.ordinal()];
    }

    void update(ToDoubleFunction<Reading> star) {
        for (Reading each : Reading.VALUES) values[each.ordinal()] = (int) Math.round(star.applyAsDouble(each));
        setHeatValue((float) star.applyAsDouble(reading));
        lastUpdate = getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime();
    }

    public boolean isAnalog() {
        return analog;
    }

    public void setAnalog(boolean analog) {
        this.analog = analog;
        markDirty();
    }

    @Override
    protected int getSignal() {
        if (!analog) return super.getSignal();
        int signal = Math.round(15 * heat / 100);
        return inverted ? 15 - signal : signal;
    }

    @Override
    public ModularPanel buildUI(PosGuiData data, PanelSyncManager syncManager, UISettings uiSettings) {
        return new MTEStellarSensorGui(this).build(data, syncManager, uiSettings);
    }

    @Override
    public void onScrewdriverRightClick(ForgeDirection side, EntityPlayer player, float x, float y, float z,
        ItemStack tool) {
        setReading(Reading.VALUES[(reading.ordinal() + 1) % Reading.VALUES.length]);
        player.addChatMessage(
            new ChatComponentTranslation("tt.stellar_sensor.reads", new ChatComponentTranslation(reading.key())));
    }

    @Override
    public String[] getDescription() {
        String[] lines = new String[4];
        for (int i = 0; i < lines.length; i++) {
            lines[i] = StatCollector.translateToLocal("tt.stellar_sensor.tooltip." + i);
        }
        return lines;
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        tag.setInteger("reading", reading.ordinal());
        tag.setBoolean("analog", analog);
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        reading = Reading.VALUES[tag.getInteger("reading")];
        analog = tag.getBoolean("analog");
    }
}
