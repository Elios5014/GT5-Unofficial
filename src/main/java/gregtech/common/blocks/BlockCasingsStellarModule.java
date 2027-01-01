package gregtech.common.blocks;

import net.minecraft.util.IIcon;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Textures;

/** Casings of the craft modules of the Stellar Confinement Reactor. */
public class BlockCasingsStellarModule extends BlockCasingsAbstract {

    public BlockCasingsStellarModule() {
        super(ItemCasings.class, "gt.blockcasings.stellarmodule", MaterialCasings.INSTANCE, 6);
        register(0, ItemList.DwarfCladBendingCasing);
        register(1, ItemList.DwarfCladWiremillCasing);
        register(2, ItemList.DwarfCladCuttingCasing);
        register(3, ItemList.DwarfCladLatheCasing);
        register(4, ItemList.DwarfCladExtruderCasing);
        register(5, ItemList.DwarfCladForgeCasing);
    }

    @Override
    public int getTextureIndex(int aMeta) {
        // Third row of page 17, after the other casings of the reactor
        return (17 << 7) | 32 + aMeta;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int ordinalSide, int aMeta) {
        return switch (aMeta) {
            case 0 -> Textures.BlockIcons.STELLAR_MODULE_BENDING.getIcon();
            case 1 -> Textures.BlockIcons.STELLAR_MODULE_WIREMILL.getIcon();
            case 2 -> Textures.BlockIcons.STELLAR_MODULE_CUTTING.getIcon();
            case 3 -> Textures.BlockIcons.STELLAR_MODULE_LATHE.getIcon();
            case 4 -> Textures.BlockIcons.STELLAR_MODULE_EXTRUDER.getIcon();
            case 5 -> Textures.BlockIcons.STELLAR_MODULE_FORGE.getIcon();
            default -> Textures.BlockIcons.MACHINE_CASING_ROBUST_TUNGSTENSTEEL.getIcon();
        };
    }
}
