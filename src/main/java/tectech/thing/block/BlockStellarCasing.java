package tectech.thing.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

final class BlockStellarCasing extends Block {

    static Block frame;
    static Block deck;
    static Block emitter;
    static Block whiteDwarf;
    static Block blackDwarf;
    static Block universium;
    static Block fourthCore;

    private final int tint;

    private BlockStellarCasing(String name, String texture) {
        this(name, texture, 0xFFFFFF);
    }

    private BlockStellarCasing(String name, String texture, int tint) {
        super(Material.iron);
        this.tint = tint;
        setBlockName(name);
        setBlockTextureName(texture);
        setHardness(2.0F);
        setStepSound(soundTypeMetal);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int colorMultiplier(IBlockAccess world, int x, int y, int z) {
        return tint;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getRenderColor(int metadata) {
        return tint;
    }

    static void register() {
        frame = new BlockStellarCasing("stellarContainmentCasing", "gregtech:materialicons/CUSTOM/stellar/blockCasingAdvanced");
        deck = new BlockStellarCasing("stellarDeckCasing", "gregtech:materialicons/CUSTOM/stellar/blockCasing");
        emitter = new BlockStellarCasing("stellarEmitterCasing", "gregtech:materialicons/CUSTOM/energetic/blockCasingAdvanced")
            .setLightLevel(0.65F);
        GameRegistry.registerBlock(frame, "stellar_containment_casing");
        GameRegistry.registerBlock(deck, "stellar_deck_casing");
        GameRegistry.registerBlock(emitter, "stellar_emitter_casing");
        whiteDwarf = registerAnchor("stellarWhiteDwarfCasing", "stellar_white_dwarf_casing", "energeticsilver", 0xFFF3DA);
        blackDwarf = registerAnchor("stellarBlackDwarfCasing", "stellar_black_dwarf_casing", "darksteel", 0xAD99FF);
        universium = registerAnchor("stellarUniversiumCasing", "stellar_universium_casing", "stellar", 0x83D9E8);
        fourthCore = registerAnchor("stellarFourthCoreCasing", "stellar_fourth_core_casing", "endsteel", 0xE2B180);
    }

    private static Block registerAnchor(String name, String id, String texture, int tint) {
        Block block = new BlockStellarCasing(name, "gregtech:materialicons/CUSTOM/" + texture + "/blockCasingAdvanced", tint);
        GameRegistry.registerBlock(block, id);
        return block;
    }
}
