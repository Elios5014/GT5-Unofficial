package tectech.thing.metaTileEntity.multi.stellar;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.defer;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.google.common.collect.ImmutableMap;
import com.google.common.io.ByteArrayDataInput;
import com.gtnewhorizon.structurelib.alignment.IAlignmentLimits;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import com.gtnewhorizon.structurelib.util.Vec3Impl;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.GTMod;
import gregtech.api.casing.Casings;
import gregtech.api.enums.Mods;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.IIconContainer;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.ICasingTextureProvider;
import gregtech.api.interfaces.tileentity.IGregTechDeviceInformation;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEEnhancedMultiBlockBase;
import gregtech.api.modularui2.GTGuiTheme;
import gregtech.api.modularui2.GTGuiThemes;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.error.StructureError;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.OverclockCalculator;
import gregtech.api.util.ParallelHelper;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.render.IMTERenderer;
import io.netty.buffer.ByteBuf;
import tectech.thing.gui.MTEStellarMetalworksGui;

/**
 * Craft module of a {@link MTEStellarReactor}: it shapes metal with the pressure of its full star, for no EU. The
 * reactor looks for it at a fixed place in front of each dock, see {@link MTEStellarReactor#findMetalworks}.
 */
public class MTEStellarMetalworks extends MTEEnhancedMultiBlockBase<MTEStellarMetalworks>
    implements ISurvivalConstructable, ICasingTextureProvider, IMTERenderer {

    /** One controller each. */
    public enum Process {

        BENDING("bender", RecipeMaps.benderRecipes, 0.45, Casings.DwarfCladBendingCasing, StellarModuleShapes.BENDING),
        WIREMILL("wiremill", RecipeMaps.wiremillRecipes, 0.4, Casings.DwarfCladWiremillCasing,
            StellarModuleShapes.WIREMILL),
        CUTTING("cutter", RecipeMaps.cutterRecipes, 0.25, Casings.DwarfCladCuttingCasing, StellarModuleShapes.CUTTING),
        LATHE("lathe", RecipeMaps.latheRecipes, 0.3, Casings.DwarfCladLatheCasing, StellarModuleShapes.LATHE),
        EXTRUDING("extruder", RecipeMaps.extruderRecipes, 0.5, Casings.DwarfCladExtruderCasing,
            StellarModuleShapes.EXTRUDING),
        FORGING("hammer", RecipeMaps.hammerRecipes, 0.55, Casings.DwarfCladForgeCasing, StellarModuleShapes.FORGING);

        public static final Process[] VALUES = values();

        final RecipeMap<?> recipes;
        /** The Black Dwarf share that suits it: shaping needs more pressure than cutting. */
        final double idealBlackShare;
        /** Made from that of the multiblock that does the same job earlier. */
        final Casings casing;
        final String[][] shape;
        /** Those of the single block machine. */
        private final IIconContainer overlay, activeOverlay;

        Process(String machine, RecipeMap<?> recipes, double idealBlackShare, Casings casing, String[][] shape) {
            this.recipes = recipes;
            this.idealBlackShare = idealBlackShare;
            this.casing = casing;
            this.shape = shape;
            overlay = Textures.BlockIcons.custom(Mods.ModIDs.GREG_TECH, "basicmachines/" + machine + "/OVERLAY_FRONT");
            activeOverlay = Textures.BlockIcons
                .custom(Mods.ModIDs.GREG_TECH, "basicmachines/" + machine + "/OVERLAY_FRONT_ACTIVE");
        }

        public String key() {
            return "tt.stellar_metalworks." + name().toLowerCase(Locale.ROOT);
        }
    }

    static final int MAX_PARALLEL = 1024;
    static final double SPEED = 10;
    /** The reactor calls once per second. */
    private static final int LINK_TICKS = 40;
    private static final CheckRecipeResult NO_STAR = SimpleCheckRecipeResult.ofFailure("no_full_star");
    private static final CheckRecipeResult UNSTABLE = SimpleCheckRecipeResult.ofFailure("star_unstable");

    private static final Map<Character, Casings> CASINGS = ImmutableMap.<Character, Casings>builder()
        .put('K', Casings.StellarKeelPlating)
        .put('T', Casings.StellarFrameCasing)
        .put('L', Casings.StellarLightPanel)
        .put('O', Casings.BlackDwarfLightPanel)
        .put('P', Casings.BlackDwarfVentCasing)
        .put('C', Casings.CondensateGuidanceCoil)
        .put('r', Casings.GrateMachineCasing)
        .build();
    private static final IStructureDefinition<MTEStellarMetalworks> STRUCTURE_DEFINITION = createDefinition();

    private final Process process;
    private MTEStellarReactor reactor;
    private int dock;
    private long linkTime;

    /** What the tool shows: nothing, or still, or at work. Last sent by the server. */
    private static final byte ABSENT = 0, STILL = 1, WORKING = 2;
    private byte tool = ABSENT;
    /** On the client: how far the tool has turned in seconds of work, how awake it is, and when it was last drawn. */
    private float turned, work, drawnAt;

    public MTEStellarMetalworks(int id, String name, String nameRegional, Process process) {
        super(id, name, nameRegional);
        this.process = process;
    }

    private MTEStellarMetalworks(String name, Process process) {
        super(name);
        this.process = process;
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTEStellarMetalworks(mName, process);
    }

    // region structure

    private static IStructureDefinition<MTEStellarMetalworks> createDefinition() {
        StructureDefinition.Builder<MTEStellarMetalworks> builder = StructureDefinition.builder();
        for (Process process : Process.VALUES) builder.addShape(process.name(), process.shape);
        CASINGS.forEach((element, casing) -> builder.addElement(element, casing.asElement()));
        return builder
            .addElement(
                'X',
                defer(
                    module -> buildHatchAdder(MTEStellarMetalworks.class)
                        .atLeast(InputBus, OutputBus, InputHatch, OutputHatch)
                        .casingIndex(module.process.casing.getTextureId())
                        .hint(1)
                        .buildAndChain(module.process.casing.asElement())))
            .build();
    }

    /** The recess of the dock holds it one way only, and the star aims at the top of this shape. */
    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        return (d, r, f) -> d.offsetY == 0 && r.isNotRotated() && f.isNotFlipped();
    }

    @Override
    public IStructureDefinition<MTEStellarMetalworks> getStructureDefinition() {
        return STRUCTURE_DEFINITION;
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(
            process.name(),
            stackSize,
            hintsOnly,
            StellarModuleShapes.A,
            StellarModuleShapes.controllerB(process.shape),
            StellarModuleShapes.C);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        return survivalBuildPiece(
            process.name(),
            stackSize,
            StellarModuleShapes.A,
            StellarModuleShapes.controllerB(process.shape),
            StellarModuleShapes.C,
            elementBudget,
            env,
            false,
            true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity baseMetaTileEntity, ItemStack stack, List<StructureError> errors) {
        // The star changes without an event that would look for a recipe again
        doPeriodicChecks = true;
        if (!checkPiece(
            process.name(),
            StellarModuleShapes.A,
            StellarModuleShapes.controllerB(process.shape),
            StellarModuleShapes.C,
            errors)) return;
        checkHasInputBus(errors);
        checkHasOutputBus(errors);
    }

    // endregion

    // region star

    void link(MTEStellarReactor reactor, int dock) {
        this.reactor = reactor;
        this.dock = dock;
        linkTime = getWorldTime();
    }

    private long getWorldTime() {
        return getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime();
    }

    /** Where it stands, for the reactor that it is linked to. */
    int getDock() {
        return dock;
    }

    /** Whether a full star gives its power to this module. */
    public boolean isPowered() {
        return reactor != null && getWorldTime() - linkTime <= LINK_TICKS
            && !reactor.isPaused()
            && reactor.feedsMetalworks();
    }

    /** Why it has no power, as a part of a lang key. */
    public String getObstacle() {
        if (reactor == null || !reactor.isValid()) return "no_star";
        return reactor.isPaused() ? "paused" : reactor.isCondensing() ? "condensing" : "no_star";
    }

    boolean isCrafting() {
        // The reactor may still know a module that was just broken
        return isValid() && mMachine && mMaxProgresstime > 0 && isPowered();
    }

    /** Of the last recipe. Not saved, so a restart counts as the maximum until the next one. */
    private double use = 1;

    /** How much of its maximum it uses. */
    double getUse() {
        return isCrafting() ? use : 0;
    }

    public Process getProcess() {
        return process;
    }

    /**
     * Times the speed of the recipe. Yields above 100% make it faster instead of adding outputs: an extra plate would
     * be recycled into free metal.
     */
    public double getSpeed() {
        if (!isPowered()) return 0;
        DwarfStar star = reactor.getStar();
        return SPEED * star.bonus(star.mix[DwarfStar.BLACK], process.idealBlackShare, reactor.getStarMass())
            * star.surplus();
    }

    /** Part of the outputs that is kept. */
    public double getYield() {
        return isPowered() ? reactor.getStar()
            .yield() : 0;
    }

    /** The star took everything with it. */
    void collapse() {
        if (!isValid() || mMaxProgresstime == 0) return;
        boolean allowed = getBaseMetaTileEntity().isAllowedToWork();
        stopMachine(MTEStellarReactor.COLLAPSED);
        // It waits for the next star
        if (allowed) getBaseMetaTileEntity().enableWorking();
    }

    // endregion

    // region tool

    @Override
    public void onPostTick(IGregTechTileEntity base, long tick) {
        super.onPostTick(base, tick);
        if (!base.isServerSide() || tick % 10 != 0) return;
        byte now = !mMachine ? ABSENT : isCrafting() ? WORKING : STILL;
        if (now == tool) return;
        tool = now;
        StellarReadout.send(this, base);
    }

    @Override
    public void writeToStream(ByteBuf buffer) {
        super.writeToStream(buffer);
        buffer.writeByte(tool);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void readFromStream(ByteBuf buffer) {
        super.readFromStream(buffer);
        tool = buffer.readByte();
    }

    @Override
    public void encodeRenderData(ByteBuf buffer) {
        buffer.writeByte(tool);
    }

    @Override
    public void decodeRenderData(ByteArrayDataInput buffer) {
        tool = buffer.readByte();
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox(int x, int y, int z) {
        return IMTERenderer.super.getRenderBoundingBox(x, y, z).expand(11, 11, 11);
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return 128 * 128;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderTESR(double x, double y, double z, float timeSinceLastTick) {
        if (tool == ABSENT) return;
        float now = GTMod.clientProxy()
            .getAnimationRenderTicks() / 20F;
        float passed = Math.max(0, Math.min(0.1F, now - drawnAt));
        drawnAt = now;
        work += ((tool == WORKING ? 1 : 0) - work) * Math.min(1, 2 * passed);
        // It barely moves while it waits
        turned += passed * (0.08F + 0.92F * work);
        Vec3Impl middle = getExtendedFacing()
            .getWorldOffset(new Vec3Impl(0, 0, StellarModuleShapes.DEPTH / 2 - StellarModuleShapes.C));
        RenderStellarReactor.drawTool(
            (float) x + 0.5F + middle.get0(),
            (float) y - 1,
            (float) z + 0.5F + middle.get2(),
            (float) Math.atan2(middle.get0(), middle.get2()),
            process.ordinal(),
            turned,
            work,
            getBaseMetaTileEntity().getWorld()
                .getLightBrightness(
                    getBaseMetaTileEntity().getXCoord() + middle.get0(),
                    getBaseMetaTileEntity().getYCoord() + 2,
                    getBaseMetaTileEntity().getZCoord() + middle.get2()));
    }

    // endregion

    // region processing

    @Override
    public RecipeMap<?> getRecipeMap() {
        return process.recipes;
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

            @Override
            protected double calculateDuration(@NotNull GTRecipe recipe, @NotNull ParallelHelper helper,
                @NotNull OverclockCalculator calculator) {
                // A batch does not count as more parallels
                use = Math.min(1, helper.getCurrentParallel() / helper.getDurationMultiplierDouble() / MAX_PARALLEL);
                return super.calculateDuration(recipe, helper, calculator);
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
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new MTEStellarMetalworksGui(this);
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
        return process.casing.getCasingTexture();
    }

    @Override
    public ITexture[] getTexture(IGregTechTileEntity baseMetaTileEntity, ForgeDirection side, ForgeDirection facing,
        int colorIndex, boolean active, boolean redstoneLevel) {
        if (side != facing) return new ITexture[] { getCasingTexture() };
        return new ITexture[] { getCasingTexture(), TextureFactory.builder()
            .addIcon(active ? process.activeOverlay : process.overlay)
            .extFacing()
            .build() };
    }

    @SideOnly(Side.CLIENT)
    @Override
    protected SoundResource getActivitySoundLoop() {
        return SoundResource.GTCEU_LOOP_MOTOR;
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        MultiblockTooltipBuilder tt = new MultiblockTooltipBuilder();
        tt.addMachineType(StatCollector.translateToLocal(process.key() + ".type"))
            .addMarkdown(
                new ResourceLocation(Mods.ModIDs.GREG_TECH, "stellar-metalworks"),
                ImmutableMap.of("ideal", Math.round(100 * process.idealBlackShare)))
            .addStaticParallelInfo(MAX_PARALLEL)
            .beginStructureBlock(
                process.shape[0][0].length(),
                process.shape[0].length,
                StellarModuleShapes.DEPTH,
                false)
            .addController(StatCollector.translateToLocal("tt.tooltip.stellar_metalworks.controller"));
        // At least two of them are buses
        int casings = StellarShapes.count(process.shape, 'X');
        tt.addCasing("0-" + (casings - 2), process.casing.getLocalizedName(), false);
        CASINGS.forEach((element, casing) -> {
            int count = StellarShapes.count(process.shape, element);
            if (count > 0) tt.addCasing("" + count, casing.getLocalizedName(), false);
        });
        String hatches = StatCollector
            .translateToLocalFormatted("tt.tooltip.stellar_metalworks.hatches", process.casing.getLocalizedName());
        tt.addInputBus("1+", hatches, 1)
            .addOutputBus("1+", hatches, 1)
            .addInputHatch("0+", hatches, 1)
            .addOutputHatch("0+", hatches, 1)
            .toolTipFinisher();
        return tt;
    }

    // endregion
}
