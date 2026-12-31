package tectech.thing.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;

/** Local Creative demonstration; never registered on dedicated servers or in production builds. */
public final class StellarDemoCommand extends CommandBase {

    private static final int RADIUS = 4;
    private static final int HEIGHT = 7;

    enum Shell {
        CONTROLLER,
        FRAME,
        FLOOR,
        LIGHT,
        GLASS,
        WHITE_DWARF,
        BLACK_DWARF,
        UNIVERSIUM,
        FOURTH_CORE,
        COOLANT_GLASS,
        DTR_GLASS,
        DIAGNOSTICS;

        Block block() {
            return switch (this) {
                case CONTROLLER -> BlockStellarPrototype.controller;
                case FRAME -> BlockStellarCasing.frame;
                case FLOOR -> BlockStellarCasing.deck;
                case LIGHT -> BlockStellarCasing.emitter;
                case GLASS, COOLANT_GLASS, DTR_GLASS -> Blocks.stained_glass;
                case WHITE_DWARF -> BlockStellarCasing.whiteDwarf;
                case BLACK_DWARF -> BlockStellarCasing.blackDwarf;
                case UNIVERSIUM -> BlockStellarCasing.universium;
                case FOURTH_CORE -> BlockStellarCasing.fourthCore;
                case DIAGNOSTICS -> BlockStellarDiagnostics.INSTANCE;
            };
        }

        int metadata() {
            return switch (this) {
                case GLASS -> 9;
                case COOLANT_GLASS -> 3;
                case DTR_GLASS -> 10;
                default -> 0;
            };
        }

        boolean matchesMetadata(int actual) {
            return this == DIAGNOSTICS ? actual >= 0 && actual <= 2 : actual == metadata();
        }
    }

    record Part(int x, int y, int z, Shell shell) {}

    private static final List<Part> LAYOUT = List.copyOf(buildLayout());

    @Override
    public String getCommandName() {
        return "stellardemo";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/stellardemo <spawn [tidal]|collapse|reset>";
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args) {
        if (args.length == 1) return getListOfStringsMatchingLastWord(args, "spawn", "collapse", "reset");
        if (args.length == 2 && args[0].equals("spawn")) return getListOfStringsMatchingLastWord(args, "tidal");
        return List.of();
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        boolean tidal = args.length == 2 && args[0].equals("spawn") && args[1].equals("tidal");
        if (args.length != 1 && !tidal) throw new WrongUsageException(getCommandUsage(sender));
        EntityPlayerMP player = getCommandSenderAsPlayer(sender);
        if (!player.capabilities.isCreativeMode) throw new CommandException("Switch to Creative mode first.");
        switch (args[0]) {
            case "spawn" -> spawn(player, tidal);
            case "collapse", "reset" -> {
                TileEntityStellarPrototype star = nearest(player);
                if (args[0].equals("reset")) {
                    if (!star.resetDemo()) throw new CommandException("Repair the chamber before resetting it.");
                    sender.addChatMessage(new ChatComponentText("Stellar demo reset."));
                } else {
                    if (!star.collapseDemo()) throw new CommandException("The star is not lit. Run /stellardemo reset.");
                    sender.addChatMessage(new ChatComponentText("Stellar collapse triggered. Visual only."));
                }
            }
            default -> throw new WrongUsageException(getCommandUsage(sender));
        }
    }

    private static TileEntityStellarPrototype nearest(EntityPlayerMP player) {
        double closest = 24 * 24;
        TileEntityStellarPrototype found = null;
        for (Object tile : player.worldObj.loadedTileEntityList) {
            if (!(tile instanceof TileEntityStellarPrototype star) || star.isInvalid()) continue;
            double distance = player.getDistanceSq(star.xCoord + 0.5, star.yCoord + 0.5, star.zCoord + 0.5);
            if (distance < closest && player.worldObj.canMineBlock(player, star.xCoord, star.yCoord, star.zCoord)) {
                closest = distance;
                found = star;
            }
        }
        if (found == null) throw new CommandException("No stellar prototype within 24 blocks. Run /stellardemo spawn.");
        return found;
    }

    static List<Part> layout() {
        return LAYOUT;
    }

    static List<Part> tidalLayout() {
        return StellarTidalLayout.PARTS;
    }

    private static List<Part> buildLayout() {
        List<Part> parts = new ArrayList<>();
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                int distance = Math.abs(x) + Math.abs(z);
                if (distance == 0) parts.add(new Part(x, 0, z, Shell.CONTROLLER));
                else if (distance == 6) parts.add(new Part(x, 0, z, Shell.FRAME));
                else if (distance < 6) {
                    parts.add(new Part(x, 0, z, x == 0 || z == 0 ? Shell.LIGHT : Shell.FLOOR));
                }
            }
        }
        for (int[] socket : new int[][] { { RADIUS, 0 }, { -RADIUS, 0 }, { 0, RADIUS }, { 0, -RADIUS } }) {
            parts.add(new Part(socket[0], 1, socket[1], Shell.FRAME));
            parts.add(new Part(socket[0], 2, socket[1], Shell.LIGHT));
            parts.add(new Part(socket[0], 3, socket[1], Shell.GLASS));
        }
        return parts;
    }

    static boolean matches(World world, int centerX, int centerY, int centerZ) {
        return matches(world, centerX, centerY, centerZ, false);
    }

    static boolean matches(World world, int centerX, int centerY, int centerZ, boolean tidal) {
        if (tidal && BlockStellarDiagnostics.INSTANCE == null) return false;
        for (Part part : tidal ? tidalLayout() : layout()) {
            int x = centerX + part.x();
            int y = centerY + part.y();
            int z = centerZ + part.z();
            if (!world.blockExists(x, y, z) || world.getBlock(x, y, z) != part.shell().block()
                || !part.shell().matchesMetadata(world.getBlockMetadata(x, y, z))) return false;
        }
        if (!tidal) return world.getBlock(centerX, centerY + 3, centerZ) == Blocks.air;
        int starY = centerY + StellarTidalLayout.STAR_Y;
        int starZ = centerZ + StellarTidalLayout.STAR_Z;
        return clear(world, centerX - 3, starY - 3, starZ - 3, centerX + 3, starY + 3, starZ + 3);
    }

    private static boolean clear(World world, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        if (minY < 0 || maxY >= 256 || minX < -30_000_000 || maxX >= 30_000_000
            || minZ < -30_000_000 || maxZ >= 30_000_000) return false;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int y = minY; y <= maxY; y++) {
                    if (!world.blockExists(x, y, z) || world.getBlock(x, y, z) != Blocks.air) return false;
                }
            }
        }
        return true;
    }

    private static void spawn(EntityPlayerMP player, boolean tidal) {
        World world = player.worldObj;
        int direction = MathHelper.floor_double(player.rotationYaw / 90 + 0.5) & 3;
        int minX = tidal ? StellarTidalLayout.MIN_X : -RADIUS;
        int maxX = tidal ? StellarTidalLayout.MAX_X : RADIUS;
        int minY = tidal ? StellarTidalLayout.MIN_Y : 0;
        int maxY = tidal ? StellarTidalLayout.MAX_Y : HEIGHT - 1;
        int minZ = tidal ? StellarTidalLayout.MIN_Z : -RADIUS;
        int maxZ = tidal ? StellarTidalLayout.MAX_Z : RADIUS;
        int x = MathHelper.floor_double(player.posX) + new int[] { 0, -maxX - 5, 0, -minX + 5 }[direction];
        int z = MathHelper.floor_double(player.posZ) + new int[] { -minZ + 5, 0, -maxZ - 5, 0 }[direction];
        // Keep the bottom of the fault at the player's feet so it can also spawn above flat ground.
        int y = MathHelper.floor_double(player.posY) - minY;
        List<Part> parts = tidal ? tidalLayout() : layout();

        if (tidal && BlockStellarDiagnostics.INSTANCE == null) {
            throw new CommandException("The stellar diagnostics hatch is not registered. No blocks were placed.");
        }
        if (!clear(world, x + minX, y + minY, z + minZ, x + maxX, y + maxY, z + maxZ)) {
            throw new CommandException("Need a clear, loaded " + (tidal ? "49x26x35" : "9x7x9")
                + " space ahead. No blocks were placed.");
        }
        List<BlockSnapshot> placed = new ArrayList<>(parts.size());
        boolean success = false;
        try {
            for (Part part : parts) {
                int px = x + part.x();
                int py = y + part.y();
                int pz = z + part.z();
                if (!world.blockExists(px, py, pz) || !world.canMineBlock(player, px, py, pz)
                    || world.getBlock(px, py, pz) != Blocks.air) {
                    throw new CommandException("Placement refused; the demo was not created.");
                }
                BlockSnapshot snapshot = BlockSnapshot.getBlockSnapshot(world, px, py, pz);
                if (!world.setBlock(px, py, pz, part.shell().block(), part.shell().metadata(), 2)) {
                    throw new CommandException("Placement failed; the demo was not created.");
                }
                placed.add(snapshot);
                if (ForgeEventFactory.onPlayerBlockPlace(player, snapshot, ForgeDirection.UP).isCanceled()) {
                    throw new CommandException("Placement was blocked by a protection hook.");
                }
            }
            if (!(world.getTileEntity(x, y, z) instanceof TileEntityStellarPrototype star)) {
                throw new CommandException("Could not initialize the demo controller.");
            }
            star.setTidal(tidal);
            if (!star.resetDemo()) throw new CommandException("The stellar chamber did not form.");
            success = true;
        } finally {
            if (!success) {
                for (int i = placed.size() - 1; i >= 0; i--) placed.get(i).restore(true, false);
            }
        }
        player.addChatMessage(new ChatComponentText(
            (tidal ? "Tidal Fault controller at " : "Stellar demo at ") + x + ", " + y + ", " + z
                + ". Use /stellardemo collapse or /stellardemo reset."));
    }
}
