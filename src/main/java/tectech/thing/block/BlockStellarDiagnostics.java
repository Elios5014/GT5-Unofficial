package tectech.thing.block;

import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import tectech.thing.gui.StellarPrototypeUI;

public final class BlockStellarDiagnostics extends Block {

    static BlockStellarDiagnostics INSTANCE;
    private static final int OFFSET_X = 2;
    private static final int LINK_CHECK_TICKS = 20;
    private static final String[] MODES = { "Instability", "Coolant deficit", "DTR deficit" };

    private final Map<TileEntityStellarPrototype, Integer> lastSignals = new WeakHashMap<>();

    private BlockStellarDiagnostics() {
        super(Material.iron);
        setBlockName("stellarDiagnosticsHatch");
        setBlockTextureName("gregtech:materialicons/CUSTOM/stellar/blockCasing");
        setHardness(2.0F);
        setStepSound(soundTypeMetal);
    }

    static void register() {
        if (!BlockStellarPrototype.ENABLED) return;
        INSTANCE = new BlockStellarDiagnostics();
        GameRegistry.registerBlock(INSTANCE, "stellar_diagnostics_hatch");
    }

    private static boolean loaded(World world, int x, int y, int z) {
        return x >= -30_000_000 && x < 30_000_000 && z >= -30_000_000 && z < 30_000_000
            && y >= 0 && y < 256 && world.blockExists(x, y, z);
    }

    private static TileEntityStellarPrototype controllerAt(World world, int x, int y, int z) {
        if (!BlockStellarPrototype.ENABLED || !loaded(world, x, y, z)
            || world.getBlock(x, y, z) != BlockStellarPrototype.controller) return null;
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileEntityStellarPrototype star && !star.isInvalid() && star.getWorldObj() == world
            && star.xCoord == x && star.yCoord == y && star.zCoord == z ? star : null;
    }

    public static void refresh(TileEntityStellarPrototype tile) {
        if (INSTANCE == null || tile == null) return;
        World world = tile.getWorldObj();
        if (world == null || world.isRemote || controllerAt(world, tile.xCoord, tile.yCoord, tile.zCoord) != tile) return;

        int x = tile.xCoord + OFFSET_X;
        int y = tile.yCoord;
        int z = tile.zCoord;
        if (loaded(world, x, y, z) && world.getBlock(x, y, z) == INSTANCE) {
            INSTANCE.publish(world, x, y, z, tile, mode(world, x, y, z), false);
        } else {
            INSTANCE.lastSignals.remove(tile);
        }
    }

    private static int mode(World world, int x, int y, int z) {
        int metadata = world.getBlockMetadata(x, y, z);
        return metadata >= 0 && metadata < MODES.length ? metadata : 0;
    }

    /** Maps a live amount/max ratio to 1–15; zero is reserved for an inactive reading. */
    public static int analog(boolean active, int amount, int maximum) {
        if (!active) return 0;
        if (amount <= 0 || maximum <= 0) return 1;
        return 1 + (int) (14L * Math.min(amount, maximum) / maximum);
    }

    private static int signal(TileEntityStellarPrototype tile, int mode) {
        if (tile == null || !tile.diagnosticActive()) return 0;
        if (mode == 0) return analog(true, tile.instabilityPercent(), 100);
        int fluid = mode - 1;
        int target = tile.diagnosticTarget(fluid);
        int minimum = target - target / 10;
        return analog(true, minimum - Math.max(0, tile.diagnosticFlow(fluid)), minimum);
    }

    @Override
    public boolean hasComparatorInputOverride() {
        return true;
    }

    @Override
    public int getComparatorInputOverride(World world, int x, int y, int z, int side) {
        if (!loaded(world, x, y, z)) return 0;
        return signal(controllerAt(world, x - OFFSET_X, y, z), mode(world, x, y, z));
    }

    private int publish(World world, int x, int y, int z, TileEntityStellarPrototype tile, int mode, boolean force) {
        int value = signal(tile, mode);
        Integer previous = tile == null ? null : lastSignals.put(tile, value);
        if (force || previous == null || previous != value) {
            world.func_147453_f(x, y, z, this);
            if (value > 0 && (previous == null || previous == 0)) {
                world.scheduleBlockUpdate(x, y, z, this, LINK_CHECK_TICKS);
            }
        }
        return value;
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        if (!world.isRemote && loaded(world, x, y, z)) {
            publish(world, x, y, z, controllerAt(world, x - OFFSET_X, y, z), mode(world, x, y, z), true);
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block oldBlock, int oldMetadata) {
        super.breakBlock(world, x, y, z, oldBlock, oldMetadata);
        if (!world.isRemote && loaded(world, x, y, z)) {
            lastSignals.remove(controllerAt(world, x - OFFSET_X, y, z));
            world.func_147453_f(x, y, z, this);
        }
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random random) {
        if (world.isRemote || !loaded(world, x, y, z) || world.getBlock(x, y, z) != this) return;
        TileEntityStellarPrototype tile = controllerAt(world, x - OFFSET_X, y, z);
        // A removed or unloaded controller cannot call refresh to clear a live signal.
        if (tile == null) {
            world.func_147453_f(x, y, z, this);
        } else if (publish(world, x, y, z, tile, mode(world, x, y, z), false) > 0) {
            world.scheduleBlockUpdate(x, y, z, this, LINK_CHECK_TICKS);
        }
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!BlockStellarPrototype.ENABLED) return false;
        if (world.isRemote) return true;
        if (!loaded(world, x, y, z) || world.getBlock(x, y, z) != this
            || !StellarPrototypeUI.canInteract(player, world, x, y, z)) return false;

        TileEntityStellarPrototype tile = controllerAt(world, x - OFFSET_X, y, z);
        int mode = mode(world, x, y, z);
        if (player.isSneaking()) {
            int next = (mode + 1) % MODES.length;
            if (world.setBlockMetadataWithNotify(x, y, z, next, 2)) {
                publish(world, x, y, z, tile, next, true);
                say(player, "Comparator mode: " + MODES[next]);
            }
        } else if (tile == null) {
            say(player, "Stellar Diagnostics: No controller two blocks west.");
        } else {
            say(player, "Stellar Diagnostics | " + tile.phaseName() + " | Comparator: " + MODES[mode] + " = "
                + signal(tile, mode) + (tile.diagnosticActive() ? "" : " (inactive)"));
            say(player, "Instability: " + tile.instabilityPercent() + "% (" + tile.diagnosticTrend() + ") | Priority: "
                + tile.priorityName() + " | Transition: " + tile.transitionPercent() + "%");
            reportFlow(player, tile, 0, "Coolant");
            reportFlow(player, tile, 1, "DTR");
        }
        return true;
    }

    private static void reportFlow(EntityPlayer player, TileEntityStellarPrototype tile, int fluid, String name) {
        int actual = tile.diagnosticFlow(fluid);
        int target = tile.diagnosticTarget(fluid);
        int window = target / 10;
        int min = target - window;
        int max = target + window;
        String status = actual < min ? "LOW" : actual > max ? "HIGH" : "IN RANGE";
        say(player, name + ": " + actual + " actual / " + target + " current target / "
            + tile.diagnosticDestination(fluid) + " next target | Safe: " + min + "–" + max + " mB/t | " + status);
    }

    private static void say(EntityPlayer player, String text) {
        player.addChatMessage(new ChatComponentText(text));
    }
}
