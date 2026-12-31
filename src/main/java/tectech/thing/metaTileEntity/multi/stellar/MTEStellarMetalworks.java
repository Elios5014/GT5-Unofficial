package tectech.thing.metaTileEntity.multi.stellar;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static gregtech.api.casing.Casings.BlackDwarfLightPanel;
import static gregtech.api.casing.Casings.BlackDwarfVentCasing;
import static gregtech.api.casing.Casings.CondensateGuidanceCoil;
import static gregtech.api.casing.Casings.ElectromagneticallyIsolatedCasing;
import static gregtech.api.casing.Casings.NanochipComplexGlass;
import static gregtech.api.casing.Casings.StellarFrameCasing;
import static gregtech.api.casing.Casings.StellarHullPlating;
import static gregtech.api.casing.Casings.StellarKeelPlating;
import static gregtech.api.casing.Casings.StellarLightPanel;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_ON;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.google.common.collect.ImmutableMap;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.casing.Casings;
import gregtech.api.enums.Mods;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.ICasingTextureProvider;
import gregtech.api.interfaces.tileentity.IGregTechDeviceInformation;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEEnhancedMultiBlockBase;
import gregtech.api.modularui2.GTGuiTextures;
import gregtech.api.modularui2.GTGuiTheme;
import gregtech.api.modularui2.GTGuiThemes;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.OverclockCalculator;
import gregtech.api.util.ParallelHelper;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import tectech.thing.gui.MTEStellarMetalworksGui;

/**
 * Craft module of a {@link MTEStellarReactor}: it shapes metal with the pressure of its full star, for no EU. The
 * reactor looks for it at a fixed place in front of each dock, see {@link MTEStellarReactor#findMetalworks}.
 */
public class MTEStellarMetalworks extends MTEEnhancedMultiBlockBase<MTEStellarMetalworks>
    implements ISurvivalConstructable, ICasingTextureProvider {

    /** In the order of the machine modes. */
    public enum Process {

        BENDING(RecipeMaps.benderRecipes, 0.45),
        WIREMILL(RecipeMaps.wiremillRecipes, 0.4),
        CUTTING(RecipeMaps.cutterRecipes, 0.25),
        LATHE(RecipeMaps.latheRecipes, 0.3),
        EXTRUDING(RecipeMaps.extruderRecipes, 0.5),
        FORGING(RecipeMaps.hammerRecipes, 0.55);

        static final Process[] VALUES = values();

        final RecipeMap<?> recipes;
        /** The Black Dwarf share that suits it: shaping needs more pressure than cutting. */
        final double idealBlackShare;

        Process(RecipeMap<?> recipes, double idealBlackShare) {
            this.recipes = recipes;
            this.idealBlackShare = idealBlackShare;
        }
    }

    static final int MAX_PARALLEL = 1024;
    static final double SPEED = 10;
    /** The reactor calls once per second. */
    private static final int LINK_TICKS = 40;
    private static final CheckRecipeResult NO_STAR = SimpleCheckRecipeResult.ofFailure("no_full_star");
    private static final CheckRecipeResult UNSTABLE = SimpleCheckRecipeResult.ofFailure("star_unstable");

    private static final String PIECE = "main";
    private static final IStructureDefinition<MTEStellarMetalworks> STRUCTURE_DEFINITION = createDefinition();

    private MTEStellarReactor reactor;
    private long linkTime;

    public MTEStellarMetalworks(int id, String name, String nameRegional) {
        super(id, name, nameRegional);
    }

    public MTEStellarMetalworks(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTEStellarMetalworks(mName);
    }

    // region structure

    private static IStructureDefinition<MTEStellarMetalworks> createDefinition() {
        String[] ends = { "  HTTTH  ", " HTTLTTH ", "HTBBBBBTH", "HLBBCBBLH", "HTBBBBBTH", " TKKKKKT ", "  KKKKK  " };
        String[] ribs = { "  HTOTH  ", " HTTOTTH ", "HTT B TTH", "OO BCB OO", "HTT B TTH", " TKKKKKT ", "  KKKKK  " };
        String[] bay = { "  TOOOT  ", " GG   GG ", "G   B   G", "G  BCB  G", "G   B   G", " KK   KK ", "  KKKKK  " };
        return StructureDefinition.<MTEStellarMetalworks>builder()
            .addShape(
                PIECE,
                new String[][] {
                    { "         ", "  HTTTH  ", " OIIIIIO ", " OII~IIO ", " OIIIIIO ", "  TTTTT  ", "         " }, ends,
                    ribs, bay, bay, bay, ribs, ends,
                    { "         ", "  TTTTT  ", " TPPPPPT ", " TPBBBPT ", " TPPPPPT ", "  KKKKK  ", "         " } })
            .addElement('T', StellarFrameCasing.asElement())
            .addElement('H', StellarHullPlating.asElement())
            .addElement('K', StellarKeelPlating.asElement())
            .addElement('L', StellarLightPanel.asElement())
            .addElement('O', BlackDwarfLightPanel.asElement())
            .addElement('P', BlackDwarfVentCasing.asElement())
            .addElement('B', ElectromagneticallyIsolatedCasing.asElement())
            .addElement('C', CondensateGuidanceCoil.asElement())
            .addElement('G', NanochipComplexGlass.asElement())
            .addElement(
                'I',
                buildHatchAdder(MTEStellarMetalworks.class).atLeast(InputBus, OutputBus, InputHatch, OutputHatch)
                    .casingIndex(StellarFrameCasing.getTextureId())
                    .hint(1)
                    .buildAndChain(StellarFrameCasing.asElement()))
            .build();
    }

    @Override
    public IStructureDefinition<MTEStellarMetalworks> getStructureDefinition() {
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(PIECE, stackSize, hintsOnly, 4, 3, 0);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(PIECE, stackSize, 4, 3, 0, elementBudget, env, false, true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity baseMetaTileEntity, ItemStack stack, List<StructureError> errors) {
        if (!checkPiece(PIECE, 4, 3, 0, errors)) return;
        checkHasInputBus(errors);
        checkHasOutputBus(errors);
    }

    // endregion

    // region star

    void link(MTEStellarReactor reactor) {
        this.reactor = reactor;
        linkTime = getWorldTime();
    }

    private long getWorldTime() {
        return getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime();
    }

    /** Whether a full star gives its power to this module. */
    public boolean isPowered() {
        return reactor != null && getWorldTime() - linkTime <= LINK_TICKS
            && !reactor.isPaused()
            && reactor.feedsMetalworks();
    }

    boolean isCrafting() {
        return mMachine && mMaxProgresstime > 0 && isPowered();
    }

    /** How much of its maximum it uses. */
    double getUse() {
        // The parallels are unknown until the first recipe after a restart
        int parallels = processingLogic.getCurrentParallels();
        return !isCrafting() ? 0 : parallels == 0 ? 1 : Math.min(1, (double) parallels / MAX_PARALLEL);
    }

    public Process getProcess() {
        return Process.VALUES[Math.floorMod(machineMode, Process.VALUES.length)];
    }

    /**
     * Times the speed of the recipe. Yields above 100% make it faster instead of adding outputs: an extra plate would
     * be recycled into free metal.
     */
    public double getSpeed() {
        if (!isPowered()) return 0;
        DwarfStar star = reactor.getStar();
        return SPEED * star.metalBonus(getProcess().idealBlackShare, reactor.getStarMass())
            * Math.max(1, star.efficiency());
    }

    /** Part of the outputs that is kept. */
    public double getYield() {
        return isPowered() ? Math.min(
            1,
            reactor.getStar()
                .efficiency())
            : 0;
    }

    /** The star took everything with it. */
    void collapse() {
        if (mMaxProgresstime == 0) return;
        boolean allowed = getBaseMetaTileEntity().isAllowedToWork();
        stopMachine(MTEStellarReactor.COLLAPSED);
        // It waits for the next star
        if (allowed) getBaseMetaTileEntity().enableWorking();
    }

    // endregion

    // region processing

    @Override
    public RecipeMap<?> getRecipeMap() {
        return getProcess().recipes;
    }

    @Override
    public @NotNull Collection<RecipeMap<?>> getAvailableRecipeMaps() {
        return Arrays.stream(Process.VALUES)
            .map(process -> process.recipes)
            .collect(Collectors.toList());
    }

    @Override
    public int getMaxParallelRecipes() {
        return MAX_PARALLEL;
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {

            @NotNull
            @Override
            protected CheckRecipeResult validateRecipe(@NotNull GTRecipe recipe) {
                if (!isPowered()) return NO_STAR;
                return reactor.getStar().instability >= StellarTier.CRITICAL_INSTABILITY ? UNSTABLE
                    : CheckRecipeResultRegistry.SUCCESSFUL;
            }

            /** Once a batch takes one tick, more speed becomes more parallels. */
            @NotNull
            @Override
            protected OverclockCalculator createOverclockCalculator(@NotNull GTRecipe recipe) {
                double duration = recipe.mDuration / getSpeed();
                return super.createOverclockCalculator(recipe).setNoOverclock(true)
                    .setDurationUnderOneTickSupplier(() -> duration);
            }

            @NotNull
            @Override
            protected ParallelHelper createParallelHelper(@NotNull GTRecipe recipe) {
                return super.createParallelHelper(recipe).setChanceMultiplier(getYield());
            }

            /** The price is the export that the star loses meanwhile. */
            @NotNull
            @Override
            protected CheckRecipeResult onRecipeStart(@NotNull GTRecipe recipe) {
                overwriteCalculatedEut(0);
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }
        }.setMaxParallelSupplier(this::getTrueParallel);
    }

    @Override
    protected void setProcessingLogicPower(ProcessingLogic logic) {
        logic.setAvailableVoltage(isPowered() ? reactor.getStarOutput() : 0);
        logic.setAvailableAmperage(1);
        logic.setUnlimitedTierSkips();
    }

    /** It waits, with its progress, while the star has no power to give. */
    @Override
    public boolean onRunningTick(ItemStack stack) {
        return isPowered();
    }

    // endregion

    // region interface

    @Override
    public boolean supportsMachineModeSwitch() {
        return true;
    }

    @Override
    public int nextMachineMode() {
        return (machineMode + 1) % Process.VALUES.length;
    }

    @Override
    public String getMachineModeKey() {
        return "tt.stellar_metalworks.mode." + machineMode;
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new MTEStellarMetalworksGui(this).withMachineModeIcons(
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_BENDING,
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_WIREMILL,
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_CUTTING,
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_LATHE,
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_LPF_METAL,
            GTGuiTextures.OVERLAY_BUTTON_MACHINEMODE_FORGING);
    }

    @Override
    public GTGuiTheme getGuiTheme() {
        return GTGuiThemes.TECTECH_STANDARD;
    }

    @Override
    public String[] getInfoData() {
        List<String> info = new ArrayList<>(Arrays.asList(super.getInfoData()));
        info.add(
            IGregTechDeviceInformation
                .encode("tt.gui.stellar_metalworks.speed", formatNumber(Math.round(100 * getSpeed()))));
        info.add(
            IGregTechDeviceInformation
                .encode("tt.gui.stellar_metalworks.yield", formatNumber(Math.round(100 * getYield()))));
        return info.toArray(new String[0]);
    }

    @Override
    public boolean supportsVoidProtection() {
        return true;
    }

    @Override
    public boolean supportsBatchMode() {
        return true;
    }

    @Override
    public boolean supportsInputSeparation() {
        return true;
    }

    @Override
    public boolean supportsSingleRecipeLocking() {
        return true;
    }

    @Override
    public boolean getDefaultHasMaintenanceChecks() {
        return false;
    }

    @Override
    public ITexture getCasingTexture() {
        return StellarFrameCasing.getCasingTexture();
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity baseMetaTileEntity, ForgeDirection side, ForgeDirection facing,
        int colorIndex, boolean active, boolean redstoneLevel) {
        return Textures.BlockIcons.createTextureWithCasing(
            this,
            side,
            facing,
            active,
            OVERLAY_DTPF_OFF,
            OVERLAY_DTPF_OFF_GLOW,
            OVERLAY_DTPF_ON,
            OVERLAY_DTPF_ON);
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected SoundResource getActivitySoundLoop() {
        return SoundResource.GTCEU_LOOP_MOTOR;
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        MultiblockTooltipBuilder tt = new MultiblockTooltipBuilder();
        tt.addMachineType(StatCollector.translateToLocal("tt.tooltip.stellar_metalworks.type"))
            .addMarkdown(new ResourceLocation(Mods.ModIDs.GREG_TECH, "stellar-metalworks"), ImmutableMap.of())
            .addStaticParallelInfo(MAX_PARALLEL)
            .beginStructureBlock(9, 7, 9, false)
            .addController(StatCollector.translateToLocal("tt.tooltip.stellar_metalworks.controller"));
        addCasing(tt, "83-95", StellarFrameCasing);
        addCasing(tt, "72", StellarKeelPlating);
        addCasing(tt, "51", ElectromagneticallyIsolatedCasing);
        addCasing(tt, "38", StellarHullPlating);
        addCasing(tt, "30", NanochipComplexGlass);
        addCasing(tt, "27", BlackDwarfLightPanel);
        addCasing(tt, "12", BlackDwarfVentCasing);
        addCasing(tt, "7", CondensateGuidanceCoil);
        addCasing(tt, "6", StellarLightPanel);
        String hatches = StatCollector.translateToLocal("tt.tooltip.stellar_metalworks.hatches");
        tt.addInputBus("1+", hatches, 1)
            .addOutputBus("1+", hatches, 1)
            .addInputHatch("0+", hatches, 1)
            .addOutputHatch("0+", hatches, 1)
            .toolTipFinisher();
        return tt;
    }

    private static void addCasing(MultiblockTooltipBuilder tt, String count, Casings casing) {
        tt.addCasing(count, casing.getLocalizedName(), false);
    }

    // endregion
}
