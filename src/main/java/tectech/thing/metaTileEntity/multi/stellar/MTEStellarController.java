package tectech.thing.metaTileEntity.multi.stellar;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.Nullable;

import com.cleanroommc.modularui.api.drawable.IKey;
import com.cleanroommc.modularui.factory.PosGuiData;
import com.cleanroommc.modularui.screen.ModularPanel;
import com.cleanroommc.modularui.screen.UISettings;
import com.cleanroommc.modularui.value.sync.IntSyncValue;
import com.cleanroommc.modularui.value.sync.PanelSyncManager;
import com.cleanroommc.modularui.widget.ParentWidget;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.Mods;
import gregtech.api.enums.Textures;
import gregtech.api.enums.VoltageIndex;
import gregtech.api.interfaces.IHatchElement;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.MetaTileEntity;
import gregtech.api.modularui2.GTGuiTheme;
import gregtech.api.modularui2.GTGuiThemes;
import gregtech.api.render.TextureFactory;
import gregtech.api.util.IGTHatchAdder;
import gregtech.api.util.tooltip.MarkdownTooltipLoader;
import gregtech.common.gui.modularui.hatch.base.MTEHatchBaseGui;
import gregtech.common.gui.modularui.widget.settings.SettingsPanel;
import tectech.thing.metaTileEntity.hatch.MTEHatchConfigurableBase;

/** Sets one control of a star from a redstone signal, like the I/O Node Controller Hatch of the BEC. */
public class MTEStellarController extends MTEHatchConfigurableBase {

    public enum Control {

        LOAD,
        STAR,
        CONDENSE;

        private static final Control[] VALUES = values();

        @Override
        public String toString() {
            return StatCollector.translateToLocal("tt.stellar_controller." + name().toLowerCase(Locale.ROOT));
        }
    }

    /** The player may click through the other controls to reach one. */
    private static final int SETTLING_TICKS = 60;

    private Control control = Control.LOAD;
    private int fullLoad = 100;
    private boolean powered;
    private int settling;

    public MTEStellarController(int id, String name) {
        super(id, name, VoltageIndex.UMV, null);
    }

    private MTEStellarController(MTEStellarController prototype) {
        super(prototype);
    }

    @Override
    public MetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTEStellarController(this);
    }

    public Control getControl() {
        return control;
    }

    private void setControl(Control control) {
        this.control = control;
        settling = SETTLING_TICKS;
        markDirty();
    }

    private void setFullLoad(int percent) {
        fullLoad = percent;
        markDirty();
    }

    @Override
    public void onPostTick(IGregTechTileEntity tileEntity, long tick) {
        super.onPostTick(tileEntity, tick);
        if (settling > 0) settling--;
    }

    boolean isSettled() {
        return settling == 0;
    }

    /** True when the signal just stopped. */
    boolean updatePowered(boolean on) {
        if (powered == on) return false;
        powered = on;
        getBaseMetaTileEntity().setActive(on);
        markDirty();
        return !on;
    }

    /** From 0 to 15. */
    public int getSignal() {
        return getBaseMetaTileEntity().getStrongestRedstone();
    }

    /** The load that the signal asks for, as a percentage. */
    public int getLoad() {
        return toLoad(getSignal());
    }

    private int toLoad(int signal) {
        return Math.round(signal * fullLoad / 15F);
    }

    @Override
    public ITexture[] getTexturesInactive(ITexture baseTexture) {
        return new ITexture[] { baseTexture, TextureFactory.of(Textures.BlockIcons.OVERLAY_HATCH_IO_NODE_CONTROLLER) };
    }

    @Override
    public ITexture[] getTexturesActive(ITexture baseTexture) {
        return new ITexture[] { baseTexture, TextureFactory.builder()
            .addIcon(Textures.BlockIcons.OVERLAY_HATCH_IO_NODE_CONTROLLER_GLOW)
            .glow()
            .build() };
    }

    @Override
    public String[] getDescription() {
        return ArrayUtils.addAll(
            super.getDescription(),
            MarkdownTooltipLoader.STANDARD
                .loadStandardPath(new ResourceLocation(Mods.ModIDs.GREG_TECH, "stellar-control-hatch"), new HashMap<>())
                .toArray(GTValues.emptyStringArray));
    }

    @Override
    public String getCopiedDataIdentifier(EntityPlayer player) {
        return "stellar-controller";
    }

    @Override
    protected void saveConfig(NBTTagCompound tag) {
        tag.setInteger("control", control.ordinal());
        tag.setInteger("fullLoad", fullLoad);
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        tag.setBoolean("powered", powered);
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        powered = tag.getBoolean("powered");
        settling = 0;
    }

    @Override
    protected void loadConfig(@Nullable NBTTagCompound tag) {
        if (tag == null || !tag.hasKey("fullLoad")) return;
        setControl(Control.VALUES[tag.getInteger("control")]);
        setFullLoad(tag.getInteger("fullLoad"));
    }

    @Override
    protected boolean useMui2() {
        return true;
    }

    @Override
    public GTGuiTheme getGuiTheme() {
        return GTGuiThemes.TECTECH_STANDARD;
    }

    @Override
    public ModularPanel buildUI(PosGuiData data, PanelSyncManager syncManager, UISettings uiSettings) {
        return new Gui().build(data, syncManager, uiSettings);
    }

    private class Gui extends MTEHatchBaseGui<MTEStellarController> {

        private Gui() {
            super(MTEStellarController.this);
        }

        @Override
        protected ParentWidget<?> createContentSection(ModularPanel panel, PanelSyncManager syncManager) {
            IntSyncValue signal = new IntSyncValue(MTEStellarController.this::getSignal);
            syncManager.syncValue("signal", signal);
            // spotless:off
            return super.createContentSection(panel, syncManager)
                .child(IKey.dynamic(() -> signalText(signal.getIntValue()))
                    .asWidget()
                    .bottom(0)
                    .left(2))
                .child(SettingsPanel.builder()
                    .addEnumCycleButton(
                        IKey.lang("tt.stellar_controller.control"),
                        Control.class,
                        () -> control,
                        MTEStellarController.this::setControl)
                    .addIntEditor(
                        IKey.lang("tt.stellar_controller.full_load"),
                        () -> fullLoad,
                        MTEStellarController.this::setFullLoad,
                        value -> Math.clamp(value, 1, 100))
                    .build(panel, syncManager, getContentHolderHeight())
                    .horizontalCenter());
            // spotless:on
        }
    }

    /** What the signal does now. */
    private String signalText(int signal) {
        String key = "tt.stellar_controller.signal";
        if (signal == 0) return StatCollector.translateToLocal(key + ".none");
        return StatCollector.translateToLocalFormatted(key, signal)
            + (control == Control.LOAD ? StatCollector.translateToLocalFormatted(key + ".load", toLoad(signal)) : "");
    }

    public enum HatchElement implements IHatchElement<MTEStellarReactor> {

        StellarController;

        @Override
        public String getDisplayName() {
            return StatCollector.translateToLocal(getDescriptionLangKey());
        }

        @Override
        public String getDescriptionLangKey() {
            return "gt.blockmachines.hatch.stellarcontroller.name";
        }

        @Override
        public List<? extends Class<? extends IMetaTileEntity>> mteClasses() {
            return List.of(MTEStellarController.class);
        }

        @Override
        public IGTHatchAdder<? super MTEStellarReactor> adder() {
            return MTEStellarReactor::addStellarControllerToMachineList;
        }

        @Override
        public long count(MTEStellarReactor reactor) {
            return reactor.getStellarControllers()
                .size();
        }
    }
}
