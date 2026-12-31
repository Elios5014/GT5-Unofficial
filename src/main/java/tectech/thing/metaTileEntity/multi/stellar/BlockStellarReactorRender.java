package tectech.thing.metaTileEntity.multi.stellar;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.Mods;
import tectech.Reference;

/** Invisible block in the middle of the reactor. It holds the tile that draws the star and the flying modules. */
public class BlockStellarReactorRender extends Block {

    public static Block INSTANCE;

    private BlockStellarReactorRender() {
        super(Material.iron);
        setResistance(20f);
        setHardness(-1.0f);
        setBlockName("stellarReactorRender");
        setLightLevel(1.0f);
    }

    public static void run() {
        INSTANCE = new BlockStellarReactorRender();
        GameRegistry.registerBlock(INSTANCE, "StellarReactorRenderBlock");
        if (Mods.NotEnoughItems.isModLoaded()) codechicken.nei.api.API.hideItem(new ItemStack(INSTANCE));
        GameRegistry.registerTileEntity(TileEntityStellarReactor.class, Reference.MODID + ":StellarReactorRenderBlock");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister) {}

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public boolean hasTileEntity(int metadata) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int metadata) {
        return new TileEntityStellarReactor();
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        return new ArrayList<>();
    }

    @Override
    public boolean isCollidable() {
        return false;
    }

    @Override
    public boolean getBlocksMovement(IBlockAccess world, int x, int y, int z) {
        return true;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }
}
