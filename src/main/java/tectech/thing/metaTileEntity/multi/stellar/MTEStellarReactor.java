package tectech.thing.metaTileEntity.multi.stellar;

import static com.gtnewhorizon.gtnhlib.util.numberformatting.NumberFormatUtil.formatNumber;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.isAir;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.lazy;
import static com.gtnewhorizon.structurelib.structure.StructureUtility.ofBlock;
import static gregtech.api.casing.Casings.BlackDwarfLightPanel;
import static gregtech.api.casing.Casings.BlackDwarfVentCasing;
import static gregtech.api.casing.Casings.CondensateGuidanceCoil;
import static gregtech.api.casing.Casings.ElectromagneticallyIsolatedCasing;
import static gregtech.api.casing.Casings.FineStructureConstantManipulator;
import static gregtech.api.casing.Casings.NanochipComplexGlass;
import static gregtech.api.casing.Casings.StellarFrameCasing;
import static gregtech.api.casing.Casings.StellarHullPlating;
import static gregtech.api.casing.Casings.StellarKeelPlating;
import static gregtech.api.casing.Casings.StellarLightPanel;
import static gregtech.api.casing.Casings.StellarVentCasing;
import static gregtech.api.casing.Casings.UniversiumHullPlating;
import static gregtech.api.casing.Casings.UniversiumLightPanel;
import static gregtech.api.casing.Casings.UniversiumVentCasing;
import static gregtech.api.casing.Casings.WhiteDwarfLightPanel;
import static gregtech.api.casing.Casings.WhiteDwarfVentCasing;
import static gregtech.api.enums.HatchElement.Energy;
import static gregtech.api.enums.HatchElement.ExoticEnergy;
import static gregtech.api.enums.HatchElement.InputBus;
import static gregtech.api.enums.HatchElement.InputHatch;
import static gregtech.api.enums.HatchElement.Maintenance;
import static gregtech.api.enums.HatchElement.OutputHatch;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_OFF_GLOW;
import static gregtech.api.enums.Textures.BlockIcons.OVERLAY_DTPF_ON;
import static gregtech.api.util.GTStructureUtility.buildHatchAdder;
import static gregtech.common.tileentities.machines.MTEHeatSensor.HeatSensorHatchElement.HeatSensor;
import static tectech.thing.metaTileEntity.multi.stellar.StellarFlight.DURATION;
import static tectech.thing.metaTileEntity.multi.stellar.StellarFlight.NOT_LANDING;
import static tectech.thing.metaTileEntity.multi.stellar.StellarReactorShapes.ANCHORS;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.jetbrains.annotations.NotNull;

import com.google.common.collect.ImmutableMap;
import com.gtnewhorizon.structurelib.alignment.IAlignmentLimits;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.ISurvivalBuildEnvironment;
import com.gtnewhorizon.structurelib.structure.StructureDefinition;
import com.gtnewhorizon.structurelib.util.Vec3Impl;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.GregTechAPI;
import gregtech.api.casing.Casings;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.Mods;
import gregtech.api.enums.SoundResource;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.ICasingTextureProvider;
import gregtech.api.interfaces.tileentity.IGregTechDeviceInformation;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.interfaces.tileentity.IHeatProducer;
import gregtech.api.logic.ProcessingLogic;
import gregtech.api.metatileentity.implementations.MTEExtendedPowerMultiBlockBase;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.modularui2.GTGuiTheme;
import gregtech.api.modularui2.GTGuiThemes;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.structure.error.StructureError;
import gregtech.api.threads.RunnableMachineUpdate;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.GTUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.OverclockCalculator;
import gregtech.api.util.ParallelHelper;
import gregtech.api.util.shutdown.ShutDownReason;
import gregtech.common.blocks.BlockCasingsStellar;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.tileentities.machines.MTEHeatSensor;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import tectech.thing.gui.MTEStellarReactorGui;

/**
 * Stellar Confinement Reactor, Tier I: a very large fusion reactor. Its four modules are built in docks. They leave
 * them while the reactor works: their blocks are removed, and {@link TileEntityStellarReactor} draws them instead.
 */
public class MTEStellarReactor extends MTEExtendedPowerMultiBlockBase<MTEStellarReactor>
    implements ISurvivalConstructable, ICasingTextureProvider, IHeatProducer {

    private static final int MAX_PARALLEL = 4096;
    private static final float SPEED = 4F;
    /** Ticks without a recipe before the modules land and the core goes cold. */
    private static final int IDLE_TICKS = 600;

    private static final String LANG_PREFIX = "tt.gui.stellar_reactor.";
    /** Longest batch, see {@link ParallelHelper}. */
    private static final double BATCH_TICKS = 128;

    private static final String PIECE_DECK = "deck";
    private static final String PIECE_DOCK = "dock";
    private static final String PIECE_MODULE = "module";
    private static final String PIECE_FLIGHT = "flight";
    /** In front of the module and flight pieces of a dock that holds an anchor. */
    private static final String ANCHOR = "anchor_";

    // Structure offsets (a, b, c) from the controller
    private static final int STAR_A = 39, STAR_B = -28, STAR_C = 39;
    /** High enough for the modules to orbit above the docks. */
    static final int STAR_ABOVE_DOCKS = 18;
    private static final int DOCK_DISTANCE = 54, DOCK_B = STAR_B + STAR_ABOVE_DOCKS;
    // The dock around the star, one per quarter turn
    private static final int[] DOCK_A = { 0, 1, 0, -1 };
    private static final int[] DOCK_C = { -1, 0, 1, 0 };
    private static final int CHUNK_CHECK_RADIUS = DOCK_DISTANCE + 18;

    private static final IStructureDefinition<MTEStellarReactor> STRUCTURE_DEFINITION = createDefinition();

    /** One bit for each dock that holds an anchor instead of a plain module. */
    private int anchors;
    private boolean flying;
    private long launchTick;
    private long landingTick = NOT_LANDING;
    private boolean animationDisabled;
    private int idleTicks;
    /** Highest startup cost paid since the core was last cold. */
    private long paidStartup;
    public static final int MAX_COOLANT_FLOW = 1000;
    /** Set by the player, and what the hatches really gave, in mB/t. */
    private int coolantValve, coolantFlow;
    /** In megakelvins. */
    private double temperature;
    /** A core that gets too hot vents, and gives no bonus for this long. */
    private static final int VENT_SECONDS = 60;
    private int ventSeconds;
    /** EU and matter lost by a hot core, in EU. A cold one gives them back. */
    private double storedEnergy;
    /** What the running craft adds to it when it ends. */
    private double pendingEnergy;
    private static final double VENT_EFFICIENCY = StellarTier.fusionEfficiency(1);
    private final List<MTEHeatSensor> heatSensors = new ArrayList<>();

    private double massFrom, massTarget;
    private long massTick;

    public MTEStellarReactor(int id, String name, String nameRegional) {
        super(id, name, nameRegional);
    }

    public MTEStellarReactor(String name) {
        super(name);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTEStellarReactor(mName);
    }

    // region structure

    private static IStructureDefinition<MTEStellarReactor> createDefinition() {
        StructureDefinition.Builder<MTEStellarReactor> builder = StructureDefinition.builder();
        builder.addShape(PIECE_DECK, StellarReactorShapes.CONTROL_DECK);
        String[][] dock = StellarReactorShapes.DOCK;
        String[][] module = StellarReactorShapes.PLAIN_MODULE;
        for (int i = 0; i < DOCK_A.length; i++) {
            builder.addShape(PIECE_DOCK + i, dock);
            builder.addShape(PIECE_MODULE + i, module);
            builder.addShape(PIECE_FLIGHT + i, StellarReactorShapes.replaceBlocks(module, '-'));
            if (i < ANCHORS.length) {
                String[][] anchor = ANCHORS[i];
                for (int turn = 0; turn < i; turn++) anchor = StellarReactorShapes.rotate(anchor);
                builder.addShape(ANCHOR + PIECE_MODULE + i, anchor);
                builder.addShape(ANCHOR + PIECE_FLIGHT + i, StellarReactorShapes.replaceBlocks(anchor, '-'));
            }
            dock = StellarReactorShapes.rotate(dock);
            module = StellarReactorShapes.rotate(module);
        }
        return builder.addElement('H', StellarHullPlating.asElement())
            .addElement('T', StellarFrameCasing.asElement())
            .addElement('K', StellarKeelPlating.asElement())
            .addElement('L', StellarLightPanel.asElement())
            .addElement('V', StellarVentCasing.asElement())
            .addElement('W', WhiteDwarfLightPanel.asElement())
            .addElement('X', WhiteDwarfVentCasing.asElement())
            .addElement('O', BlackDwarfLightPanel.asElement())
            .addElement('P', BlackDwarfVentCasing.asElement())
            .addElement('U', UniversiumHullPlating.asElement())
            .addElement('Y', UniversiumLightPanel.asElement())
            .addElement('Z', UniversiumVentCasing.asElement())
            .addElement('B', ElectromagneticallyIsolatedCasing.asElement())
            .addElement('C', CondensateGuidanceCoil.asElement())
            .addElement('S', FineStructureConstantManipulator.asElement())
            .addElement('G', NanochipComplexGlass.asElement())
            .addElement('D', lazy(() -> ofBlock(GregTechAPI.sBlockCasingsSE, 1)))
            .addElement(
                'I',
                buildHatchAdder(MTEStellarReactor.class)
                    .atLeast(InputHatch, InputBus, OutputHatch, Energy, ExoticEnergy, HeatSensor, Maintenance)
                    .casingIndex(StellarFrameCasing.getTextureId())
                    .hint(1)
                    .buildAndChain(StellarFrameCasing.asElement()))
            .addElement('-', isAir())
            .build();
    }

    @Override
    public IStructureDefinition<MTEStellarReactor> getStructureDefinition() {
        return STRUCTURE_DEFINITION;
    }

    @Override
    protected IAlignmentLimits getInitialAlignmentLimits() {
        return (d, r, f) -> d.offsetY == 0 && r.isNotRotated() && !f.isVerticallyFliped();
    }

    @Override
    public boolean isRotationChangeAllowed() {
        return !flying && super.isRotationChangeAllowed();
    }

    @Override
    public boolean isFlipChangeAllowed() {
        return !flying && super.isFlipChangeAllowed();
    }

    /** Some wrench actions do not ask whether the facing may change, so the modules go back to the old docks first. */
    @Override
    public void setExtendedFacing(ExtendedFacing newExtendedFacing) {
        if (newExtendedFacing != getExtendedFacing()) restoreModules();
        super.setExtendedFacing(newExtendedFacing);
    }

    /** Offsets that put the middle of a dock or module in its place next to the star. */
    private static int[] offsets(String piece, int dock) {
        boolean isDock = piece.equals(PIECE_DOCK);
        String[][] shape = isDock ? StellarReactorShapes.DOCK
            : piece.startsWith(ANCHOR) ? ANCHORS[dock] : StellarReactorShapes.PLAIN_MODULE;
        int depth = shape.length;
        int width = shape[0][0].length();
        int middleA = width / 2;
        int middleB = isDock ? 8 : shape[0].length / 2;
        int middleC = isDock ? 18 : depth / 2;
        // Same quarter turns as StellarReactorShapes.rotate
        for (int i = 0; i < dock; i++) {
            int previousA = middleA;
            middleA = depth - 1 - middleC;
            middleC = previousA;
            int previousDepth = depth;
            depth = width;
            width = previousDepth;
        }
        return new int[] { middleA - STAR_A - DOCK_A[dock] * DOCK_DISTANCE, middleB - DOCK_B,
            middleC - STAR_C - DOCK_C[dock] * DOCK_DISTANCE };
    }

    private boolean checkPieces(String piece, List<StructureError> errors) {
        for (int i = 0; i < DOCK_A.length; i++) {
            String name = pieceIn(piece, i, anchors);
            int[] offset = offsets(name, i);
            if (!checkPiece(name + i, offset[0], offset[1], offset[2], errors)) return false;
        }
        return true;
    }

    private static String pieceIn(String piece, int dock, int anchors) {
        return !piece.equals(PIECE_DOCK) && (anchors >> dock & 1) != 0 ? ANCHOR + piece : piece;
    }

    /** An anchor has started to replace the plain module as soon as one of its own casings is there. */
    private int findAnchors() {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        int found = 0;
        for (int i = 0; i < ANCHORS.length; i++) {
            int[] offset = offsets(ANCHOR + PIECE_MODULE, i);
            boolean[] hasAnchor = new boolean[1];
            STRUCTURE_DEFINITION.iterate(
                ANCHOR + PIECE_MODULE + i,
                base.getWorld(),
                getExtendedFacing(),
                base.getXCoord(),
                base.getYCoord(),
                base.getZCoord(),
                offset[0],
                offset[1],
                offset[2],
                (element, world, x, y, z, a, b, c) -> {
                    hasAnchor[0] = world.getBlock(x, y, z) == GregTechAPI.sBlockCasingsStellar
                        && world.getBlockMetadata(x, y, z) >= BlockCasingsStellar.FIRST_ANCHOR_META;
                    return !hasAnchor[0];
                });
            if (hasAnchor[0]) found |= 1 << i;
        }
        return found;
    }

    /** The hologram projector picks the number of anchors: one for each item after the first. */
    private int wantedAnchors(ItemStack trigger) {
        return anchors | (1 << Math.min(trigger.stackSize - 1, ANCHORS.length)) - 1;
    }

    private void buildPieces(String piece, int anchors, ItemStack trigger, boolean hintsOnly) {
        for (int i = 0; i < DOCK_A.length; i++) {
            String name = pieceIn(piece, i, anchors);
            int[] offset = offsets(name, i);
            buildPiece(name + i, trigger, hintsOnly, offset[0], offset[1], offset[2]);
        }
    }

    @Override
    public void construct(ItemStack stackSize, boolean hintsOnly) {
        buildPiece(PIECE_DECK, stackSize, hintsOnly, 13, 7, 13);
        buildPieces(PIECE_DOCK, 0, stackSize, hintsOnly);
        if (!flying) buildPieces(PIECE_MODULE, wantedAnchors(stackSize), stackSize, hintsOnly);
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        int budget = elementBudget >= 1000 ? elementBudget : Math.min(1000, elementBudget * 5);
        int built = survivalBuildPiece(PIECE_DECK, stackSize, 13, 7, 13, budget, env, false, true);
        for (int i = 0; built < 0 && i < DOCK_A.length; i++) {
            built = survivalBuildDockPiece(PIECE_DOCK, i, stackSize, budget, env);
            if (built < 0 && !flying) built = survivalBuildDockPiece(
                pieceIn(PIECE_MODULE, i, wantedAnchors(stackSize)),
                i,
                stackSize,
                budget,
                env);
        }
        return built;
    }

    private int survivalBuildDockPiece(String piece, int dock, ItemStack stackSize, int budget,
        ISurvivalBuildEnvironment env) {
        int[] offset = offsets(piece, dock);
        return survivalBuildPiece(piece + dock, stackSize, offset[0], offset[1], offset[2], budget, env, false, true);
    }

    @Override
    public void checkMachine(IGregTechTileEntity baseMetaTileEntity, ItemStack stack, List<StructureError> errors) {
        // Something was placed where a module belongs: bring the modules back rather than lose them
        if (flying && areDocksLoaded() && !checkPieces(PIECE_FLIGHT, null)) restoreModules();

        if (!flying) anchors = findAnchors();
        if (checkPiece(PIECE_DECK, 13, 7, 13, errors) && checkPieces(PIECE_DOCK, errors)
            && (flying || checkPieces(PIECE_MODULE, errors))) {
            checkHasInputHatch(errors);
            checkHasOutputHatch(errors);
            checkHasAnyEnergy(errors);
        }
        if (flying && !errors.isEmpty() && areDocksLoaded()) restoreModules();
    }

    // endregion

    // region flight

    private Vec3Impl starPosition() {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        return getExtendedFacing().getWorldOffset(new Vec3Impl(STAR_A, STAR_B, STAR_C))
            .add(base.getXCoord(), base.getYCoord(), base.getZCoord());
    }

    private boolean areDocksLoaded() {
        Vec3Impl star = starPosition();
        return getBaseMetaTileEntity().getWorld()
            .doChunksNearChunkExist(star.get0(), star.get1(), star.get2(), CHUNK_CHECK_RADIUS);
    }

    private void launchModules() {
        World world = getBaseMetaTileEntity().getWorld();
        Vec3Impl star = starPosition();
        if (!world.isAirBlock(star.get0(), star.get1(), star.get2()) || !areDocksLoaded()
            || !checkPieces(PIECE_MODULE, null)) return;

        // Fails above the height limit
        if (!world.setBlock(star.get0(), star.get1(), star.get2(), BlockStellarReactorRender.INSTANCE)) return;
        flying = true;
        launchTick = world.getTotalWorldTime();
        landingTick = NOT_LANDING;
        syncFlight();
        withoutMachineUpdates(() -> buildPieces(PIECE_FLIGHT, anchors, null, false));
        markDirty();
    }

    private void startLanding() {
        landingTick = getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime();
        syncFlight();
        markDirty();
    }

    private void syncFlight() {
        Vec3Impl star = starPosition();
        if (getBaseMetaTileEntity().getWorld()
            .getTileEntity(star.get0(), star.get1(), star.get2()) instanceof TileEntityStellarReactor tile) {
            tile.setModules(modulesByDirection());
            tile.setFlight(launchTick, landingTick);
            tile.setMass(massFrom, massTarget, massTick);
            tile.setTemperature(temperature);
        }
    }

    /**
     * Four bits for each direction from the star: +X, +Z, -X and -Z. 0 is a plain module, then the anchors in order.
     */
    private int modulesByDirection() {
        int modules = 0;
        for (int i = 0; i < ANCHORS.length; i++) {
            if ((anchors >> i & 1) == 0) continue;
            Vec3Impl side = getExtendedFacing().getWorldOffset(new Vec3Impl(DOCK_A[i], 0, DOCK_C[i]));
            int direction = side.get0() > 0 ? 0 : side.get2() > 0 ? 1 : side.get0() < 0 ? 2 : 3;
            modules |= i + 1 << 4 * direction;
        }
        return modules;
    }

    /** Puts the module blocks back in the docks and removes the star. */
    private void restoreModules() {
        if (!flying) return;
        flying = false;
        landingTick = NOT_LANDING;

        World world = getBaseMetaTileEntity().getWorld();
        Vec3Impl star = starPosition();
        // Pieces stop at the first unloaded chunk, which would lose the rest of the module
        for (int x = star.get0() - CHUNK_CHECK_RADIUS >> 4; x <= star.get0() + CHUNK_CHECK_RADIUS >> 4; x++) {
            for (int z = star.get2() - CHUNK_CHECK_RADIUS >> 4; z <= star.get2() + CHUNK_CHECK_RADIUS >> 4; z++) {
                world.getChunkFromChunkCoords(x, z);
            }
        }
        if (world.getBlock(star.get0(), star.get1(), star.get2()) == BlockStellarReactorRender.INSTANCE) {
            world.setBlockToAir(star.get0(), star.get1(), star.get2());
        }
        withoutMachineUpdates(() -> {
            clearDocks();
            buildPieces(PIECE_MODULE, anchors, null, false);
        });
        markDirty();
    }

    /** Drops whatever was placed where the modules land, instead of overwriting it. */
    private void clearDocks() {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        for (int i = 0; i < DOCK_A.length; i++) {
            String name = pieceIn(PIECE_MODULE, i, anchors);
            int[] offset = offsets(name, i);
            STRUCTURE_DEFINITION.iterate(
                name + i,
                base.getWorld(),
                getExtendedFacing(),
                base.getXCoord(),
                base.getYCoord(),
                base.getZCoord(),
                offset[0],
                offset[1],
                offset[2],
                (element, world, x, y, z, a, b, c) -> {
                    Block block = world.getBlock(x, y, z);
                    if (block != Blocks.air && !element.check(this, world, x, y, z)) world.func_147480_a(x, y, z, true);
                    return true;
                });
        }
    }

    private static void withoutMachineUpdates(Runnable action) {
        boolean wasEnabled = RunnableMachineUpdate.isEnabled();
        RunnableMachineUpdate.setEnabled(false);
        try {
            action.run();
        } finally {
            RunnableMachineUpdate.setEnabled(wasEnabled);
        }
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        super.onPostTick(baseMetaTileEntity, tick);
        if (!baseMetaTileEntity.isServerSide()) return;

        boolean working = mMaxProgresstime > 0;
        idleTicks = working ? 0 : Math.min(idleTicks + 1, IDLE_TICKS);
        if (idleTicks == IDLE_TICKS) {
            paidStartup = 0;
            storedEnergy = 0;
        }
        if (tick % 20 == 0 && mMachine) {
            updateMass(working);
            updateTemperature(working);
        }

        if (!flying) {
            if (working && !animationDisabled && mMachine && tick % 20 == 0) launchModules();
            return;
        }
        long time = baseMetaTileEntity.getWorld()
            .getTotalWorldTime();
        if (landingTick != NOT_LANDING) {
            if (time >= landingTick + DURATION) restoreModules();
        } else if ((idleTicks == IDLE_TICKS || animationDisabled) && time >= launchTick + 2 * DURATION) {
            startLanding();
        }
    }

    /** The star holds the fuel of the running recipes, so its mass follows their parallels. */
    private void updateMass(boolean working) {
        double target = paidStartup == 0 ? 0 : massTarget;
        // In steps of 5%, so that clients are only told about real changes
        // The parallels are unknown until the first recipe after a restart
        int parallels = processingLogic.getCurrentParallels();
        if (working && parallels > 0) target = Math.ceil(20D * parallels / MAX_PARALLEL) / 20;
        target = Math.min(target, StellarTier.FUSION.maxMass);
        if (target == massTarget) return;
        massFrom = getStarMass();
        massTarget = target;
        massTick = getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime();
        if (flying) syncFlight();
        markDirty();
    }

    private void updateTemperature(boolean working) {
        coolantFlow = !working ? 0
            : depleteInputQuantity(Materials.SuperCoolant.getFluid(20L * coolantValve), false) / 20;
        IGregTechTileEntity base = getBaseMetaTileEntity();
        // Each place in the world has its own pattern
        long seed = new Random(base.getXCoord() * 31L * 31L + base.getYCoord() * 31L + base.getZCoord()).nextLong();
        long time = base.getWorld()
            .getTotalWorldTime();
        if (ventSeconds > 0) {
            ventSeconds--;
        } else {
            temperature = StellarTier.nextFusionTemperature(
                temperature,
                Integer.bitCount(anchors),
                getStarMass(),
                working,
                coolantFlow,
                StellarTier.drift(seed, time, 1));
            if (temperature >= getMaxTemperature()) {
                temperature = StellarTier.SUN_TEMPERATURE;
                ventSeconds = VENT_SECONDS;
                storedEnergy = 0;
            }
        }
        if (temperature < 1) temperature = 0;
        if (flying) syncFlight();
        for (MTEHeatSensor sensor : heatSensors) {
            if (sensor.isValid()) sensor.setHeatValue((float) (100 * temperature / getMaxTemperature()));
        }
    }

    public int getCoolantFlow() {
        return coolantFlow;
    }

    public int getCoolantValve() {
        return coolantValve;
    }

    public void setCoolantValve(int flow) {
        coolantValve = Math.max(0, Math.min(MAX_COOLANT_FLOW, flow));
        markDirty();
    }

    public double getStarMass() {
        long time = getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime();
        return StellarTier.FUSION.mass(massFrom, massTarget, time - massTick);
    }

    /** In megakelvins. */
    public double getStarTemperature() {
        return temperature;
    }

    public double getMaxTemperature() {
        return StellarTier.fusionMaxTemperature(Integer.bitCount(anchors));
    }

    public int getVentSeconds() {
        return ventSeconds;
    }

    public double getStoredEnergy() {
        return storedEnergy;
    }

    /** Yield of the outputs and of the EU, if the star has energy to give. */
    public double getEfficiency() {
        double efficiency = ventSeconds > 0 ? VENT_EFFICIENCY
            : StellarTier.fusionEfficiency(temperature / getMaxTemperature());
        return storedEnergy > 0 ? efficiency : Math.min(1, efficiency);
    }

    @Override
    public List<MTEHeatSensor> getHeatSensorHatches() {
        return heatSensors;
    }

    @Override
    public boolean addHeatSensorHatchToMachineList(IGregTechTileEntity tileEntity, int baseCasingIndex) {
        if (tileEntity == null || !(tileEntity.getMetaTileEntity() instanceof MTEHeatSensor sensor)) return false;
        sensor.updateTexture(baseCasingIndex);
        return heatSensors.add(sensor);
    }

    @Override
    public void clearHatches() {
        super.clearHatches();
        heatSensors.clear();
    }

    @Override
    protected @NotNull MTEMultiBlockBaseGui<?> getGui() {
        return new MTEStellarReactorGui(this);
    }

    @Override
    public GTGuiTheme getGuiTheme() {
        return GTGuiThemes.TECTECH_STANDARD;
    }

    @Override
    public String[] getInfoData() {
        List<String> info = new ArrayList<>(Arrays.asList(super.getInfoData()));
        info.add(infoLine("mass", getStarMass(), StellarTier.FUSION.maxMass));
        info.add(infoLine("temperature", Math.round(temperature), getMaxTemperature()));
        info.add(infoLine("coolant", coolantFlow));
        info.add(infoLine("efficiency", Math.round(100 * getEfficiency())));
        info.add(infoLine("energy", storedEnergy, StellarTier.ENERGY_CAPACITY));
        if (ventSeconds > 0) info.add(infoLine("vent", ventSeconds));
        return info.toArray(new String[0]);
    }

    /** Translated by the client, unlike {@link #text}. */
    private static String infoLine(String key, double... values) {
        return IGregTechDeviceInformation.encode(LANG_PREFIX + key, format(values));
    }

    public static String text(String key, double... values) {
        return StatCollector.translateToLocalFormatted(LANG_PREFIX + key, format(values));
    }

    private static Object[] format(double[] values) {
        Object[] formatted = new Object[values.length];
        for (int i = 0; i < values.length; i++) formatted[i] = formatNumber(values[i]);
        return formatted;
    }

    @Override
    public void getWailaNBTData(EntityPlayerMP player, TileEntity tile, NBTTagCompound tag, World world, int x, int y,
        int z) {
        super.getWailaNBTData(player, tile, tag, world, x, y, z);
        tag.setDouble("starTemperature", temperature);
        tag.setDouble("maxTemperature", getMaxTemperature());
        tag.setInteger("ventSeconds", ventSeconds);
    }

    @Override
    public void getExtraWailaBody(ItemStack itemStack, List<String> list, NBTTagCompound tag,
        IWailaDataAccessor accessor, IWailaConfigHandler config) {
        double temperature = tag.getDouble("starTemperature");
        int ventSeconds = tag.getInteger("ventSeconds");
        if (temperature > 0) {
            list.add(text("temperature", Math.round(temperature), tag.getDouble("maxTemperature")));
        }
        if (ventSeconds > 0) list.add(EnumChatFormatting.RED + text("vent", ventSeconds));
    }

    @Override
    public void onBlockDestroyed() {
        super.onBlockDestroyed();
        if (getBaseMetaTileEntity().isServerSide()) restoreModules();
    }

    @Override
    public void onScrewdriverRightClick(ForgeDirection side, EntityPlayer player, float x, float y, float z,
        ItemStack tool) {
        animationDisabled = !animationDisabled;
        GTUtility.sendChatTrans(player, "GT5U.machines.animations." + (animationDisabled ? "disabled" : "enabled"));
    }

    // endregion

    // region processing

    @Override
    public RecipeMap<?> getRecipeMap() {
        return RecipeMaps.fusionRecipes;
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
            protected OverclockCalculator createOverclockCalculator(@NotNull GTRecipe recipe) {
                double speed = speed(recipe);
                return super.createOverclockCalculator(recipe).setNoOverclock(true)
                    .setDurationModifier(1 / speed)
                    .setEUtDiscount(speed / efficiency(recipe));
            }

            @NotNull
            @Override
            protected ParallelHelper createParallelHelper(@NotNull GTRecipe recipe) {
                double efficiency = efficiency(recipe);
                return super.createParallelHelper(recipe).setEUtModifier(speed(recipe) / efficiency)
                    .setChanceMultiplier(efficiency);
            }

            @NotNull
            @Override
            protected CheckRecipeResult validateRecipe(@NotNull GTRecipe recipe) {
                long cost = startupCost(recipe);
                // Keep a tick of power, or the machine would shut down right after paying
                long needed = GTUtility.addSafe(cost, getMaxInputEu());
                if (cost > 0 && needed > getStoredHatchEU()) {
                    return CheckRecipeResultRegistry.insufficientStartupPower(BigInteger.valueOf(needed));
                }
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }

            @NotNull
            @Override
            protected CheckRecipeResult onRecipeStart(@NotNull GTRecipe recipe) {
                double energy = energy(recipe) * calculatedParallels * StellarTier.storedEnergy(efficiency(recipe));
                pendingEnergy = Math.max(0, energy);
                storedEnergy = Math.max(0, storedEnergy + Math.min(0, energy));
                long cost = startupCost(recipe);
                if (cost > 0) {
                    temperature = temperatureFor(recipe);
                    drainEnergyInput(cost);
                    paidStartup += cost;
                }
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }
        }.setMaxParallelSupplier(this::getTrueParallel);
    }

    private double speed(GTRecipe recipe) {
        double temperature = ventSeconds > 0 ? 0 : temperatureFor(recipe);
        return SPEED * StellarTier.fusionSpeed(temperature, recipeTemperature(recipe), Integer.bitCount(anchors));
    }

    private double efficiency(GTRecipe recipe) {
        double efficiency = ventSeconds > 0 ? VENT_EFFICIENCY
            : StellarTier.fusionEfficiency(temperatureFor(recipe) / getMaxTemperature());
        if (efficiency <= 1) return efficiency;
        // The star pays for everything above 100%, so it must be able to cover the largest batch
        double batch = !isBatchModeEnabled() ? 1
            : Math.max(1, Math.min(getMaxBatchSize(), BATCH_TICKS * speed(recipe) / recipe.mDuration));
        double craft = Math.max(1, energy(recipe) * getTrueParallel() * batch);
        return Math.min(efficiency, StellarTier.affordableEfficiency(storedEnergy / craft));
    }

    /** EU of one recipe. This is also what its outputs are worth. */
    private static double energy(GTRecipe recipe) {
        return (double) recipe.mEUt * recipe.mDuration;
    }

    private static double recipeTemperature(GTRecipe recipe) {
        return StellarTier.fusionTemperature(recipe.getMetadataOrDefault(GTRecipeConstants.FUSION_THRESHOLD, 0L));
    }

    /** Paying the startup cost heats the core to what the recipe needs. */
    private double temperatureFor(GTRecipe recipe) {
        return startupCost(recipe) > 0 ? Math.max(temperature, recipeTemperature(recipe)) : temperature;
    }

    /** Coolant is not part of any fusion recipe. */
    @Override
    protected boolean filtersFluid() {
        return false;
    }

    /** What is still to pay before this recipe can run. A hot core only pays the difference with its last payments. */
    private long startupCost(GTRecipe recipe) {
        return Math.max(0, recipe.getMetadataOrDefault(GTRecipeConstants.FUSION_THRESHOLD, 0L) - paidStartup);
    }

    private long getStoredHatchEU() {
        long stored = 0;
        for (MTEHatch hatch : getExoticAndNormalEnergyHatchList()) {
            if (hatch.isValid()) stored = GTUtility.addSafe(
                stored,
                hatch.getBaseMetaTileEntity()
                    .getStoredEU());
        }
        return stored;
    }

    @Override
    protected void setProcessingLogicPower(ProcessingLogic logic) {
        logic.setAvailableVoltage(getMaxInputEu());
        logic.setAvailableAmperage(1);
        logic.setUnlimitedTierSkips();
    }

    @Override
    protected void outputAfterRecipe() {
        super.outputAfterRecipe();
        storedEnergy = Math.min(StellarTier.ENERGY_CAPACITY, storedEnergy + pendingEnergy);
        pendingEnergy = 0;
    }

    @Override
    public void stopMachine(@NotNull ShutDownReason reason) {
        paidStartup = 0;
        pendingEnergy = 0;
        super.stopMachine(reason);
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

    // endregion

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        tag.setInteger("anchors", anchors);
        tag.setBoolean("flying", flying);
        tag.setLong("launchTick", launchTick);
        tag.setLong("landingTick", landingTick);
        tag.setBoolean("animationDisabled", animationDisabled);
        tag.setLong("paidStartup", paidStartup);
        tag.setInteger("coolantValve", coolantValve);
        tag.setDouble("temperature", temperature);
        tag.setInteger("ventSeconds", ventSeconds);
        tag.setDouble("storedEnergy", storedEnergy);
        tag.setDouble("pendingEnergy", pendingEnergy);
        tag.setDouble("massFrom", massFrom);
        tag.setDouble("massTarget", massTarget);
        tag.setLong("massTick", massTick);
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        anchors = tag.getInteger("anchors");
        flying = tag.getBoolean("flying");
        launchTick = tag.getLong("launchTick");
        landingTick = tag.hasKey("landingTick") ? tag.getLong("landingTick") : NOT_LANDING;
        animationDisabled = tag.getBoolean("animationDisabled");
        paidStartup = tag.getLong("paidStartup");
        coolantValve = tag.getInteger("coolantValve");
        temperature = tag.getDouble("temperature");
        ventSeconds = tag.getInteger("ventSeconds");
        storedEnergy = tag.getDouble("storedEnergy");
        pendingEnergy = tag.getDouble("pendingEnergy");
        massFrom = tag.getDouble("massFrom");
        massTarget = tag.getDouble("massTarget");
        massTick = tag.getLong("massTick");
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
        return SoundResource.GT_MACHINES_FUSION_LOOP;
    }

    @Override
    protected MultiblockTooltipBuilder createTooltip() {
        MultiblockTooltipBuilder tt = new MultiblockTooltipBuilder();
        tt.addMachineType(StatCollector.translateToLocal("gt.mbtt.machine_type.fusion_reactor"))
            .addMarkdown(
                new ResourceLocation(Mods.ModIDs.GREG_TECH, "stellar-reactor"),
                ImmutableMap.of(
                    "max_temperature",
                    Math.round(StellarTier.FUSION.maxTemperature),
                    "vent_efficiency",
                    Math.round(100 * VENT_EFFICIENCY),
                    "vent_seconds",
                    VENT_SECONDS))
            .addStaticParallelInfo(MAX_PARALLEL)
            .addSupportAny()
            .beginStructureBlock(145, 26, 145, false)
            .addController(StatCollector.translateToLocal("tt.tooltip.stellar_reactor.controller"));
        addCasing(tt, "3586-3663", StellarFrameCasing);
        addCasing(tt, "2722", StellarKeelPlating);
        addCasing(tt, "2127", StellarHullPlating);
        addCasing(tt, "1655", StellarLightPanel);
        addCasing(tt, "817", ElectromagneticallyIsolatedCasing);
        addCasing(tt, "369", FineStructureConstantManipulator);
        addCasing(tt, "276", CondensateGuidanceCoil);
        addCasing(tt, "126", NanochipComplexGlass);
        addCasing(tt, "80", StellarVentCasing);
        tt.addCasing("1349", new ItemStack(GregTechAPI.sBlockCasingsSE, 1, 1).getDisplayName(), false);
        String hatches = StatCollector.translateToLocal("tt.tooltip.stellar_reactor.hatches");
        tt.addInputHatch("1+", hatches, 1)
            .addOutputHatch("1+", hatches, 1)
            .addInputBus("0+", hatches, 1)
            .addEnergyHatch("1+", hatches, 1)
            .addMiscHatch("0+", StatCollector.translateToLocal("GT5U.MBTT.HeatSensorHatch"), hatches, 1)
            .addMiscHatch(
                "0-1",
                ItemList.Hatch_DroneDownLink.get(1)
                    .getDisplayName(),
                hatches,
                1)
            .toolTipFinisher();
        return tt;
    }

    private static void addCasing(MultiblockTooltipBuilder tt, String count, Casings casing) {
        tt.addCasing(count, casing.getLocalizedName(), false);
    }
}
