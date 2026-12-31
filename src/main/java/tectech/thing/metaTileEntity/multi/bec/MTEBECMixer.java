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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.google.common.collect.ImmutableMap;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;

import appeng.util.item.AEFluidStack;
import gregtech.api.casing.Casings;
import gregtech.api.enums.Mods;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.logic.ProcessingLogic;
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
import tectech.mechanics.boseEinsteinCondensate.CondensateList;
import tectech.recipe.TecTechRecipeMaps;
import tectech.thing.gui.bec.MTEBECMixerGui;
import tectech.thing.metaTileEntity.hatch.bec.MTEHatchBEC;
import tectech.thing.metaTileEntity.multi.base.MTEBECMultiblockBase;
import tectech.thing.metaTileEntity.multi.structures.BECStructureDefinitions;

/** Mixes two condensates with a solid. Each one comes through a Maxwell Gate, on its own side. */
@IMetaTileEntity.SkipGenerateDescription
public class MTEBECMixer extends MTEBECMultiblockBase<MTEBECMixer> {

    private static final int MAX_PARALLEL = 256;
    private static final CheckRecipeResult NO_GATES = SimpleCheckRecipeResult.ofFailure("no_maxwell_gates");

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
     * one, set to different condensates.
     */
    private Map<Fluid, MTEBECDiode> getGates() {
        Map<Fluid, MTEBECDiode> gates = new HashMap<>();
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
}
