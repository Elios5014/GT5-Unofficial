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

/**
 * Invisible block in the middle of the reactor. It holds the tile that draws the star and the flying modules. With
 * other metadata it keeps the place of a module block in the docks during the flight. It is saved with its chunk, so
 * the modules come back even when the controller has forgotten that they fly.
 */
public class BlockStellarReactorRender extends Block {

    public static Block INSTANCE;
    static final int PLAIN_MODULE_META = 1, ANCHOR_META = 2;
    private static final int MODULE_LIGHT = 10;

    private BlockStellarReactorRender() {
        super(Material.iron);
        setResistance(6_000_000f);
        setHardness(-1.0f);
        setBlockName("stellarReactorRender");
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
        return metadata == 0;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        if (world.getBlockMetadata(x, y, z) == 0) return 15;
        // Only the renderer does not ask with a World. The dock around the module would be black without this
        return world instanceof World ? 0 : MODULE_LIGHT;
    }

    /** As dark as the casings that it stands for: the light of a whole dock would take half a second to update. */
    @Override
    public int getLightOpacity(IBlockAccess world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) == 0 ? 0 : 255;
    }

    @Override
    public TileEntity createTileEntity(World world, int metadata) {
        return new TileEntityStellarReactor();
    }

    /** StructureLib reads the metadata through this. */
    @Override
    public int damageDropped(int meta) {
        return meta;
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
