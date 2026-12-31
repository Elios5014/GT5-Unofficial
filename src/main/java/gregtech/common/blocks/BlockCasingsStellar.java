package gregtech.common.blocks;

import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Textures;

/** Casings of the Stellar Confinement Reactor. */
public class BlockCasingsStellar extends BlockCasingsAbstract {

    public static final int LIGHT_PANEL_META = 3;

    public BlockCasingsStellar() {
        super(ItemCasings.class, "gt.blockcasings.stellar", MaterialCasings.INSTANCE, 5);
        register(0, ItemList.StellarHullPlating);
        register(1, ItemList.StellarFrameCasing);
        register(2, ItemList.StellarKeelPlating);
        register(LIGHT_PANEL_META, ItemList.StellarLightPanel);
        register(4, ItemList.StellarVentCasing);
    }

    @Override
    public int getTextureIndex(int aMeta) {
        // Second row of page 17, after the BEC casings
        return (17 << 7) | 16 + aMeta;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int ordinalSide, int aMeta) {
        return switch (aMeta) {
            case 0 -> Textures.BlockIcons.STELLAR_HULL.getIcon();
            case 1 -> Textures.BlockIcons.STELLAR_FRAME.getIcon();
            case 2 -> Textures.BlockIcons.STELLAR_KEEL.getIcon();
            case LIGHT_PANEL_META -> Textures.BlockIcons.STELLAR_LIGHT.getIcon();
            case 4 -> Textures.BlockIcons.STELLAR_VENT.getIcon();
            default -> Textures.BlockIcons.MACHINE_CASING_ROBUST_TUNGSTENSTEEL.getIcon();
        };
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) == LIGHT_PANEL_META ? 15 : 0;
    }
}
