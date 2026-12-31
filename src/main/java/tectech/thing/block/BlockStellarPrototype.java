package tectech.thing.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.launchwrapper.Launch;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import codechicken.nei.api.API;
import cpw.mods.fml.common.registry.GameRegistry;
import tectech.Reference;
import tectech.thing.gui.StellarPrototypeUI;

public final class BlockStellarPrototype extends BlockContainer {

    public static final boolean ENABLED = Boolean.TRUE.equals(Launch.blackboard.get("fml.deobfuscatedEnvironment"));
    static BlockStellarPrototype controller;

    private BlockStellarPrototype() {
        super(Material.iron);
        setBlockName("stellarPrototype");
        setBlockTextureName("gregtech:materialicons/CUSTOM/stellar/blockCasingAdvanced");
        setHardness(1.0F);
    }

    public static void register() {
        controller = new BlockStellarPrototype();
        GameRegistry.registerBlock(controller, "stellar_prototype");
        BlockStellarCasing.register();
        BlockStellarDiagnostics.register();
        GameRegistry.registerTileEntity(TileEntityStellarPrototype.class, Reference.MODID + ":stellar_prototype");
        // They look like parts of the real reactor
        for (Object block : blockRegistry) {
            if (block instanceof BlockStellarPrototype || block instanceof BlockStellarCasing
                || block instanceof BlockStellarDiagnostics) API.hideItem(new ItemStack((Block) block));
        }
    }

    @Override
    public TileEntity createNewTileEntity(World world, int metadata) {
        return new TileEntityStellarPrototype();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        return world.isRemote || StellarPrototypeUI.open(player, world, x, y, z);
    }
}
