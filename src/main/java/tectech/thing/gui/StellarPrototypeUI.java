package tectech.thing.gui;

import java.util.function.IntConsumer;
import java.util.function.Supplier;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.util.FakePlayer;

import com.gtnewhorizons.modularui.api.ModularUITextures;
import com.gtnewhorizons.modularui.api.drawable.Text;
import com.gtnewhorizons.modularui.api.math.Alignment;
import com.gtnewhorizons.modularui.api.screen.ModularUIContext;
import com.gtnewhorizons.modularui.api.screen.ModularWindow;
import com.gtnewhorizons.modularui.api.screen.UIBuildContext;
import com.gtnewhorizons.modularui.api.widget.Widget;
import com.gtnewhorizons.modularui.common.builder.UIBuilder;
import com.gtnewhorizons.modularui.common.builder.UIInfo;
import com.gtnewhorizons.modularui.common.internal.wrapper.ModularGui;
import com.gtnewhorizons.modularui.common.internal.wrapper.ModularUIContainer;
import com.gtnewhorizons.modularui.common.widget.ButtonWidget;
import com.gtnewhorizons.modularui.common.widget.TextWidget;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import tectech.thing.block.BlockStellarPrototype;
import tectech.thing.block.TileEntityStellarPrototype;

public final class StellarPrototypeUI {

    // Keep ModularUI's numeric registration order identical on both sides; gate access at the factories.
    private static final UIInfo<?, ?> UI = UIBuilder.of()
        .container((player, world, x, y, z) -> {
            TileEntityStellarPrototype tile = findTile(world, x, y, z);
            return canUse(player, world, tile) ? container(player, world, tile) : null;
        })
        .gui((player, world, x, y, z) -> world.isRemote ? createGui(player, world, x, y, z) : null)
        .build();

    private StellarPrototypeUI() {}

    public static void init() {}

    /** Call on the logical server from the prototype block's right-click handler. */
    public static boolean open(EntityPlayer player, World world, int x, int y, int z) {
        if (world.isRemote || !canUse(player, world, findTile(world, x, y, z))) return false;
        UI.open(player, world, x, y, z);
        return true;
    }

    private static TileEntityStellarPrototype findTile(World world, int x, int y, int z) {
        if (!BlockStellarPrototype.ENABLED || !world.blockExists(x, y, z)
            || !(world.getBlock(x, y, z) instanceof BlockStellarPrototype)) return null;
        TileEntity tile = world.getTileEntity(x, y, z);
        return tile instanceof TileEntityStellarPrototype star && !star.isInvalid() ? star : null;
    }

    private static boolean canUse(EntityPlayer player, World world, TileEntityStellarPrototype tile) {
        return tile != null && tile.getWorldObj() == world
            && canInteract(player, world, tile.xCoord, tile.yCoord, tile.zCoord)
            && findTile(world, tile.xCoord, tile.yCoord, tile.zCoord) == tile;
    }

    public static boolean canInteract(EntityPlayer player, World world, int x, int y, int z) {
        return BlockStellarPrototype.ENABLED && !world.isRemote
            && player instanceof EntityPlayerMP serverPlayer
            && !(player instanceof FakePlayer)
            && !serverPlayer.mcServer.isDedicatedServer()
            && player.getCommandSenderName().equals(serverPlayer.mcServer.getServerOwner())
            && player.worldObj == world
            && player.isEntityAlive()
            && player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) <= 64
            && world.canMineBlock(player, x, y, z);
    }

    @SideOnly(Side.CLIENT)
    private static Object createGui(EntityPlayer player, World world, int x, int y, int z) {
        TileEntityStellarPrototype tile = findTile(world, x, y, z);
        return tile == null ? null : new ModularGui(container(player, world, tile));
    }

    private static ModularUIContainer container(EntityPlayer player, World world, TileEntityStellarPrototype tile) {
        UIBuildContext context = new UIBuildContext(player);
        context.setShowNEI(false);
        if (!world.isRemote) context.setValidator(() -> canUse(player, world, tile));

        IntConsumer act = id -> {
            if (canUse(player, world, tile) && (id < 8 || tile.isTidal())) tile.uiAction(id);
        };
        ModularWindow window = ModularWindow.builder(216, 225)
            .setBackground(ModularUITextures.VANILLA_BACKGROUND)
            .widget(
                new TextWidget(new Text("Stellar Prototype | DevEnv").format(EnumChatFormatting.BOLD))
                    .setTextAlignment(Alignment.CenterLeft)
                    .setPos(12, 9)
                    .setSize(192, 14))
            .widget(readout(() -> "Phase: " + tile.phaseName(), 12, 28, 192))
            .widget(readout(() -> "Structure: " + (tile.isFormed() ? "Formed" : "Unformed"), 12, 43, 102))
            .widget(readout(() -> "Instability: " + tile.instabilityPercent() + "%", 116, 43, 88))
            .widget(readout(() -> tile.isTidal() ? "Trend: " + tile.diagnosticTrend() + " | Actual / target (mB/t)"
                : "Target flow: " + tile.targetFlow(), 12, 58, 192))
            .widget(readout(() -> tile.isTidal() ? flow(tile, 0, "Coolant") : "Helium flow: " + tile.heliumFlow(),
                12, 78, 140))
            .widget(readout(() -> tile.isTidal() ? flow(tile, 1, "DTR") : "DTR flow: " + tile.dtrFlow(),
                12, 99, 140))
            .widget(button("-", 158, 78, 21, 2, act))
            .widget(button("+", 183, 78, 21, 3, act))
            .widget(button("-", 158, 99, 21, 4, act))
            .widget(button("+", 183, 99, 21, 5, act))
            .widget(button("Ignite", 12, 119, 94, 0, act))
            .widget(button("Shutdown", 110, 119, 94, 1, act))
            .widget(button("Demo Collapse", 12, 142, 94, 6, act))
            .widget(button("Reset", 110, 142, 94, 7, act))
            .widget(readout(() -> tile.isTidal() ? "Mass: " + tile.massPercent() + "%" : "", 12, 165, 94))
            .widget(readout(() -> tile.isTidal() ? "Priority: " + tile.priorityName() : "", 110, 165, 94))
            .widget(button("Toggle Mass", 12, 185, 94, 8, act).setEnabled(widget -> tile.isTidal()))
            .widget(button("Toggle Priority", 110, 185, 94, 9, act).setEnabled(widget -> tile.isTidal()))
            .widget(readout(() -> tile.isTidal() ? "Transition: " + tile.transitionPercent() + "%" : "", 12, 205, 192))
            .build();
        return new ModularUIContainer(new ModularUIContext(context, null), window);
    }

    private static String flow(TileEntityStellarPrototype tile, int fluid, String name) {
        return name + ": " + tile.diagnosticFlow(fluid) + " / " + tile.diagnosticTarget(fluid);
    }

    private static Widget readout(Supplier<String> text, int x, int y, int width) {
        return TextWidget.dynamicString(text)
            .setSynced(true)
            .setTextAlignment(Alignment.CenterLeft)
            .setPos(x, y)
            .setSize(width, 16);
    }

    private static Widget button(String label, int x, int y, int width, int action, IntConsumer onClick) {
        Text caption = new Text(label).color(0xFFFFFFFF).shadow();
        return new ButtonWidget().setOnClick((click, widget) -> {
            if (click.mouseButton == 0) onClick.accept(action);
        })
            .setHoveredBackground(ModularUITextures.VANILLA_BUTTON_HOVERED, caption)
            .setBackground(ModularUITextures.VANILLA_BUTTON_NORMAL, caption)
            .setPos(x, y)
            .setSize(width, 18);
    }
}
