package tectech.thing.item;

import static net.minecraft.util.StatCollector.translateToLocal;

import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

import cpw.mods.fml.common.registry.GameRegistry;
import tectech.Reference;
import tectech.TecTech;
import tectech.thing.CustomItemList;

/** The parts that the Stellar Confinement Reactor gives access to. */
public class ItemStellarPart extends Item {

    private ItemStellarPart(String name) {
        setUnlocalizedName("tm." + name);
        setTextureName(Reference.MODID + ":" + name);
        setCreativeTab(TecTech.creativeTabTecTech);
        GameRegistry.registerItem(this, getUnlocalizedName());
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List<String> tooltip, boolean advanced) {
        tooltip.add(EnumChatFormatting.GRAY + translateToLocal(getUnlocalizedName() + ".desc"));
    }

    public static void run() {
        CustomItemList.CollapseAnchor.set(new ItemStellarPart("itemCollapseAnchor"));
        CustomItemList.CondensationCore.set(new ItemStellarPart("itemCondensationCore"));
    }
}
