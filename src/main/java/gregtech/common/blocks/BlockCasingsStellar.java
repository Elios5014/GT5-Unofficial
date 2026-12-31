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
    /** Casings from here on are only used by the anchors. */
    public static final int FIRST_ANCHOR_META = 5;

    public BlockCasingsStellar() {
        super(ItemCasings.class, "gt.blockcasings.stellar", MaterialCasings.INSTANCE, 15);
        register(0, ItemList.StellarHullPlating);
        register(1, ItemList.StellarFrameCasing);
        register(2, ItemList.StellarKeelPlating);
        register(LIGHT_PANEL_META, ItemList.StellarLightPanel);
        register(4, ItemList.StellarVentCasing);
        register(5, ItemList.WhiteDwarfLightPanel);
        register(6, ItemList.WhiteDwarfVentCasing);
        register(7, ItemList.BlackDwarfLightPanel);
        register(8, ItemList.BlackDwarfVentCasing);
        register(9, ItemList.UniversiumHullPlating);
        register(10, ItemList.UniversiumLightPanel);
        register(11, ItemList.UniversiumVentCasing);
        register(12, ItemList.StrangeMatterHullPlating);
        register(13, ItemList.StrangeMatterLightPanel);
        register(14, ItemList.StrangeMatterVentCasing);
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
            case 5 -> Textures.BlockIcons.STELLAR_WHITE_LIGHT.getIcon();
            case 6 -> Textures.BlockIcons.STELLAR_WHITE_VENT.getIcon();
            case 7 -> Textures.BlockIcons.STELLAR_BLACK_LIGHT.getIcon();
            case 8 -> Textures.BlockIcons.STELLAR_BLACK_VENT.getIcon();
            case 9 -> Textures.BlockIcons.STELLAR_UNIVERSIUM_HULL.getIcon();
            case 10 -> Textures.BlockIcons.STELLAR_UNIVERSIUM_LIGHT.getIcon();
            case 11 -> Textures.BlockIcons.STELLAR_UNIVERSIUM_VENT.getIcon();
            case 12 -> Textures.BlockIcons.STELLAR_STRANGE_HULL.getIcon();
            case 13 -> Textures.BlockIcons.STELLAR_STRANGE_LIGHT.getIcon();
            case 14 -> Textures.BlockIcons.STELLAR_STRANGE_VENT.getIcon();
            default -> Textures.BlockIcons.MACHINE_CASING_ROBUST_TUNGSTENSTEEL.getIcon();
        };
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return switch (world.getBlockMetadata(x, y, z)) {
            case LIGHT_PANEL_META, 5, 7, 10, 13 -> 15;
            default -> 0;
        };
    }
}
