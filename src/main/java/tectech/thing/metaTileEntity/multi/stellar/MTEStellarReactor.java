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
import static gregtech.api.casing.Casings.StrangeMatterHullPlating;
import static gregtech.api.casing.Casings.StrangeMatterLightPanel;
import static gregtech.api.casing.Casings.StrangeMatterVentCasing;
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
import static gregtech.api.util.GTUtility.validMTEList;
import static gregtech.common.misc.WirelessNetworkManager.addEUToGlobalEnergyMap;
import static gregtech.common.tileentities.machines.MTEHeatSensor.HeatSensorHatchElement.HeatSensor;
import static tectech.thing.metaTileEntity.multi.stellar.MTEStellarController.HatchElement.StellarController;
import static tectech.thing.metaTileEntity.multi.stellar.StellarFlight.DURATION;
import static tectech.thing.metaTileEntity.multi.stellar.StellarFlight.NOT_LANDING;
import static tectech.thing.metaTileEntity.multi.stellar.StellarReactorShapes.ANCHORS;
import static tectech.thing.metaTileEntity.multi.stellar.StellarShapes.DOCK_A;
import static tectech.thing.metaTileEntity.multi.stellar.StellarShapes.DOCK_C;
import static tectech.thing.metaTileEntity.multi.stellar.StellarShapes.DOCK_DISTANCE;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import com.google.common.collect.ImmutableMap;
import com.google.common.io.ByteArrayDataInput;
import com.gtnewhorizon.structurelib.StructureLibAPI;
import com.gtnewhorizon.structurelib.alignment.IAlignmentLimits;
import com.gtnewhorizon.structurelib.alignment.constructable.ISurvivalConstructable;
import com.gtnewhorizon.structurelib.alignment.enumerable.ExtendedFacing;
import com.gtnewhorizon.structurelib.structure.IStructureDefinition;
import com.gtnewhorizon.structurelib.structure.IStructureElement;
import com.gtnewhorizon.structurelib.structure.IStructureWalker;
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
import gregtech.api.metatileentity.implementations.MTEHatchInput;
import gregtech.api.modularui2.GTGuiTheme;
import gregtech.api.modularui2.GTGuiThemes;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.recipe.check.CheckRecipeResult;
import gregtech.api.recipe.check.CheckRecipeResultRegistry;
import gregtech.api.recipe.check.SimpleCheckRecipeResult;
import gregtech.api.structure.error.StructureError;
import gregtech.api.threads.RunnableMachineUpdate;
import gregtech.api.util.GTRecipe;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.GTUtility;
import gregtech.api.util.MultiblockTooltipBuilder;
import gregtech.api.util.OverclockCalculator;
import gregtech.api.util.ParallelHelper;
import gregtech.api.util.shutdown.ShutDownReason;
import gregtech.api.util.shutdown.ShutDownReasonRegistry;
import gregtech.api.util.shutdown.SimpleShutDownReason;
import gregtech.common.blocks.BlockCasingsStellar;
import gregtech.common.gui.modularui.multiblock.base.MTEMultiBlockBaseGui;
import gregtech.common.render.IMTERenderer;
import gregtech.common.tileentities.machines.MTEHatchInputME;
import gregtech.common.tileentities.machines.MTEHeatSensor;
import io.netty.buffer.ByteBuf;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import tectech.thing.CustomItemList;
import tectech.thing.gui.MTEStellarReactorGui;
import tectech.thing.metaTileEntity.multi.stellar.StellarReadout.Aim;
import tectech.thing.metaTileEntity.multi.stellar.StellarReadout.Bay;

/**
 * Stellar Confinement Reactor: a very large fusion reactor, whose core the player can turn into a {@link DwarfStar}.
 * Its four modules are built in docks. They leave them while the reactor works: their blocks are removed, and
 * {@link TileEntityStellarReactor} draws them instead.
 */
public class MTEStellarReactor extends MTEExtendedPowerMultiBlockBase<MTEStellarReactor>
    implements ISurvivalConstructable, ICasingTextureProvider, IHeatProducer, IMTERenderer {

    private static final int MAX_PARALLEL = 4096;
    private static final float SPEED = 4F;
    /** Without a recipe, before the core counts as cold. */
    private static final int IDLE_TICKS = 600;
    /** Before the modules land. Much later, because take-off and landing move thousands of blocks. */
    private static final int LANDING_TICKS = 6_000;
    /** After a structure that broke in flight. */
    private static final int RELAUNCH_TICKS = 1_200;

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
    static final int STAR_A = 39, STAR_B = -44, STAR_C = 39;
    private static final int DECK_A = 13, DECK_B = 7, DECK_C = 13;
    /** High enough for the tilted orbits of the modules to clear the docks. */
    static final int STAR_ABOVE_DOCKS = 34;
    /** The controller of a craft module, on the bow of each dock: from the star, and below the controller. */
    static final int METALWORKS_DISTANCE = 28, METALWORKS_B = 1, METALWORKS_HINT = 8;
    private static final int CHUNK_CHECK_RADIUS = DOCK_DISTANCE + 18;

    private static final IStructureDefinition<MTEStellarReactor> STRUCTURE_DEFINITION = createDefinition();

    /** The first anchors, whose cores feed the star. The others are not used by it. */
    private static final int STAR_ANCHORS = 0b111;
    private static final int STRANGE_DOCK = 3;
    /** One bit for each dock that holds an anchor instead of a plain module. */
    private int anchors;
    private boolean flying;
    private long launchTick;
    private long landingTick = NOT_LANDING;
    private boolean animationDisabled;
    private long nextLaunch;
    private int idleTicks;
    /** Startup EU of the running recipe, 0 without one. */
    private long recipeStartup;
    /** How much of the maximum parallels the last recipe uses, up to 1. A batch does not count as more parallels. */
    private double fusionUse;
    /** Highest startup cost paid since the core was last cold. */
    private long paidStartup;
    /** The most coolant a fusion core takes, and what the hatches really gave, in mB/t. */
    private static final int MAX_COOLANT_FLOW = 250;
    private double coolantFlow;
    /** In megakelvins. */
    private double temperature;
    /** From the maximum temperature to the collapse, unless the core gets back under the overheating limit. */
    private static final int COLLAPSE_SECONDS = 60;
    static final ShutDownReason COLLAPSED = SimpleShutDownReason.ofCritical("stellar_collapse");
    private static final CheckRecipeResult NO_STAR_POWER = SimpleCheckRecipeResult.ofFailure("no_star_power");
    private static final CheckRecipeResult OVERHEATING = SimpleCheckRecipeResult.ofFailure("star_overheating");
    private static final CheckRecipeResult CONDENSING = SimpleCheckRecipeResult.ofFailure("star_condensing");
    private static final CheckRecipeResult NO_FUSION = SimpleCheckRecipeResult.ofFailure("star_no_fusion");
    private static final CheckRecipeResult UNSTABLE = SimpleCheckRecipeResult.ofFailure("star_unstable");
    /** From the maximum temperature until the core is safe again. No recipe starts, and only coolant helps. */
    private boolean overheating;
    /** The loss of a star turned the machine off, and the next star turns it on again. */
    private boolean resumeWithStar;
    private int overheatSeconds;
    /** EU and matter lost by a hot core, in EU. A cold one gives them back. */
    private double storedEnergy;
    /** What the running craft adds to it when it ends. */
    private double pendingEnergy;
    /** Ticks of craft since the last update of a lit star. */
    private int craftingTicks;
    private final List<MTEHeatSensor> heatSensors = new ArrayList<>();
    private final List<MTEStellarController> controllers = new ArrayList<>();
    // One place for each fluid, so that each one can have its own automation
    private final List<MTEHatchInput> coolantHatches = new ArrayList<>(), dtrHatches = new ArrayList<>();
    /** In the order of the anchors. */
    private final List<List<MTEHatchInput>> coreHatches = List
        .of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

    private final DwarfStar star = new DwarfStar();
    /** The player wants Horizon Matter instead of EU and crafts. */
    private boolean condensing;
    /** In mB, less than what one mB of Strange Matter makes. */
    private double horizonRemainder;
    /** What reached the output hatches in the last second, in mB. */
    private int horizonMade;
    /** What went to the wireless network in the last second, in EU/t. */
    private long exported;
    /** What a Tier I core gives since it was last sent, in EU. */
    private long fusionExport;
    private static final int HORIZON_PER_STRANGE = 10;
    /** Those that work with this reactor, looked for once per second. */
    private final List<MTEStellarMetalworks> metalworks = new ArrayList<>();
    /**
     * The craft whose ideal mix is shown: 0 for the one that runs, or 1 more than its
     * {@link MTEStellarMetalworks.Process}.
     */
    private int chosenCraft;

    /** The control room, from the controller: the hologram floats above the heads, halfway to the front wall. */
    private static final int HOLOGRAM_B = -3, HOLOGRAM_C = -3;
    private static final int ROOM_RENDER_DISTANCE = 64;
    /** The middle of the panel of the first dock: from the star, and below the middle of the dock. */
    private static final int CONSOLE_A = 9, CONSOLE_B = 8, CONSOLE_C = -27;
    /** Of each constant of the hologram, oldest first. Only on the client, so that it costs no packet. */
    private float[][] history;
    /** Five minutes in all. */
    private static final int SAMPLES = 60, TICKS_PER_SAMPLE = 100;
    /** Last sent by the server. Empty while the structure is not formed. */
    private byte[] hologramData = StellarReadout.NOTHING;
    /** On the client. */
    private StellarReadout.Hologram hologram;

    private static final int RECHECK_TICKS = 100;
    /** Blocks of the docks do not tell the controller when they change, they are too far from it. */
    private static final int COMPLETE_CHECK_TICKS = 200, INCOMPLETE_CHECK_TICKS = 40;
    /** A lit star waits, with its crafts, while its docks are not loaded: their hatches cannot feed it. */
    private boolean paused;
    /** World time of the last save, until the first tick after it. */
    private long savedTime;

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
            // Its console takes the core of its own module
            builder.addShape(PIECE_DOCK + i, StellarShapes.replace(dock, '1', "wbus".charAt(i)));
            builder.addShape(PIECE_MODULE + i, module);
            builder.addShape(PIECE_FLIGHT + i, StellarShapes.replaceBlocks(module, '_'));
            if (i < ANCHORS.length) {
                String[][] anchor = ANCHORS[i];
                for (int turn = 0; turn < i; turn++) anchor = StellarShapes.rotate(anchor);
                builder.addShape(ANCHOR + PIECE_MODULE + i, anchor);
                builder.addShape(ANCHOR + PIECE_FLIGHT + i, StellarShapes.replaceBlocks(anchor, '='));
            }
            dock = StellarShapes.rotate(dock);
            module = StellarShapes.rotate(module);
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
            .addElement('Q', StrangeMatterHullPlating.asElement())
            .addElement('M', StrangeMatterLightPanel.asElement())
            .addElement('N', StrangeMatterVentCasing.asElement())
            .addElement('B', ElectromagneticallyIsolatedCasing.asElement())
            .addElement('C', CondensateGuidanceCoil.asElement())
            .addElement('S', FineStructureConstantManipulator.asElement())
            .addElement('G', NanochipComplexGlass.asElement())
            .addElement('D', lazy(() -> ofBlock(GregTechAPI.sBlockCasingsSE, 1)))
            .addElement(
                'I',
                buildHatchAdder(MTEStellarReactor.class)
                    .atLeast(
                        InputHatch,
                        InputBus,
                        OutputHatch,
                        Energy,
                        ExoticEnergy,
                        HeatSensor,
                        StellarController,
                        Maintenance)
                    .casingIndex(StellarFrameCasing.getTextureId())
                    .hint(1)
                    .buildAndChain(StellarFrameCasing.asElement()))
            .addElement('c', fluidHatch(Bay.COOLANT, StellarVentCasing, 2))
            .addElement('d', fluidHatch(Bay.DTR, StellarVentCasing, 3))
            .addElement('w', fluidHatch(Bay.WHITE, WhiteDwarfVentCasing, 4))
            .addElement('b', fluidHatch(Bay.BLACK, BlackDwarfVentCasing, 5))
            .addElement('u', fluidHatch(Bay.UNIVERSIUM, UniversiumVentCasing, 6))
            .addElement('s', fluidHatch(Bay.STRANGE, StrangeMatterVentCasing, 7))
            .addElement('-', isAir())
            .addElement(
                '_',
                lazy(() -> ofBlock(BlockStellarReactorRender.INSTANCE, BlockStellarReactorRender.PLAIN_MODULE_META)))
            .addElement(
                '=',
                lazy(() -> ofBlock(BlockStellarReactorRender.INSTANCE, BlockStellarReactorRender.ANCHOR_META)))
            .build();
    }

    /** A casing or an input hatch for one fluid only, which takes the look of what it feeds. */
    private static IStructureElement<MTEStellarReactor> fluidHatch(Bay bay, Casings look, int hint) {
        return buildHatchAdder(MTEStellarReactor.class).hatchClass(MTEHatchInput.class)
            .adder((reactor, tileEntity, texture) -> {
                if (tileEntity == null || !(tileEntity.getMetaTileEntity() instanceof MTEHatchInput hatch))
                    return false;
                // An ME hatch offers the stock of the whole network, which the star would take
                if (bay.isCore() && hatch instanceof MTEHatchInputME) return false;
                hatch.updateTexture(texture);
                hatch.updateCraftingIcon(reactor.getMachineCraftingIcon());
                return reactor.bayHatches(bay)
                    .add(hatch);
            })
            .casingIndex(look.getTextureId())
            .hint(hint)
            .buildAndChain(StellarFrameCasing.asElement());
    }

    private List<MTEHatchInput> bayHatches(Bay bay) {
        return switch (bay) {
            case COOLANT -> coolantHatches;
            case DTR -> dtrHatches;
            default -> coreHatches.get(bay.core());
        };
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

    private static int[] offsets(String piece, int dock) {
        if (piece.equals(PIECE_DOCK)) return StellarShapes.dockOffsets(dock);
        return StellarShapes
            .moduleOffsets(piece.startsWith(ANCHOR) ? ANCHORS[dock] : StellarReactorShapes.PLAIN_MODULE, dock);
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

    private void iteratePiece(String piece, int dock, IStructureWalker<MTEStellarReactor> walker) {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        int[] offset = offsets(piece, dock);
        STRUCTURE_DEFINITION.iterate(
            piece + dock,
            base.getWorld(),
            getExtendedFacing(),
            base.getXCoord(),
            base.getYCoord(),
            base.getZCoord(),
            offset[0],
            offset[1],
            offset[2],
            walker);
    }

    /** An anchor has started to replace the plain module as soon as one of its own casings is there. */
    private int findAnchors() {
        int found = 0;
        for (int i = 0; i < ANCHORS.length; i++) {
            boolean[] hasAnchor = new boolean[1];
            iteratePiece(ANCHOR + PIECE_MODULE, i, (element, world, x, y, z, a, b, c) -> {
                Block block = world.getBlock(x, y, z);
                int meta = world.getBlockMetadata(x, y, z);
                hasAnchor[0] = block == GregTechAPI.sBlockCasingsStellar
                    && meta >= BlockCasingsStellar.FIRST_ANCHOR_META
                    || block == BlockStellarReactorRender.INSTANCE && meta == BlockStellarReactorRender.ANCHOR_META;
                return !hasAnchor[0];
            });
            if (hasAnchor[0]) found |= 1 << i;
        }
        return found;
    }

    /** Whether the docks hold the blocks that stand for modules in flight. */
    private boolean haveModulesLeft() {
        boolean[] left = new boolean[1];
        for (int i = 0; i < DOCK_A.length && !left[0]; i++) {
            String name = pieceIn(PIECE_MODULE, i, anchors);
            iteratePiece(name, i, (element, world, x, y, z, a, b, c) -> {
                left[0] = world.getBlock(x, y, z) == BlockStellarReactorRender.INSTANCE;
                return !left[0];
            });
        }
        return left[0];
    }

    /**
     * Whatever the controller remembers after a crash. Restoring the modules of another reactor would duplicate them.
     */
    private boolean hasForgottenFlight() {
        return !flying && haveModulesLeft() && !isNearAnotherStar();
    }

    /** Close enough to share a dock with this reactor. */
    private boolean isNearAnotherStar() {
        World world = getBaseMetaTileEntity().getWorld();
        Vec3Impl star = starPosition();
        int radius = 2 * CHUNK_CHECK_RADIUS;
        for (int x = star.get0() - radius >> 4; x <= star.get0() + radius >> 4; x++) {
            for (int z = star.get2() - radius >> 4; z <= star.get2() + radius >> 4; z++) {
                // This loads the chunk, or an unloaded star would not count
                for (Object tile : world.getChunkFromChunkCoords(x, z).chunkTileEntityMap.values()) {
                    if (tile instanceof TileEntityStellarReactor other && !isOwnStar(other)) return true;
                }
            }
        }
        return false;
    }

    private boolean isOwnStar(TileEntityStellarReactor star) {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        return star.isOwnedBy(base.getXCoord(), base.getYCoord(), base.getZCoord());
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
        buildPiece(PIECE_DECK, stackSize, hintsOnly, DECK_A, DECK_B, DECK_C);
        buildPieces(PIECE_DOCK, 0, stackSize, hintsOnly);
        if (!flying) buildPieces(PIECE_MODULE, wantedAnchors(stackSize), stackSize, hintsOnly);
        if (!hintsOnly) return;
        // Where the controllers of the optional craft modules go
        IGregTechTileEntity base = getBaseMetaTileEntity();
        for (int i = 0; i < DOCK_A.length; i++) {
            Vec3Impl place = getExtendedFacing().getWorldOffset(metalworksOffset(i))
                .add(base.getXCoord(), base.getYCoord(), base.getZCoord());
            StructureLibAPI.hintParticle(
                base.getWorld(),
                place.get0(),
                place.get1(),
                place.get2(),
                StructureLibAPI.getBlockHint(),
                METALWORKS_HINT - 1);
        }
    }

    @Override
    public int survivalConstruct(ItemStack stackSize, int elementBudget, ISurvivalBuildEnvironment env) {
        if (mMachine) return -1;
        int budget = elementBudget >= 1000 ? elementBudget : Math.min(1000, elementBudget * 5);
        int built = survivalBuildPiece(PIECE_DECK, stackSize, DECK_A, DECK_B, DECK_C, budget, env, false, true);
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

    /** Unloaded docks would count as missing, and cost the star. */
    @Override
    public boolean checkStructure(boolean forceReset, IGregTechTileEntity baseMetaTileEntity) {
        if (baseMetaTileEntity.isServerSide() && !areDocksLoaded()) {
            // Before the first check after a restart, nothing runs until the docks are there
            if (mStartUpCheck >= 0) mStartUpCheck = RECHECK_TICKS;
            else mUpdate = RECHECK_TICKS;
            return mMachine;
        }
        return super.checkStructure(forceReset, baseMetaTileEntity);
    }

    @Override
    public void checkMachine(IGregTechTileEntity baseMetaTileEntity, ItemStack stack, List<StructureError> errors) {
        // The star changes without an event that would look for a recipe again
        doPeriodicChecks = true;
        // Something was placed where a module belongs: bring the modules back rather than lose them
        if (flying && areDocksLoaded() && !checkPieces(PIECE_FLIGHT, null)) restoreModules();

        if (!flying) {
            anchors = findAnchors();
            if (!mMachine && hasForgottenFlight()) {
                flying = true;
                restoreModules();
            }
        }
        if (checkPiece(PIECE_DECK, DECK_A, DECK_B, DECK_C, errors) && checkPieces(PIECE_DOCK, errors)
            && (flying || checkPieces(PIECE_MODULE, errors))) {
            checkHasInputHatch(errors);
            checkHasOutputHatch(errors);
            checkHasAnyEnergy(errors);
        }
        if (flying && !errors.isEmpty() && areDocksLoaded()) {
            restoreModules();
            nextLaunch = getWorldTime() + RELAUNCH_TICKS;
        }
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
        if (getWorldTime() < nextLaunch || !areDocksLoaded()) return;
        // Left by a crash, since the modules are here
        if (world.getBlock(star.get0(), star.get1(), star.get2()) == BlockStellarReactorRender.INSTANCE) {
            world.setBlockToAir(star.get0(), star.get1(), star.get2());
        }
        if (!world.isAirBlock(star.get0(), star.get1(), star.get2()) || !checkPieces(PIECE_MODULE, null)) return;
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
        Vec3Impl center = starPosition();
        if (getBaseMetaTileEntity().getWorld()
            .getTileEntity(center.get0(), center.get1(), center.get2()) instanceof TileEntityStellarReactor tile) {
            IGregTechTileEntity base = getBaseMetaTileEntity();
            tile.setOwner(base.getXCoord(), base.getYCoord(), base.getZCoord());
            tile.setModules(modulesByDirection());
            tile.setFeeds(feedsByDirection());
            tile.setFlight(launchTick, landingTick);
            tile.setMass(massFrom, massTarget, massTick, getTier());
            tile.setTemperature(temperature);
            Aim fusion = fusionAim(), craft = craftAim();
            tile.setMixErrors(mixError(fusion), mixError(craft));
            tile.setState(packedMix(), getStress(), getBaseMetaTileEntity().isMuffled());
        }
    }

    /** In points, up to where the bonus is gone. */
    private int mixError(Aim aim) {
        if (aim == null) return 0;
        int error = (int) Math.round(100 * star.mix[aim.core()]) - aim.ideal();
        return Math.max(-StellarFlight.WORST_ERROR, Math.min(StellarFlight.WORST_ERROR, error));
    }

    private Aim fusionAim() {
        double ideal = star.isLit() ? getIdealWhiteShare() : 0;
        return ideal == 0 ? null : aim(DwarfStar.WHITE, "tt.stellar_display.fusion", ideal);
    }

    /** Of the chosen craft, even before it starts. */
    private Aim craftAim() {
        if (!star.isLit() || star.tier() != StellarTier.STAR) return null;
        MTEStellarMetalworks.Process process = getCraft();
        return process == null ? null : aim(DwarfStar.BLACK, process.key(), process.idealBlackShare);
    }

    /** The chosen craft, or the one that works. */
    private MTEStellarMetalworks.Process getCraft() {
        MTEStellarMetalworks.Process process = chosenCraft > 0 ? MTEStellarMetalworks.Process.VALUES[chosenCraft - 1]
            : null;
        for (MTEStellarMetalworks module : metalworks) {
            if (process == null && module.isCrafting()) process = module.getProcess();
        }
        return process;
    }

    /** The mix that suits what the star does, and its output when it does nothing else. */
    private double[] wantedMix() {
        // Horizon Matter needs half of Universium, and the output half of Black Dwarf
        if (condensing && canCondense()) return DwarfStar.mixFor(DwarfStar.BLACK, 0.3);
        MTEStellarMetalworks.Process craft = nextTier() == StellarTier.STAR ? getCraft() : null;
        if (craft != null) return DwarfStar.mixFor(DwarfStar.BLACK, craft.idealBlackShare);
        double white = star.isLit() ? getIdealWhiteShare() : 0;
        return white > 0 ? DwarfStar.mixFor(DwarfStar.WHITE, white) : DwarfStar.mixFor(DwarfStar.BLACK, 0.5);
    }

    /** In L/s, for the wanted mix and the load. */
    public double getWantedFlow(int core) {
        return star.wantedFlow(wantedMix()[core]);
    }

    /** Coolant and DTR in L/s, for the load. */
    public double[] getSettledFlows() {
        double[] flows = star.settledFlows(nextTier(), wantedMix());
        return new double[] { 20 * flows[0], 20 * flows[1] };
    }

    private double arrivalRatio(int core) {
        return star.isLit() ? 100 * star.arrival(core) / getWantedFlow(core) : MTEStellarSensor.NONE;
    }

    private Aim aim(int core, String job, double ideal) {
        double mass = getStarMass();
        return new Aim(
            core,
            job,
            (int) Math.round(100 * ideal),
            Math.round(10 * star.bonus(star.mix[core], ideal, mass)) / 10F,
            Math.round(10 * star.bonus(ideal, ideal, mass)) / 10F);
    }

    public int getChosenCraft() {
        return chosenCraft;
    }

    public void setChosenCraft(int craft) {
        chosenCraft = Math.floorMod(craft, MTEStellarMetalworks.Process.VALUES.length + 1);
        markDirty();
    }

    private int packedMix() {
        if (!star.isLit()) return 0;
        byte[] percents = star.mixPercents();
        return percents[DwarfStar.WHITE] << 16 | percents[DwarfStar.BLACK] << 8 | percents[DwarfStar.UNIVERSIUM];
    }

    /**
     * What the star shows of its trouble, from 0 to 1: the instability of a dwarf star. A Tier I core rises to 0.7
     * between the overheating temperature and the maximum, then to 1 during the countdown to its collapse.
     */
    private double getStress() {
        if (star.isLit()) return star.instability;
        if (overheating) return 0.7 + 0.3 * overheatSeconds / COLLAPSE_SECONDS;
        double heat = temperature / getMaxTemperature();
        return 0.7 * Math.max(0, (heat - StellarTier.OVERHEATING) / (1 - StellarTier.OVERHEATING));
    }

    /**
     * Four bits for each direction from the star: +X, +Z, -X and -Z. 0 is a plain module, then the anchors in order.
     */
    private int modulesByDirection() {
        int modules = 0;
        for (int i = 0; i < ANCHORS.length; i++) {
            if ((anchors >> i & 1) == 0) continue;
            modules |= i + 1 << 4 * direction(i);
        }
        return modules;
    }

    private int direction(int dock) {
        Vec3Impl side = getExtendedFacing().getWorldOffset(new Vec3Impl(DOCK_A[dock], 0, DOCK_C[dock]));
        return side.get0() > 0 ? 0 : side.get2() > 0 ? 1 : side.get0() < 0 ? 2 : 3;
    }

    /** The craft modules that the star feeds now, one byte for each direction. */
    private int feedsByDirection() {
        int feeds = 0;
        for (MTEStellarMetalworks module : metalworks) {
            if (!module.isCrafting()) continue;
            feeds |= TileEntityStellarReactor.feed(module.getProcess(), module.getSpeed())
                << 8 * direction(module.getDock());
        }
        return feeds;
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
            // A controller that was moved by something else left its modules behind
            if (!haveModulesLeft()) return;
            clearDocks();
            buildPieces(PIECE_MODULE, anchors, null, false);
        });
        markDirty();
    }

    /** Drops whatever was placed where the modules land, instead of overwriting it. */
    private void clearDocks() {
        for (int i = 0; i < DOCK_A.length; i++) {
            String name = pieceIn(PIECE_MODULE, i, anchors);
            iteratePiece(name, i, (element, world, x, y, z, a, b, c) -> {
                Block block = world.getBlock(x, y, z);
                if (block != Blocks.air && block != BlockStellarReactorRender.INSTANCE
                    && !element.check(this, world, x, y, z)) world.func_147480_a(x, y, z, true);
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

    /** For the alarm and the curves of the control room. */
    @Override
    public boolean needsClientTick() {
        return true;
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        if (baseMetaTileEntity.isServerSide() && mStartUpCheck < 0
            && -mUpdate >= (mMachine ? COMPLETE_CHECK_TICKS : INCOMPLETE_CHECK_TICKS)) mUpdate = 1;
        super.onPostTick(baseMetaTileEntity, tick);
        if (!baseMetaTileEntity.isServerSide()) {
            recordHistory(tick);
            // The alarm of the control room, as long as its hologram shows one
            if (hologram != null && hologram.secondsLeft() > 0 && !baseMetaTileEntity.isMuffled()) {
                StellarSounds.alarm(
                    baseMetaTileEntity.getXCoord(),
                    baseMetaTileEntity.getYCoord(),
                    baseMetaTileEntity.getZCoord(),
                    tick);
            }
            return;
        }

        // The star does not grow while nothing feeds it
        if (savedTime > 0) massTick += Math.max(0, getWorldTime() - savedTime);
        savedTime = 0;
        if (tick % 20 == 0) {
            if (paused) massTick += 20;
            paused = (star.isLit() || mMaxProgresstime > 0 || overheating) && !areDocksLoaded();
        }
        if (paused) {
            if (tick % 20 == 0) {
                updateSensors();
                updateDisplays();
            }
            return;
        }

        boolean working = mMaxProgresstime > 0 || star.isLit() || overheating;
        idleTicks = working ? 0 : Math.min(idleTicks + 1, LANDING_TICKS);
        if (idleTicks >= IDLE_TICKS) {
            paidStartup = 0;
            storedEnergy = 0;
        }
        if (mMaxProgresstime > 0 || isAnyMetalworksCrafting()) craftingTicks++;
        // The hatches are unknown until the first structure check after a restart
        if (tick % 20 == 0 && mStartUpCheck < 0) {
            findMetalworks();
            if (mMachine) followControllers();
            if (star.isLit()) updateStar();
            else if (mMachine) {
                if (star.cooldown > 0) star.cooldown--;
                updateMass(working);
                updateTemperature(working);
                exportFusion();
            }
            updateSensors();
            updateDisplays();
        }

        if (!flying) {
            if (working && !animationDisabled && mMachine && tick % 20 == 0) launchModules();
            return;
        }
        long time = baseMetaTileEntity.getWorld()
            .getTotalWorldTime();
        if (landingTick != NOT_LANDING) {
            if (time >= landingTick + DURATION) restoreModules();
        } else if ((idleTicks == LANDING_TICKS || animationDisabled) && time >= launchTick + 2 * DURATION) {
            startLanding();
        }
    }

    public boolean isPaused() {
        return paused;
    }

    @Override
    protected void runMachine(IGregTechTileEntity baseMetaTileEntity, long tick) {
        if (!paused) super.runMachine(baseMetaTileEntity, tick);
    }

    /** Once per second, what the control hatches ask for. They win over the GUI. */
    private void followControllers() {
        for (MTEStellarController controller : controllers) {
            if (!controller.isValid() || !controller.isSettled()) continue;
            boolean on = controller.getSignal() > 0;
            // Without a signal the player keeps control, and several hatches never fight
            // Only the moment when its signal stops counts as an order to stop
            boolean stopped = controller.updatePowered(on);
            switch (controller.getControl()) {
                case LOAD -> {
                    if (on) star.setLoad(controller.getLoad());
                }
                case STAR -> {
                    if (on ? !star.isKeptOn() : stopped && star.isKeptOn()) setStarOn(on);
                }
                case CONDENSE -> {
                    if (on ? !condensing : stopped) setCondensing(on);
                }
            }
        }
    }

    /** Lights a dwarf star or a full one, or makes it go out safely. */
    public void setStarOn(boolean on) {
        if (star.isLit()) {
            star.setStopping(!on);
        } else if (on && canIgnite() && takeCores(nextTier())) {
            star.ignite(nextTier());
            // The panel would still tell why the last star was lost
            getBaseMetaTileEntity().setShutDownReason(ShutDownReasonRegistry.NONE);
            getBaseMetaTileEntity().setShutdownStatus(false);
            if (resumeWithStar) getBaseMetaTileEntity().enableWorking();
            resumeWithStar = false;
            overheating = false;
            overheatSeconds = 0;
            setMass(1);
        }
        markDirty();
    }

    /** A star cannot be lit during a recipe of the Tier I core. */
    public boolean isFusing() {
        return mMaxProgresstime > 0;
    }

    public boolean canIgnite() {
        return mMachine && hasAllAnchors()
            && star.cooldown == 0
            && !isFusing()
            && hasStrangeMatter(nextTier())
            && holdsCores();
    }

    /**
     * The star takes everything that arrives, so the player sets the flow outside of the reactor.
     *
     * @param limit in mB/t, so that a full hatch does not empty at once
     * @return the flow of the last second, in mB/t
     */
    private static double takeFlow(List<MTEHatchInput> hatches, FluidStack fluid, double limit) {
        fluid.amount = (int) (20 * limit);
        return drain(hatches, fluid, false) / 20D;
    }

    /** Several hatches can share the work, unlike with {@link #depleteInput}. */
    private static int drain(List<MTEHatchInput> hatches, FluidStack fluid, boolean simulate) {
        int missing = fluid.amount;
        for (MTEHatchInput hatch : validMTEList(hatches)) {
            FluidStack drained = hatch.drain(ForgeDirection.UNKNOWN, GTUtility.copyAmount(missing, fluid), !simulate);
            if (drained != null && drained.isFluidEqual(fluid)) missing -= drained.amount;
            if (missing <= 0) break;
        }
        return fluid.amount - missing;
    }

    private static FluidStack starCoolant() {
        return Materials.Eternity.getMolten(1);
    }

    private static FluidStack[] cores() {
        return new FluidStack[] { Materials.WhiteDwarfMatter.getMolten(DwarfStar.CYCLE_MB),
            Materials.BlackDwarfMatter.getMolten(DwarfStar.CYCLE_MB),
            Materials.Universium.getMolten(DwarfStar.CYCLE_MB) };
    }

    /** The full star when the fourth anchor is there. */
    public StellarTier nextTier() {
        return hasStrangeAnchor() ? StellarTier.STAR : StellarTier.DWARF;
    }

    private boolean hasStrangeAnchor() {
        return (anchors >> STRANGE_DOCK & 1) != 0;
    }

    private static FluidStack strangeMatter() {
        return Materials.StrangeMatter.getFluid(DwarfStar.STRANGE_MB);
    }

    /** The full star cannot take the other cores without it. */
    private boolean hasStrangeMatter(StellarTier tier) {
        return tier != StellarTier.STAR
            || drain(coreHatches.get(STRANGE_DOCK), strangeMatter(), true) == DwarfStar.STRANGE_MB;
    }

    /** What the core hatches hold. */
    private int[] heldCores() {
        FluidStack[] cores = cores();
        int[] held = new int[cores.length];
        for (int i = 0; i < cores.length; i++) {
            cores[i].amount = Integer.MAX_VALUE;
            held[i] = drain(coreHatches.get(i), cores[i], true);
        }
        return held;
    }

    /** A lit star takes the cores that arrive, like the other fluids, so that only the flows count. */
    private void supplyCores(boolean complete) {
        FluidStack[] cores = cores();
        double[] arrived = new double[cores.length];
        for (int i = 0; i < cores.length && complete; i++) {
            cores[i].amount = star.maxIntake();
            arrived[i] = drain(coreHatches.get(i), cores[i], false);
        }
        star.supply(arrived);
    }

    private boolean holdsCores() {
        int[] held = heldCores(), parts = star.cycleParts();
        for (int i = 0; i < parts.length; i++) if (held[i] < parts[i]) return false;
        return true;
    }

    /** To light a star. */
    private boolean takeCores(StellarTier tier) {
        if (!hasStrangeMatter(tier) || !holdsCores()) return false;
        int[] parts = star.cycleParts();
        FluidStack[] cores = cores();
        for (int i = 0; i < cores.length; i++) {
            cores[i].amount = parts[i];
            drain(coreHatches.get(i), cores[i], false);
        }
        takeStrangeMatter(tier);
        return true;
    }

    /** What a full star burns in one cycle. */
    private boolean burnStrangeMatter() {
        if (!hasStrangeMatter(star.tier())) return false;
        takeStrangeMatter(star.tier());
        return true;
    }

    private void takeStrangeMatter(StellarTier tier) {
        if (tier == StellarTier.STAR) drain(coreHatches.get(STRANGE_DOCK), strangeMatter(), false);
    }

    /** One second of a lit star. A broken structure gives it nothing, so it gets unstable. */
    private void updateStar() {
        double mass = getStarMass();
        boolean complete = mMachine && hasAllAnchors() && (star.tier() != StellarTier.STAR || hasStrangeAnchor());
        coolantFlow = complete ? takeFlow(coolantHatches, starCoolant(), DwarfStar.MAX_INTAKE * star.coolantTarget) : 0;
        double dtrFlow = complete
            ? takeFlow(dtrHatches, Materials.DTR.getFluid(1), DwarfStar.MAX_INTAKE * star.dtrTarget)
            : 0;
        boolean crafting = mMaxProgresstime > 0;
        star.update(getSeed(), getWorldTime(), mass, getFusionUse(), getCraftUse(), coolantFlow, dtrFlow);
        if (star.isKeptOn()) supplyCores(complete);
        if (star.state != DwarfStar.State.STOPPING && star.advanceCycle(mass))
            star.feed(complete && burnStrangeMatter());

        if (star.instability >= 1) {
            star.goOut(true);
            resumeWithStar = getBaseMetaTileEntity().isAllowedToWork();
            loseCrafts();
            collapse();
            return;
        }
        if (star.state == DwarfStar.State.STOPPING && mass <= 1 && star.instability == 0 && !crafting) {
            star.goOut(false);
            storedEnergy = temperature = 0;
            paidStartup = 0;
            setMass(0);
            return;
        }
        // Whatever it does not export pays for the crafts
        storedEnergy = StellarTier.ENERGY_CAPACITY;
        temperature = star.temperature();
        int exportTicks = Math.max(0, 20 - craftingTicks);
        craftingTicks = 0;
        horizonMade = 0;
        exported = 0;
        if (complete && isCondensing()) makeHorizonMatter(exportTicks);
        else if (complete && star.produces()) {
            exported = exportTicks * getExport() / 20;
            addEUToGlobalEnergyMap(getOwner(), exportTicks * getExport());
        }
        if (star.targetMass() != massTarget) startMassChange(star.targetMass());
        if (flying) syncFlight();
        markDirty();
    }

    /** The craft modules only work for a full star, which takes their recipes with it. */
    private void loseCrafts() {
        if (star.tier() == StellarTier.STAR) metalworks.forEach(MTEStellarMetalworks::collapse);
    }

    /** The fuel of the next cycle stays in the hatches. */
    private void makeHorizonMatter(int ticks) {
        horizonRemainder += ticks * star.horizon(getStarMass());
        FluidStack strange = strangeMatter();
        strange.amount = Integer.MAX_VALUE;
        int available = drain(coreHatches.get(STRANGE_DOCK), strange, true) - DwarfStar.STRANGE_MB;
        int wanted = (int) (horizonRemainder / HORIZON_PER_STRANGE);
        horizonRemainder -= wanted * HORIZON_PER_STRANGE;
        FluidStack horizon = Materials.HorizonMatter
            .getFluid(Math.max(0, Math.min(wanted, available)) * HORIZON_PER_STRANGE);
        int offered = horizon.amount;
        if (offered == 0) return;
        // Never voids, whatever the player chose for the recipes
        addOutputPartial(horizon, getOutputHatches(new FluidStack[] { horizon }), true);
        horizonMade = offered - horizon.amount;
        strange.amount = GTUtility.ceilDiv(horizonMade, HORIZON_PER_STRANGE);
        drain(coreHatches.get(STRANGE_DOCK), strange, false);
    }

    /** The Condensation Core stays in the controller slot, and the full star is the only one strong enough. */
    public boolean canCondense() {
        return CustomItemList.CondensationCore.isStackEqual(getControllerSlot()) && nextTier() == StellarTier.STAR;
    }

    public boolean isCondensing() {
        return condensing && canCondense() && star.produces() && star.tier() == StellarTier.STAR;
    }

    /** What the player chose, even without a star. */
    public boolean wantsCondensing() {
        return condensing;
    }

    public void setCondensing(boolean condensing) {
        this.condensing = condensing;
        markDirty();
    }

    /** In mB/s. */
    public int getHorizonMade() {
        return horizonMade;
    }

    /** The star is lost with the running recipe and its energy. The machine itself is never damaged. */
    private void collapse() {
        if (flying) showCollapse((float) StellarTier.radius(getStarMass()));
        overheating = false;
        overheatSeconds = 0;
        storedEnergy = temperature = 0;
        setMass(0);
        stopMachine(COLLAPSED);
    }

    private void showCollapse(float radius) {
        Vec3Impl center = starPosition();
        if (getBaseMetaTileEntity().getWorld()
            .getTileEntity(center.get0(), center.get1(), center.get2()) instanceof TileEntityStellarReactor tile) {
            tile.collapse(radius);
        }
    }

    /** What the core gave in the last second. */
    private void exportFusion() {
        craftingTicks = 0;
        exported = fusionExport / 20;
        addEUToGlobalEnergyMap(getOwner(), fusionExport);
        fusionExport = 0;
    }

    /** EU/t that goes to the wireless network: while nothing is crafted for a lit star, and while it fuses before. */
    public long getExport() {
        if (!star.isLit()) {
            // The mass follows the recipe slowly, and in steps
            double mass = Math.min(getStarMass(), getFusionUse());
            return (long) (StellarTier.fusionOutput(mass, recipeStartup) * Math.min(1, getEfficiency()));
        }
        return star.produces() && !isCondensing() ? (long) star.export(getStarMass()) : 0;
    }

    private UUID getOwner() {
        return getBaseMetaTileEntity().getOwnerUuid();
    }

    /** Each place in the world has its own pattern. */
    private long getSeed() {
        IGregTechTileEntity base = getBaseMetaTileEntity();
        return new Random(base.getXCoord() * 31L * 31L + base.getYCoord() * 31L + base.getZCoord()).nextLong();
    }

    private long getWorldTime() {
        return getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime();
    }

    private void setMass(double mass) {
        massFrom = massTarget = mass;
        massTick = getWorldTime();
        if (flying) syncFlight();
        markDirty();
    }

    private void startMassChange(double target) {
        massFrom = getStarMass();
        massTarget = target;
        massTick = getWorldTime();
        if (flying) syncFlight();
        markDirty();
    }

    public StellarTier getTier() {
        return star.isLit() ? star.tier() : StellarTier.FUSION;
    }

    public DwarfStar getStar() {
        return star;
    }

    /** Offset of the controller of a craft module. It faces the star, on the bow of its dock. */
    private static Vec3Impl metalworksOffset(int dock) {
        return new Vec3Impl(
            STAR_A + DOCK_A[dock] * METALWORKS_DISTANCE,
            METALWORKS_B,
            STAR_C + DOCK_C[dock] * METALWORKS_DISTANCE);
    }

    private void findMetalworks() {
        metalworks.clear();
        IGregTechTileEntity base = getBaseMetaTileEntity();
        for (int i = 0; i < DOCK_A.length; i++) {
            Vec3Impl place = getExtendedFacing().getWorldOffset(metalworksOffset(i))
                .add(base.getXCoord(), base.getYCoord(), base.getZCoord());
            if (!base.getWorld()
                .blockExists(place.get0(), place.get1(), place.get2())) continue;
            if (base.getWorld()
                .getTileEntity(place.get0(), place.get1(), place.get2()) instanceof IGregTechTileEntity tile
                && tile.getMetaTileEntity() instanceof MTEStellarMetalworks module) {
                module.link(this, i);
                metalworks.add(module);
            }
        }
    }

    /**
     * What the GUI tells about a berth: 0 without a module, or {@code 2 * (process + 1)}, and 1 more while it works.
     */
    public int readBerth(int dock) {
        for (MTEStellarMetalworks module : metalworks) {
            if (module.isValid() && module.getDock() == dock) return 2 * (module.getProcess()
                .ordinal() + 1) + (module.isCrafting() ? 1 : 0);
        }
        return 0;
    }

    /** From the star. */
    public ForgeDirection getBerthSide(int dock) {
        Vec3Impl side = getExtendedFacing().getWorldOffset(new Vec3Impl(DOCK_A[dock], 0, DOCK_C[dock]));
        return ForgeDirection.getOrientation(side.get0() > 0 ? 5 : side.get0() < 0 ? 4 : side.get2() > 0 ? 3 : 2);
    }

    public void setStarLoad(int percent) {
        star.setLoad(percent);
        markDirty();
    }

    private boolean isAnyMetalworksCrafting() {
        for (MTEStellarMetalworks module : metalworks) {
            if (module.isCrafting()) return true;
        }
        return false;
    }

    /** Only the full star has enough pressure for them. */
    boolean feedsMetalworks() {
        return isValid() && mMachine && star.produces() && star.tier() == StellarTier.STAR && !isCondensing();
    }

    /** EU/t of the star, before any loss. */
    long getStarOutput() {
        return (long) star.tier()
            .output(getStarMass());
    }

    /** Ideal White Dwarf share for the running recipe, 0 without one. */
    public double getIdealWhiteShare() {
        return mMaxProgresstime > 0 && recipeStartup > 0 ? DwarfStar.idealWhiteShare(recipeStartup) : 0;
    }

    public boolean hasAllAnchors() {
        return (anchors & STAR_ANCHORS) == STAR_ANCHORS;
    }

    private int starAnchorCount() {
        return Integer.bitCount(anchors & STAR_ANCHORS);
    }

    /** The star holds the fuel of the running recipes, so its mass follows their parallels. */
    private void updateMass(boolean working) {
        double target = paidStartup == 0 ? 0 : massTarget;
        // In steps of 5%, so that clients are only told about real changes
        if (working && fusionUse > 0) target = Math.ceil(20 * fusionUse) / 20;
        target = Math.min(target, StellarTier.FUSION.maxMass);
        if (target != massTarget) startMassChange(target);
    }

    private void updateTemperature(boolean working) {
        coolantFlow = !working && !overheating ? 0
            : takeFlow(coolantHatches, Materials.SpaceTime.getMolten(1), MAX_COOLANT_FLOW);
        temperature = StellarTier.nextFusionTemperature(
            temperature,
            starAnchorCount(),
            getStarMass(),
            working || overheating,
            coolantFlow,
            StellarTier.drift(getSeed(), getWorldTime(), 1));
        double limit = getMaxTemperature();
        if (temperature >= limit) {
            temperature = limit;
            overheating = true;
        } else if (temperature < StellarTier.OVERHEATING * limit) {
            overheating = false;
            overheatSeconds = 0;
        }
        if (overheating && ++overheatSeconds >= COLLAPSE_SECONDS) {
            collapse();
            return;
        }
        if (temperature < 1) temperature = 0;
        if (flying) syncFlight();
    }

    private void updateSensors() {
        double[] values = null;
        for (MTEHeatSensor sensor : heatSensors) {
            if (!sensor.isValid()) continue;
            if (sensor instanceof MTEStellarSensor stellar) {
                if (values == null) values = Arrays.stream(MTEStellarSensor.Reading.VALUES)
                    .mapToDouble(this::read)
                    .toArray();
                stellar.update(values);
            } else sensor.setHeatValue((float) (100 * temperature / getMaxTemperature()));
        }
    }

    /** In the unit of the reading, or {@link MTEStellarSensor#NONE} for what the star does not have. */
    private double read(MTEStellarSensor.Reading reading) {
        boolean lit = star.isLit(), fusing = mMaxProgresstime > 0;
        return switch (reading) {
            case READY -> !lit && canIgnite() ? 1 : 0;
            case OVERHEATING -> !lit && temperature > StellarTier.OVERHEATING * getMaxTemperature() ? 1 : 0;
            case CONDENSING -> isCondensing() ? 1 : 0;
            case PAUSED -> paused ? 1 : 0;
            case TIME_LEFT -> lit ? star.read(reading)
                : overheatSeconds > 0 ? getCollapseSeconds() : MTEStellarSensor.NONE;
            case COOLDOWN -> star.cooldown;
            case LOAD -> star.getLoad();
            case MASS -> getStarMass();
            case MASS_TARGET -> massTarget;
            case TEMPERATURE -> temperature;
            case TEMPERATURE_RATIO -> 100 * temperature / getIdealTemperature();
            case HEAT -> 100 * temperature / getMaxTemperature();
            case COOLANT -> perSecond(getCoolantFlow());
            case COOLANT_STOCK -> held(Bay.COOLANT);
            case DTR_STOCK -> held(Bay.DTR);
            case WHITE_STOCK -> held(Bay.WHITE);
            case BLACK_STOCK -> held(Bay.BLACK);
            case UNIVERSIUM_STOCK -> held(Bay.UNIVERSIUM);
            case STRANGE_STOCK -> held(Bay.STRANGE);
            case FUSION_IDEAL -> lit ? ideal(fusionAim()) : MTEStellarSensor.NONE;
            case FUSION_ERROR -> lit ? distance(fusionAim()) : MTEStellarSensor.NONE;
            case CRAFT_IDEAL -> ideal(craftAim());
            case CRAFT_ERROR -> distance(craftAim());
            case POWER -> star.produces() ? getStarOutput() : 0;
            case EXPORT -> paused ? 0 : exported;
            case ENERGY -> storedEnergy;
            case HORIZON -> isCondensing() && !paused ? horizonMade : 0;
            case WHITE_FLOW -> star.arrival(DwarfStar.WHITE);
            case WHITE_RATIO -> arrivalRatio(DwarfStar.WHITE);
            case BLACK_FLOW -> star.arrival(DwarfStar.BLACK);
            case BLACK_RATIO -> arrivalRatio(DwarfStar.BLACK);
            case UNIVERSIUM_FLOW -> star.arrival(DwarfStar.UNIVERSIUM);
            case UNIVERSIUM_RATIO -> arrivalRatio(DwarfStar.UNIVERSIUM);
            case YIELD -> 100 * getEfficiency();
            case FUSION_USE -> 100 * getFusionUse();
            case FUSION_SPEED -> fusing ? speed(recipeStartup) : 0;
            case CRAFT_USE -> 100 * getCraftUse();
            case NORTH_SPEED -> craftSpeed(ForgeDirection.NORTH);
            case SOUTH_SPEED -> craftSpeed(ForgeDirection.SOUTH);
            case WEST_SPEED -> craftSpeed(ForgeDirection.WEST);
            case EAST_SPEED -> craftSpeed(ForgeDirection.EAST);
            default -> lit ? star.read(reading) : reading.isSwitch() ? 0 : MTEStellarSensor.NONE;
        };
    }

    private static double ideal(Aim aim) {
        return aim == null ? MTEStellarSensor.NONE : aim.ideal();
    }

    private double distance(Aim aim) {
        return aim == null ? MTEStellarSensor.NONE : 100 * star.mix[aim.core()] - aim.ideal();
    }

    /** From 0 to 1. */
    private double getFusionUse() {
        return mMaxProgresstime > 0 ? fusionUse : 0;
    }

    /** What the hatches of a bay hold for the star. */
    private double held(Bay bay) {
        double held = 0;
        for (FluidStack fluid : accepted(bay)) {
            fluid.amount = Integer.MAX_VALUE;
            held += drain(bayHatches(bay), fluid, true);
        }
        return held;
    }

    /** From 0 to 1 with four modules at their maximum. */
    private double getCraftUse() {
        double use = 0;
        for (MTEStellarMetalworks module : metalworks) use += module.getUse() / DOCK_A.length;
        return use;
    }

    private double craftSpeed(ForgeDirection side) {
        for (MTEStellarMetalworks module : metalworks) {
            if (module.isValid() && getBerthSide(module.getDock()) == side)
                return module.isCrafting() ? module.getSpeed() : 0;
        }
        return MTEStellarSensor.NONE;
    }

    // region displays

    /** The control room shows the star, and never controls it. */
    private void updateDisplays() {
        byte[] data = StellarReadout.NOTHING;
        if (mMachine) {
            boolean dwarf = star.isLit();
            StellarReadout.Gauge[] gauges = readGauges();
            data = new StellarReadout.Hologram(
                dwarf,
                // Nothing moves during a pause, so the alarm is off
                paused ? 0 : dwarf ? star.secondsLeft() : getCollapseSeconds(),
                Math.round(10 * getStarMass()) / 10F,
                Math.round(temperature),
                star.mixPercents(),
                gauges,
                readBays(),
                new byte[] { (byte) readBerth(0), (byte) readBerth(1), (byte) readBerth(2), (byte) readBerth(3) },
                Stream.of(fusionAim(), craftAim())
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList())).encode();
        }
        if (!Arrays.equals(data, hologramData)) {
            hologramData = data;
            StellarReadout.send(this, getBaseMetaTileEntity());
        }
    }

    /** In the order of {@link Bay}. */
    private byte[] readBays() {
        byte[] states = new byte[Bay.VALUES.length];
        for (Bay bay : Bay.VALUES) states[bay.ordinal()] = (byte) readBay(bay).ordinal();
        return states;
    }

    private Bay.State readBay(Bay bay) {
        boolean needed = switch (bay) {
            case COOLANT -> true;
            case DTR -> hasAllAnchors();
            default -> (anchors >> bay.core() & 1) != 0;
        };
        if (!needed) return Bay.State.UNUSED;
        List<MTEHatchInput> hatches = bayHatches(bay);
        if (hatches.isEmpty()) return Bay.State.NO_HATCH;
        // A regulated flow leaves the hatch empty between two seconds
        if (bay == Bay.COOLANT && getCoolantFlow() > 0 || bay == Bay.DTR && star.isLit() && star.dtr > 0
            || bay.isCore() && bay != Bay.STRANGE && star.isLit() && star.isFed(bay.core())) return Bay.State.FED;
        for (FluidStack fluid : accepted(bay)) if (drain(hatches, fluid, true) > 0) return Bay.State.FED;
        for (MTEHatchInput hatch : validMTEList(hatches)) {
            if (hatch.getFluidAmount() > 0) return Bay.State.WRONG_FLUID;
        }
        return Bay.State.EMPTY;
    }

    private FluidStack[] accepted(Bay bay) {
        return switch (bay) {
            // The next star needs its own coolant at once
            case COOLANT -> star.isLit() ? new FluidStack[] { starCoolant() }
                : new FluidStack[] { Materials.SpaceTime.getMolten(1), starCoolant() };
            case DTR -> new FluidStack[] { Materials.DTR.getFluid(1) };
            case STRANGE -> new FluidStack[] { strangeMatter() };
            default -> new FluidStack[] { cores()[bay.core()] };
        };
    }

    /** One for each {@link StellarReadout.Constant}, rounded so that they are only sent when they change. */
    private StellarReadout.Gauge[] readGauges() {
        boolean dwarf = star.isLit();
        float max = (float) getMaxTemperature();
        double ideal = getIdealTemperature();
        float none = Float.NaN;
        StellarReadout.Gauge[] gauges = new StellarReadout.Gauge[StellarReadout.Constant.VALUES.length];
        Arrays.fill(gauges, StellarReadout.Gauge.NONE);
        gauges[StellarReadout.Constant.TEMPERATURE.ordinal()] = new StellarReadout.Gauge(
            Math.round(temperature),
            dwarf ? Math.round(ideal) : none,
            dwarf ? Math.round(ideal / (1 + star.window())) : none,
            Math.round(dwarf ? ideal / (1 - star.window()) : StellarTier.OVERHEATING * max),
            max);
        gauges[StellarReadout.Constant.COOLANT.ordinal()] = dwarf ? flowGauge(star.coolant, star.coolantTarget)
            : new StellarReadout.Gauge(perSecond(coolantFlow), none, none, none, perSecond(MAX_COOLANT_FLOW));
        if (dwarf) {
            gauges[StellarReadout.Constant.DTR.ordinal()] = flowGauge(star.dtr, star.dtrTarget);
            gauges[StellarReadout.Constant.INSTABILITY.ordinal()] = new StellarReadout.Gauge(
                Math.round(100 * star.instability),
                0,
                0,
                Math.round(100 * StellarTier.CRITICAL_INSTABILITY),
                100);
            gauges[StellarReadout.Constant.MASS.ordinal()] = new StellarReadout.Gauge(
                Math.round(10 * getStarMass()) / 10F,
                none,
                none,
                none,
                (float) star.tier().maxMass);
        } else {
            // A dwarf star is always full
            gauges[StellarReadout.Constant.ENERGY.ordinal()] = new StellarReadout.Gauge(
                (float) (Math.round(storedEnergy / 1e9) * 1e9),
                none,
                none,
                none,
                (float) StellarTier.ENERGY_CAPACITY);
        }
        gauges[StellarReadout.Constant.YIELD.ordinal()] = new StellarReadout.Gauge(
            Math.round(100 * (dwarf ? star.yield() : getEfficiency())),
            none,
            none,
            none,
            dwarf ? 100 : 120);
        return gauges;
    }

    private StellarReadout.Gauge flowGauge(double flow, double target) {
        double window = star.window() * target;
        return new StellarReadout.Gauge(
            perSecond(flow),
            perSecond(target),
            perSecond(target - window),
            perSecond(target + window),
            perSecond(2 * target));
    }

    /** Every display shows flows in L/s. */
    public static long perSecond(double flow) {
        return Math.round(20 * flow);
    }

    @Override
    public void writeToStream(ByteBuf buffer) {
        super.writeToStream(buffer);
        StellarReadout.write(buffer, hologramData);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void readFromStream(ByteBuf buffer) {
        super.readFromStream(buffer);
        hologram = StellarReadout.Hologram.decode(StellarReadout.read(buffer));
    }

    @Override
    public void encodeRenderData(ByteBuf buffer) {
        StellarReadout.write(buffer, hologramData);
    }

    @Override
    public void decodeRenderData(ByteArrayDataInput buffer) {
        hologram = StellarReadout.Hologram.decode(StellarReadout.read(buffer));
    }

    private void recordHistory(long tick) {
        if (hologram == null) {
            history = null;
            return;
        }
        if (history != null && tick % TICKS_PER_SAMPLE != 0) return;
        if (history == null) {
            history = new float[StellarReadout.Constant.VALUES.length][SAMPLES];
            for (float[] samples : history) Arrays.fill(samples, Float.NaN);
        }
        for (int i = 0; i < history.length; i++) {
            System.arraycopy(history[i], 1, history[i], 0, SAMPLES - 1);
            history[i][SAMPLES - 1] = hologram.gauges()[i].value();
        }
    }

    /** Over the glass behind it. */
    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderTESR(double x, double y, double z, float timeSinceLastTick) {
        if (hologram == null) return;
        renderDocks(x + 0.5, y + 0.5, z + 0.5);
        if (x * x + y * y + z * z > ROOM_RENDER_DISTANCE * ROOM_RENDER_DISTANCE) return;
        Vec3Impl offset = getExtendedFacing().getWorldOffset(new Vec3Impl(0, HOLOGRAM_B, HOLOGRAM_C));
        RenderStellarDisplays
            .hologram(hologram, x + 0.5 + offset.get0(), y + 0.5 + offset.get1(), z + 0.5 + offset.get2());
        if (history == null) return;
        // The controller is at the back of the room, where the viewer stands
        RenderStellarDisplays.panes(
            hologram,
            history,
            yaw(new Vec3Impl(0, 0, 1)),
            x + 0.5 + offset.get0(),
            y + 0.5 + offset.get1(),
            z + 0.5 + offset.get2());
        renderBays(x + 0.5, y + 0.5, z + 0.5);
    }

    /** On both faces of the console of each dock. */
    @SideOnly(Side.CLIENT)
    private void renderDocks(double x, double y, double z) {
        int a = CONSOLE_A, c = CONSOLE_C, normalA = 0, normalC = 1;
        for (int i = 0; i < DOCK_A.length; i++) {
            Vec3Impl offset = getExtendedFacing()
                .getWorldOffset(new Vec3Impl(STAR_A + a, STAR_B + STAR_ABOVE_DOCKS + CONSOLE_B, STAR_C + c));
            for (int face = -1; face <= 1; face += 2) {
                if (!isReadable(
                    new Vec3Impl(face * normalA, 0, face * normalC),
                    x + offset.get0(),
                    y + offset.get1(),
                    z + offset.get2())) continue;
                RenderStellarDisplays.dock(
                    i,
                    hologram,
                    yaw(new Vec3Impl(face * normalA, 0, face * normalC)),
                    x + offset.get0(),
                    y + offset.get1(),
                    z + offset.get2());
            }
            // Same quarter turn as StellarShapes.rotate
            int previous = a;
            a = -c;
            c = previous;
            previous = normalA;
            normalA = -normalC;
            normalC = previous;
        }
    }

    /** Degrees from south to a direction of the structure. */
    private float yaw(Vec3Impl direction) {
        Vec3Impl side = getExtendedFacing().getWorldOffset(direction);
        return (float) Math.toDegrees(Math.atan2(side.get0(), side.get2()));
    }

    /** Whether a panel faces the viewer, close enough to read it. Its place is relative to the viewer. */
    private boolean isReadable(Vec3Impl normal, double x, double y, double z) {
        Vec3Impl side = getExtendedFacing().getWorldOffset(normal);
        return side.get0() * x + side.get2() * z < 1
            && x * x + y * y + z * z < ROOM_RENDER_DISTANCE * ROOM_RENDER_DISTANCE;
    }

    /** Above each group of hatches, on both faces of the wall. */
    @SideOnly(Side.CLIENT)
    private void renderBays(double x, double y, double z) {
        for (int face = -1; face <= 1; face += 2) {
            for (Bay bay : Bay.VALUES) {
                int side = Integer.signum(bay.a);
                sign(bay, new Vec3Impl(bay.a, 0, bay.c), new Vec3Impl(side * face, 0, 0), x, y, z);
            }
            sign(null, new Vec3Impl(0, 0, -Bay.WALL), new Vec3Impl(0, 0, -face), x, y, z);
        }
    }

    @SideOnly(Side.CLIENT)
    private void sign(Bay bay, Vec3Impl place, Vec3Impl normal, double x, double y, double z) {
        Vec3Impl offset = getExtendedFacing().getWorldOffset(place);
        if (!isReadable(normal, x + offset.get0(), y + offset.get1(), z + offset.get2())) return;
        RenderStellarDisplays.sign(bay, hologram, yaw(normal), x + offset.get0(), y + offset.get1(), z + offset.get2());
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox(int x, int y, int z) {
        int docks = STAR_A + METALWORKS_DISTANCE;
        return IMTERenderer.super.getRenderBoundingBox(x, y, z).expand(docks, 7, docks);
    }

    /** From behind the farthest dock. */
    @Override
    public double getMaxRenderDistanceSquared() {
        return 128 * 128;
    }

    // endregion

    public double getCoolantFlow() {
        return star.isLit() ? star.coolant : coolantFlow;
    }

    public double getStarMass() {
        return getTier().mass(massFrom, massTarget, getWorldTime() - massTick);
    }

    /** In megakelvins. */
    public double getStarTemperature() {
        return temperature;
    }

    /** Where the yield is the best for a lit star, and 100% for a Tier I core. */
    public double getIdealTemperature() {
        return star.isLit() ? temperature / star.temperatureRatio()
            : StellarTier.FUSION_IDEAL_HEAT * getMaxTemperature();
    }

    public double getMaxTemperature() {
        return star.isLit() ? star.tier().maxTemperature : StellarTier.fusionMaxTemperature(starAnchorCount());
    }

    /** Before the core collapses, 0 when it is not {@link #overheating}. */
    public int getCollapseSeconds() {
        return overheatSeconds > 0 ? COLLAPSE_SECONDS - overheatSeconds : 0;
    }

    public double getStoredEnergy() {
        return storedEnergy;
    }

    /**
     * Yield of the outputs and of the EU, if the star has energy to give. A lit star turns what is above 100% into
     * speed.
     */
    public double getEfficiency() {
        if (star.isLit()) return star.efficiency();
        double efficiency = StellarTier.fusionEfficiency(temperature / getMaxTemperature());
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

    List<MTEStellarController> getStellarControllers() {
        return controllers;
    }

    boolean addStellarControllerToMachineList(IGregTechTileEntity tileEntity, int baseCasingIndex) {
        if (tileEntity == null || !(tileEntity.getMetaTileEntity() instanceof MTEStellarController controller))
            return false;
        controller.updateTexture(baseCasingIndex);
        return controllers.add(controller);
    }

    @Override
    public void clearHatches() {
        super.clearHatches();
        heatSensors.clear();
        controllers.clear();
        coolantHatches.clear();
        dtrHatches.clear();
        coreHatches.forEach(List::clear);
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
        info.add(infoLine("mass", getStarMass(), getTier().maxMass));
        info.add(infoLine("temperature", Math.round(temperature), getMaxTemperature()));
        info.add(infoLine("coolant", perSecond(getCoolantFlow())));
        info.add(infoLine("efficiency", Math.round(100 * getEfficiency())));
        info.add(infoLine("energy", storedEnergy, StellarTier.ENERGY_CAPACITY));
        if (overheatSeconds > 0) info.add(infoLine("overheat", getCollapseSeconds()));
        if (star.isLit()) {
            info.add(infoLine("coolant_target", perSecond(star.coolant), perSecond(star.coolantTarget)));
            info.add(infoLine("dtr_target", perSecond(star.dtr), perSecond(star.dtrTarget)));
            info.add(infoLine("instability", Math.round(100 * star.instability)));
        }
        info.add(infoLine("export", getExport()));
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
        tag.setInteger("collapseSeconds", getCollapseSeconds());
        tag.setBoolean("starLit", star.isLit());
        tag.setDouble("instability", star.instability);
    }

    @Override
    public void getExtraWailaBody(ItemStack itemStack, List<String> list, NBTTagCompound tag,
        IWailaDataAccessor accessor, IWailaConfigHandler config) {
        double temperature = tag.getDouble("starTemperature");
        int collapseSeconds = tag.getInteger("collapseSeconds");
        if (temperature > 0) {
            list.add(text("temperature", Math.round(temperature), tag.getDouble("maxTemperature")));
        }
        if (collapseSeconds > 0) list.add(EnumChatFormatting.RED + text("overheat", collapseSeconds));
        if (tag.getBoolean("starLit")) list.add(text("instability", Math.round(100 * tag.getDouble("instability"))));
    }

    @Override
    public void onBlockDestroyed() {
        super.onBlockDestroyed();
        if (!getBaseMetaTileEntity().isServerSide()) return;
        if (star.isLit()) loseCrafts();
        if (!flying && !mMachine) {
            anchors = findAnchors();
            flying = hasForgottenFlight();
        }
        restoreModules();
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
                // Once a batch takes one tick, more speed becomes more parallels
                return super.createOverclockCalculator(recipe).setNoOverclock(true)
                    .setDurationUnderOneTickSupplier(() -> recipe.mDuration / speed)
                    .setEUtDiscount(powerFactor(recipe));
            }

            @NotNull
            @Override
            protected ParallelHelper createParallelHelper(@NotNull GTRecipe recipe) {
                return super.createParallelHelper(recipe).setEUtModifier(powerFactor(recipe))
                    .setChanceMultiplier(efficiency(recipe));
            }

            @NotNull
            @Override
            protected CheckRecipeResult validateRecipe(@NotNull GTRecipe recipe) {
                if (overheating) return OVERHEATING;
                if (star.isLit() && !star.produces()) return NO_STAR_POWER;
                if (isCondensing()) return CONDENSING;
                if (star.instability >= StellarTier.CRITICAL_INSTABILITY) return UNSTABLE;
                long cost = startupCost(recipe);
                // Keep a tick of power, or the machine would shut down right after paying
                long needed = GTUtility.addSafe(cost, getMaxInputEu());
                if (cost > 0 && needed > getStoredHatchEU()) {
                    return CheckRecipeResultRegistry.insufficientStartupPower(BigInteger.valueOf(needed));
                }
                return CheckRecipeResultRegistry.SUCCESSFUL;
            }

            @Override
            protected double calculateDuration(@NotNull GTRecipe recipe, @NotNull ParallelHelper helper,
                @NotNull OverclockCalculator calculator) {
                double parallels = helper.getCurrentParallel() / helper.getDurationMultiplierDouble();
                fusionUse = Math.min(1, parallels / MAX_PARALLEL);
                return super.calculateDuration(recipe, helper, calculator);
            }

            @NotNull
            @Override
            protected CheckRecipeResult onRecipeStart(@NotNull GTRecipe recipe) {
                double energy = energy(recipe) * calculatedParallels * StellarTier.keptEnergy(efficiency(recipe));
                pendingEnergy = Math.max(0, energy);
                storedEnergy = Math.max(0, storedEnergy + Math.min(0, energy));
                recipeStartup = startupThreshold(recipe);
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

    /** A star without fusion is not idle, its power goes elsewhere. */
    @NotNull
    @Override
    protected CheckRecipeResult postCheckRecipe(@NotNull CheckRecipeResult result, @NotNull ProcessingLogic logic) {
        if (!star.isLit() || result != CheckRecipeResultRegistry.NO_RECIPE) return super.postCheckRecipe(result, logic);
        return isCondensing() ? CONDENSING : NO_FUSION;
    }

    /** Of the running recipe. */
    private double speed(long startup) {
        if (star.isLit()) return SPEED * star.speedBonus(startup, getStarMass()) * star.surplus();
        return SPEED * StellarTier.fusionSpeed(temperature, StellarTier.fusionTemperature(startup), starAnchorCount());
    }

    private double speed(GTRecipe recipe) {
        if (star.isLit()) return speed(startupThreshold(recipe));
        return SPEED * StellarTier.fusionSpeed(temperatureFor(recipe), recipeTemperature(recipe), starAnchorCount());
    }

    /** Times the EU/t of the recipe. A craft lasts at least one tick, and does not cost more for that. */
    private double powerFactor(GTRecipe recipe) {
        return Math.min(speed(recipe), recipe.mDuration) / efficiency(recipe);
    }

    private double efficiency(GTRecipe recipe) {
        double efficiency = star.isLit() ? star.yield()
            : StellarTier.fusionEfficiency(temperatureFor(recipe) / getMaxTemperature());
        if (efficiency <= 1) return efficiency;
        // The star pays for everything above 100%. The parallels are not known yet, so it must cover the most
        double batch = !isBatchModeEnabled() ? 1
            : Math.max(1, Math.min(getMaxBatchSize(), BATCH_TICKS * speed(recipe) / recipe.mDuration));
        double extraParallels = Math.max(1, speed(recipe) / recipe.mDuration);
        double craft = Math.max(1, energy(recipe) * getTrueParallel() * extraParallels * batch);
        return Math.min(efficiency, StellarTier.affordableEfficiency(storedEnergy / craft));
    }

    /** EU of one recipe. This is also what its outputs are worth. */
    private static double energy(GTRecipe recipe) {
        return (double) recipe.mEUt * recipe.mDuration;
    }

    private static long startupThreshold(GTRecipe recipe) {
        return recipe.getMetadataOrDefault(GTRecipeConstants.FUSION_THRESHOLD, 0L);
    }

    private static double recipeTemperature(GTRecipe recipe) {
        return StellarTier.fusionTemperature(startupThreshold(recipe));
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
        if (star.isLit()) return 0;
        return Math.max(0, startupThreshold(recipe) - paidStartup);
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
        logic.setAvailableVoltage(star.produces() ? getStarOutput() : getMaxInputEu());
        logic.setAvailableAmperage(1);
        logic.setUnlimitedTierSkips();
    }

    /** A lit star powers its own fusion. */
    @Override
    public boolean onRunningTick(ItemStack stack) {
        if (star.isLit()) return true;
        if (!super.onRunningTick(stack)) return false;
        fusionExport += getExport();
        return true;
    }

    @Override
    protected void outputAfterRecipe() {
        super.outputAfterRecipe();
        storedEnergy = Math.min(StellarTier.ENERGY_CAPACITY, storedEnergy + pendingEnergy);
        pendingEnergy = 0;
        recipeStartup = 0;
    }

    @Override
    public void stopMachine(@NotNull ShutDownReason reason) {
        paidStartup = 0;
        pendingEnergy = 0;
        recipeStartup = 0;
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

    /** Breaking the controller counts as the loss of a lit star, and does not shorten the cooldown. */
    @Override
    public void setItemNBT(NBTTagCompound tag) {
        super.setItemNBT(tag);
        DwarfStar left = new DwarfStar();
        left.load(star.save());
        if (left.isLit()) left.goOut(true);
        if (left.cooldown == 0) return;
        tag.setTag("star", left.save());
        // A controller placed with a tag reads it from there
        tag.setBoolean("canBeMuffled", canBeMuffled());
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        tag.setInteger("anchors", anchors);
        tag.setTag("star", star.save());
        tag.setBoolean("resumeWithStar", resumeWithStar);
        tag.setBoolean("flying", flying);
        tag.setBoolean("condensing", condensing);
        tag.setInteger("chosenCraft", chosenCraft);
        tag.setLong("launchTick", launchTick);
        tag.setLong("landingTick", landingTick);
        tag.setBoolean("animationDisabled", animationDisabled);
        tag.setLong("paidStartup", paidStartup);
        tag.setLong("recipeStartup", recipeStartup);
        tag.setDouble("fusionUse", fusionUse);
        tag.setLong("fusionExport", fusionExport);
        tag.setDouble("temperature", temperature);
        tag.setInteger("overheatSeconds", overheatSeconds);
        tag.setBoolean("overheating", overheating);
        tag.setDouble("storedEnergy", storedEnergy);
        tag.setDouble("pendingEnergy", pendingEnergy);
        tag.setDouble("massFrom", massFrom);
        tag.setDouble("massTarget", massTarget);
        tag.setLong("massTick", massTick);
        if (getBaseMetaTileEntity().getWorld() != null) tag.setLong("savedTime", getWorldTime());
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        anchors = tag.getInteger("anchors");
        star.load(tag.getCompoundTag("star"));
        resumeWithStar = tag.getBoolean("resumeWithStar");
        flying = tag.getBoolean("flying");
        condensing = tag.getBoolean("condensing");
        chosenCraft = tag.getInteger("chosenCraft");
        launchTick = tag.getLong("launchTick");
        landingTick = tag.hasKey("landingTick") ? tag.getLong("landingTick") : NOT_LANDING;
        animationDisabled = tag.getBoolean("animationDisabled");
        paidStartup = tag.getLong("paidStartup");
        recipeStartup = tag.getLong("recipeStartup");
        fusionUse = tag.getDouble("fusionUse");
        fusionExport = tag.getLong("fusionExport");
        temperature = tag.getDouble("temperature");
        overheatSeconds = tag.getInteger("overheatSeconds");
        overheating = tag.getBoolean("overheating");
        storedEnergy = tag.getDouble("storedEnergy");
        pendingEnergy = tag.getDouble("pendingEnergy");
        massFrom = tag.getDouble("massFrom");
        massTarget = tag.getDouble("massTarget");
        massTick = tag.getLong("massTick");
        savedTime = tag.getLong("savedTime");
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
                    "overheating",
                    Math.round(100 * StellarTier.OVERHEATING),
                    "collapse_seconds",
                    COLLAPSE_SECONDS))
            .addStaticParallelInfo(MAX_PARALLEL)
            .addSupportAny()
            .beginStructureBlock(145, 26, 145, false)
            .addController(StatCollector.translateToLocal("tt.tooltip.stellar_reactor.controller"));
        int frames = countBlocks('T'), hatchPlaces = 0;
        for (char element : "Icdwbus1".toCharArray()) hatchPlaces += countBlocks(element);
        // Input, output and energy hatches are required
        addCasing(tt, frames + "-" + (frames + hatchPlaces - 3), StellarFrameCasing);
        addCasing(tt, "" + countBlocks('K'), StellarKeelPlating);
        addCasing(tt, "" + countBlocks('H'), StellarHullPlating);
        addCasing(tt, "" + countBlocks('L'), StellarLightPanel);
        addCasing(tt, "" + countBlocks('B'), ElectromagneticallyIsolatedCasing);
        addCasing(tt, "" + countBlocks('S'), FineStructureConstantManipulator);
        addCasing(tt, "" + countBlocks('C'), CondensateGuidanceCoil);
        addCasing(tt, "" + countBlocks('G'), NanochipComplexGlass);
        addCasing(tt, "" + countBlocks('V'), StellarVentCasing);
        tt.addCasing("" + countBlocks('D'), new ItemStack(GregTechAPI.sBlockCasingsSE, 1, 1).getDisplayName(), false);
        String hatches = StatCollector.translateToLocal("tt.tooltip.stellar_reactor.hatches");
        tt.addInputHatch("1+", hatches, 1)
            .addMiscHatch("0-6", bayName(Bay.COOLANT), bayPlace(Bay.COOLANT), 2)
            .addMiscHatch("0-6", bayName(Bay.DTR), bayPlace(Bay.DTR), 3)
            .addMiscHatch("0-4", bayName(Bay.WHITE), bayPlace(Bay.WHITE), 4)
            .addMiscHatch("0-4", bayName(Bay.BLACK), bayPlace(Bay.BLACK), 5)
            .addMiscHatch("0-4", bayName(Bay.UNIVERSIUM), bayPlace(Bay.UNIVERSIUM), 6)
            .addMiscHatch("0-4", bayName(Bay.STRANGE), bayPlace(Bay.STRANGE), 7)
            .addOutputHatch("1+", hatches, 1)
            .addInputBus("0+", hatches, 1)
            .addEnergyHatch("1+", hatches, 1)
            .addMiscHatch("0+", StatCollector.translateToLocal("GT5U.MBTT.HeatSensorHatch"), hatches, 1)
            .addMiscHatch(
                "0+",
                CustomItemList.StellarSensor.get(1)
                    .getDisplayName(),
                hatches,
                1)
            .addMiscHatch(
                "0+",
                CustomItemList.StellarController.get(1)
                    .getDisplayName(),
                hatches,
                1)
            .addMiscHatch(
                "0-1",
                ItemList.Hatch_DroneDownLink.get(1)
                    .getDisplayName(),
                hatches,
                1)
            .addMiscHatch(
                "0-4",
                StatCollector.translateToLocal("tt.tooltip.stellar_reactor.craft_module"),
                StatCollector.translateToLocal("tt.tooltip.stellar_reactor.craft_module.position"),
                METALWORKS_HINT)
            .toolTipFinisher();
        return tt;
    }

    private static String bayName(Bay bay) {
        return StatCollector
            .translateToLocalFormatted("tt.tooltip.stellar_reactor.bay", StatCollector.translateToLocal(bay.key()));
    }

    private static String bayPlace(Bay bay) {
        return StatCollector.translateToLocal("tt.tooltip.stellar_reactor.bay." + (bay.isCore() ? "core" : "left"));
    }

    /** With four plain modules. */
    private static int countBlocks(char element) {
        return StellarShapes.count(StellarReactorShapes.CONTROL_DECK, element)
            + DOCK_A.length * (StellarShapes.count(StellarReactorShapes.DOCK, element)
                + StellarShapes.count(StellarReactorShapes.PLAIN_MODULE, element));
    }

    private static void addCasing(MultiblockTooltipBuilder tt, String count, Casings casing) {
        tt.addCasing(count, casing.getLocalizedName(), false);
    }
}
