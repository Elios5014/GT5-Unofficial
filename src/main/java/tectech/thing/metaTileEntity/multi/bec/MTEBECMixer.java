package tectech.thing.metaTileEntity.multi.bec;

import static gregtech.api.casing.Casings.CoherencePreservingPlasmaConduit;
import static gregtech.api.casing.Casings.CondensateGuidanceCoil;
import static gregtech.api.casing.Casings.CondensateTransformativeCoil;
import static gregtech.api.casing.Casings.ConflictInducementCasing;
import static gregtech.api.casing.Casings.ElectromagneticWaveguide;
import static gregtech.api.casing.Casings.ElectromagneticallyIsolatedCasing;
import static gregtech.api.casing.Casings.FineStructureConstantManipulator;
import static gregtech.api.casing.Casings.NanochipComplexGlass;
import static gregtech.api.casing.Casings.PeaceEnforcementCasing;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.OutputBus;
import static gregtech.api.enums.HatchElement.OutputHatch;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.google.common.collect.ImmutableMap;
import com.google.common.io.ByteArrayDataInput;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.util.Vec3Impl;

import appeng.util.item.AEFluidStack;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.GTMod;
import gregtech.api.casing.Casings;
import gregtech.api.enums.CondensateType;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.Mods;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.net.GTPacketClientMTERendererData;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.render.TextureFactory;
import gregtech.api.structure.StructureWrapperTooltipBuilder;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.OverclockCalculator;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.render.IMTERenderer;
import io.netty.buffer.ByteBuf;
import tectech.mechanics.boseEinsteinCondensate.CondensateList;
import tectech.recipe.TecTechRecipeMaps;
import tectech.thing.gui.bec.MTEBECMixerGui;
import tectech.thing.metaTileEntity.hatch.bec.MTEHatchBEC;
import tectech.thing.metaTileEntity.multi.base.MTEBECMultiblockBase;
import tectech.thing.metaTileEntity.multi.structures.BECStructureDefinitions;

/** Mixes two condensates with a solid. Each one comes through a Maxwell Gate, on its own side. */
@IMetaTileEntity.SkipGenerateDescription
public class MTEBECMixer extends MTEBECMultiblockBase<MTEBECMixer> implements IMTERenderer {

    private static final int MAX_PARALLEL = 256;
    private static final CheckRecipeResult NO_GATES = SimpleCheckRecipeResult.ofFailure("no_maxwell_gates");

    /** Of the center of the vessel, from the controller, in the axes of the structure. */
    private static final int VESSEL_B = -7, VESSEL_C = 9;

    // What the animation shows. Set by the server, then sent to the client.
    private boolean shownFormed, shownRunning, recipeChanged;
    private int shownParallels;
    /** Ordinals of the condensates on the negative A side and on the other one, then color of the output fluid. */
    private final int[] shownMix = { -1, -1, -1 };
    /** In ticks. */
    private float shownProgress;
    private int shownDuration;

    // On the client
    private float level, flow;
    /** What is left of the last product when the next recipe starts, from 1 to 0. */
    private float leftover;
    private float lastFrame = Float.NaN;
    private ExtendedFacing axesFacing;
    /** World directions of the A, B and C axes of the structure, then the center of the vessel. */
    private final float[] axes = new float[9], center = new float[3];

    public MTEBECMixer(int aID, String aName) {
        super(aID, aName);
    }

    protected MTEBECMixer(MTEBECMixer prototype) {
        super(prototype);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity aTileEntity) {
        return new MTEBECMixer(this);
    }

    @Override
    public String[][] getDefinition() {
        return BECStructureDefinitions.BEC_MIXER;
    }

    @Override
    public IStructureDefinition<MTEBECMixer> compile(String[][] definition) {
        structure.addCasing('A', CoherencePreservingPlasmaConduit);
        structure.addCasing('B', ElectromagneticallyIsolatedCasing);
        structure.addCasing('C', FineStructureConstantManipulator);
        structure.addCasing('D', ConflictInducementCasing);
        structure.addCasing('E', PeaceEnforcementCasing);
        structure.addCasing('F', CondensateTransformativeCoil);
        structure.addCasing('G', CondensateGuidanceCoil);
        structure.addCasing('H', ElectromagneticWaveguide);
        structure.addCasing('K', NanochipComplexGlass);
        structure.addCasing('1', ElectromagneticallyIsolatedCasing)
            .withHatches(1, 14, Arrays.asList(InputBus, OutputBus, OutputHatch, Energy, ExoticEnergy));
        structure.addCasing('2', FineStructureConstantManipulator)
            .withHatches(2, 2, Arrays.asList(BECHatches.Hatch));

        return structure.buildStructure(definition);
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        StructureWrapperTooltipBuilder<MTEBECMixer> tt = new StructureWrapperTooltipBuilder<>(structure);

        tt.addMachineType("BEC Mixer")
            .addMarkdown(
                new ResourceLocation(Mods.ModIDs.GREG_TECH, "bec-mixer"),
                ImmutableMap.of("max_parallel", MAX_PARALLEL))
            .addSupportAny();

        tt.beginStructureBlock(21, 19, 19, true)
            .addController(StatCollector.translateToLocal("GT5U.tooltip.bec-mixer.controller-pos"));
        addCasing(tt, "283-294", ElectromagneticallyIsolatedCasing);
        addCasing(tt, "276", NanochipComplexGlass);
        addCasing(tt, "208", ConflictInducementCasing);
        addCasing(tt, "191", PeaceEnforcementCasing);
        addCasing(tt, "94", CoherencePreservingPlasmaConduit);
        addCasing(tt, "86", CondensateTransformativeCoil);
        addCasing(tt, "49", ElectromagneticWaveguide);
        addCasing(tt, "41-42", FineStructureConstantManipulator);
        addCasing(tt, "8", CondensateGuidanceCoil);
        String hatches = StatCollector.translateToLocal("GT5U.tooltip.bec-mixer.hatch-pos");
        tt.addEnergyHatch("1+", hatches, 1)
            .addInputBus("1+", hatches, 1)
            .addOutputHatch("0+", hatches, 1)
            .addOutputBus("0+", hatches, 1)
            .addMiscHatch(
                "2",
                "Bose-Einstein Condensate Hatch",
                StatCollector.translateToLocal("GT5U.tooltip.bec-mixer.bec-hatch-pos"),
                2)
            .toolTipFinisher();
        return tt;
    }

    private static void addCasing(MultiblockTooltipBuilder tt, String count, Casings casing) {
        tt.addCasing(count, casing.getLocalizedName(), false);
    }

    @Override
    public ITexture getCasingTexture() {
        return ElectromagneticallyIsolatedCasing.getCasingTexture();
    }

    @Override
    protected ITexture getActiveTexture() {
        return TextureFactory.builder()
            .addIcon(Textures.BlockIcons.BEC_GENERATOR_ACTIVE)
            .extFacing()
            .glow()
            .build();
    }

    @Override
    public RecipeMap<?> getRecipeMap() {
        return TecTechRecipeMaps.condensateMixingRecipes;
    }

    @Override
    protected SoundResource getActivitySoundLoop() {
        return SoundResource.GT_MACHINES_BEC_GENERATOR;
    }

    @Override
    protected boolean useMui2() {
        return true;
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new MTEBECMixerGui(this);
    }

    @Override
    public int getMaxParallelRecipes() {
        return MAX_PARALLEL;
    }

    @Override
    public boolean supportsVoidProtection() {
        return true;
    }

    /**
     * The Maxwell Gate behind each hatch, with the only condensate that it lets through. Empty unless both sides have
     * one, set to different condensates. In the order of the hatches.
     */
    private Map<Fluid, MTEBECDiode> getGates() {
        Map<Fluid, MTEBECDiode> gates = new LinkedHashMap<>();
        for (MTEHatchBEC hatch : mBECHatches) {
            var neighbours = getRoutedNeighbours(Collections.singletonList(hatch));
            if (neighbours.size() != 1 || !(neighbours.get(0)
                .element() instanceof MTEBECDiode gate)) return Collections.emptyMap();
            Set<Fluid> filters = new HashSet<>(gate.getCondensateFilters());
            filters.remove(null);
            if (filters.size() != 1) return Collections.emptyMap();
            gates.put(
                filters.iterator()
                    .next(),
                gate);
        }
        return gates.size() == 2 ? gates : Collections.emptyMap();
    }

    @Override
    protected @NotNull CheckRecipeResult doCheckRecipe() {
        return network == null || getGates().isEmpty() ? NO_GATES : super.doCheckRecipe();
    }

    /** What the gates let through. */
    public CondensateList getCondensates() {
        CondensateList condensates = new CondensateList();
        if (network != null) {
            getGates().forEach((fluid, gate) -> {
                long amount = network.getStoredCondensate(gate, fluid);
                if (amount > 0) condensates.addTo(fluid, amount);
            });
        }
        return condensates;
    }

    @Override
    public ArrayList<FluidStack> getStoredFluidsForColor(Optional<Byte> color) {
        return new ArrayList<>(getCondensates().toFluidStacks());
    }

    @Override
    protected ProcessingLogic createProcessingLogic() {
        return new ProcessingLogic() {

            @NotNull
            @Override
            protected OverclockCalculator createOverclockCalculator(@NotNull GTRecipe recipe) {
                return OverclockCalculator.ofNoOverclock(recipe);
            }

            @NotNull
            @Override
            protected CheckRecipeResult onRecipeStart(@NotNull GTRecipe recipe) {
                Map<Fluid, MTEBECDiode> gates = getGates();
                for (FluidStack condensate : recipe.mFluidInputs) {
                    network.drainCondensate(
                        gates.get(condensate.getFluid()),
                        AEFluidStack.create(condensate)
                            .setStackSize((long) condensate.amount * calculatedParallels));
                }
                showRecipe(recipe, gates, calculatedParallels);
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }
        }.setMaxParallelSupplier(this::getTrueParallel);
    }

    @Override
    protected void setProcessingLogicPower(ProcessingLogic logic) {
        useLongPower = true;
        logic.setAvailableVoltage(getMaxInputEu());
        logic.setAvailableAmperage(1);
        logic.setUnlimitedTierSkips();
    }

    // region Animation

    private void showRecipe(GTRecipe recipe, Map<Fluid, MTEBECDiode> gates, int parallels) {
        updateAxes();
        IGregTechTileEntity tile = getBaseMetaTileEntity();
        int hatchIndex = 0;
        for (Fluid fluid : gates.keySet()) {
            IGregTechTileEntity hatch = mBECHatches.get(hatchIndex++)
                .getBaseMetaTileEntity();
            float a = (hatch.getXCoord() - tile.getXCoord()) * axes[0]
                + (hatch.getYCoord() - tile.getYCoord()) * axes[1]
                + (hatch.getZCoord() - tile.getZCoord()) * axes[2];
            CondensateType type = CondensateType.getCondensateType(fluid);
            shownMix[a < 0 ? 0 : 1] = type == null ? -1 : type.ordinal();
        }
        shownMix[2] = recipe.mFluidOutputs.length > 0 ? recipe.mFluidOutputs[0].getFluid()
            .getColor() & 0xFFFFFF : -1;
        shownParallels = parallels;
        recipeChanged = true;
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        super.onPostTick(baseMetaTileEntity, tick);
        if (!baseMetaTileEntity.isServerSide()) return;
        boolean running = mMachine && mMaxProgresstime > 0;
        if (mMachine == shownFormed && running == shownRunning && !recipeChanged) return;
        shownFormed = mMachine;
        shownRunning = running;
        recipeChanged = false;
        int x = baseMetaTileEntity.getXCoord(), z = baseMetaTileEntity.getZCoord();
        GTValues.NW.sendPacketToAllPlayersInRange(
            baseMetaTileEntity.getWorld(),
            new GTPacketClientMTERendererData(x, baseMetaTileEntity.getYCoord(), z, this),
            x,
            z);
    }

    @Override
    public void encodeRenderData(ByteBuf buffer) {
        buffer.writeBoolean(shownFormed);
        buffer.writeBoolean(shownRunning);
        buffer.writeShort(shownParallels);
        for (int value : shownMix) buffer.writeInt(value);
        buffer.writeInt(mProgresstime);
        buffer.writeInt(mMaxProgresstime);
    }

    @Override
    public void decodeRenderData(ByteArrayDataInput buffer) {
        shownFormed = buffer.readBoolean();
        shownRunning = buffer.readBoolean();
        shownParallels = buffer.readShort();
        for (int i = 0; i < shownMix.length; i++) shownMix[i] = buffer.readInt();
        showProgress(buffer.readInt(), buffer.readInt());
    }

    @Override
    public void writeToStream(ByteBuf buffer) {
        super.writeToStream(buffer);
        encodeRenderData(buffer);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void readFromStream(ByteBuf buffer) {
        super.readFromStream(buffer);
        shownFormed = buffer.readBoolean();
        shownRunning = buffer.readBoolean();
        shownParallels = buffer.readShort();
        for (int i = 0; i < shownMix.length; i++) shownMix[i] = buffer.readInt();
        showProgress(buffer.readInt(), buffer.readInt());
    }

    private void showProgress(int progress, int duration) {
        // A stopped mixer fades out as it is
        if (!shownRunning) return;
        leftover = shownDuration > 0 ? level * Math.min(1, shownProgress / shownDuration) : 0;
        shownProgress = progress;
        shownDuration = duration;
    }

    /** Over the glass behind it. */
    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderTESR(double x, double y, double z, float timeSinceLastTick) {
        float now = GTMod.clientProxy()
            .getAnimationRenderTicks();
        // Already running when first seen: no soft start
        float elapsed = Float.isNaN(lastFrame) ? 20 : Math.max(0, now - lastFrame);
        lastFrame = now;
        // One second from stopped to running
        level = !shownFormed ? 0 : shownRunning ? Math.min(1, level + elapsed / 20) : Math.max(0, level - elapsed / 20);
        if (level <= 0) return;
        // Three times as fast at the maximum parallel
        float speed = 1 + 2 * (float) (Math.log(Math.max(1, shownParallels)) / Math.log(MAX_PARALLEL));
        flow = (flow + elapsed * speed * 0.03F) % 4096;
        if (shownRunning) shownProgress += elapsed;
        leftover = Math.max(0, leftover - elapsed / 30);
        float progress = shownDuration > 0 ? Math.min(1, shownProgress / shownDuration) : 0;
        updateAxes();
        RenderBECMixer.render(
            axes,
            (float) x + 0.5F + center[0],
            (float) y + 0.5F + center[1],
            (float) z + 0.5F + center[2],
            level,
            flow,
            Math.max(progress, leftover),
            shownCondensate(0),
            shownCondensate(1),
            shownMix[2]);
    }

    private CondensateType shownCondensate(int side) {
        int ordinal = shownMix[side];
        return ordinal >= 0 && ordinal < CondensateType.VALUES.length ? CondensateType.VALUES[ordinal] : null;
    }

    /** Only allocates when the controller is turned. */
    private void updateAxes() {
        ExtendedFacing facing = getExtendedFacing();
        if (facing == axesFacing) return;
        axesFacing = facing;
        for (int axis = 0; axis < 3; axis++) {
            var direction = facing
                .getWorldOffset(new Vec3Impl(axis == 0 ? 1 : 0, axis == 1 ? 1 : 0, axis == 2 ? 1 : 0));
            axes[3 * axis] = direction.get0();
            axes[3 * axis + 1] = direction.get1();
            axes[3 * axis + 2] = direction.get2();
        }
        for (int i = 0; i < 3; i++) center[i] = VESSEL_B * axes[3 + i] + VESSEL_C * axes[6 + i];
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox(int x, int y, int z) {
        updateAxes();
        return IMTERenderer.super.getRenderBoundingBox(x, y, z).offset(center[0], center[1], center[2])
            .expand(5, 5, 5);
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return 128 * 128;
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        tag.setInteger("shownParallels", shownParallels);
        tag.setIntArray("shownMix", shownMix);
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        shownParallels = tag.getInteger("shownParallels");
        int[] mix = tag.getIntArray("shownMix");
        if (mix.length == shownMix.length) System.arraycopy(mix, 0, shownMix, 0, mix.length);
    }

    // endregion
}
