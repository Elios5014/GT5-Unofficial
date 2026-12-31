package tectech.thing.metaTileEntity.multi.stellar;

import java.util.Arrays;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.util.ForgeDirection;

import com.google.common.io.ByteArrayDataInput;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.Textures;
import gregtech.api.interfaces.ITexture;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;
import gregtech.api.metatileentity.implementations.MTEHatch;
import gregtech.api.render.TextureFactory;
import gregtech.common.render.IMTERenderer;
import io.netty.buffer.ByteBuf;

/** A wall screen of the control room. It draws one constant of the star on its front, and never controls anything. */
public class MTEStellarScreen extends MTEHatch implements IMTERenderer {

    /** Five minutes, one sample every five updates of one second. */
    private static final int SAMPLES = 60, SECONDS_PER_SAMPLE = 5;

    private StellarReadout.Constant constant = StellarReadout.Constant.TEMPERATURE;
    /** Not saved. Oldest first. */
    private final float[] history = new float[SAMPLES];
    private int samples, untilSample;
    private long shownAt;

    /** Last sent by the server. */
    private byte[] data = StellarReadout.NOTHING;
    /** On the client. */
    private StellarReadout.Screen screen;

    public MTEStellarScreen(int id, String name, String nameRegional, int tier) {
        super(id, name, nameRegional, tier, 0, "");
    }

    public MTEStellarScreen(String name, int tier, String[] description, ITexture[][][] textures) {
        super(name, tier, 0, description, textures);
    }

    @Override
    public IMetaTileEntity newMetaEntity(IGregTechTileEntity tileEntity) {
        return new MTEStellarScreen(mName, mTier, mDescriptionArray, mTextures);
    }

    /** Called by a formed reactor, once per second. */
    void show(boolean dwarf, StellarReadout.Gauge[] gauges) {
        StellarReadout.Gauge gauge = gauges[constant.ordinal()];
        shownAt = getBaseMetaTileEntity().getWorld()
            .getTotalWorldTime();
        if (--untilSample <= 0) {
            untilSample = SECONDS_PER_SAMPLE;
            if (samples == SAMPLES) System.arraycopy(history, 1, history, 0, --samples);
            history[samples++] = gauge.value();
        }
        sync(new StellarReadout.Screen(constant, dwarf, gauge, Arrays.copyOf(history, samples)).encode());
    }

    private void sync(byte[] next) {
        if (Arrays.equals(next, data)) return;
        data = next;
        StellarReadout.send(this, getBaseMetaTileEntity());
    }

    @Override
    public void onPostTick(IGregTechTileEntity baseMetaTileEntity, long tick) {
        super.onPostTick(baseMetaTileEntity, tick);
        // Blank once no reactor feeds it anymore
        if (baseMetaTileEntity.isServerSide() && tick % 20 == 0
            && data.length > 0
            && baseMetaTileEntity.getWorld()
                .getTotalWorldTime() - shownAt > 40) {
            samples = untilSample = 0;
            sync(StellarReadout.NOTHING);
        }
    }

    @Override
    public void onScrewdriverRightClick(ForgeDirection side, EntityPlayer player, float x, float y, float z,
        ItemStack tool) {
        constant = StellarReadout.Constant.VALUES[(constant.ordinal() + 1) % StellarReadout.Constant.VALUES.length];
        samples = untilSample = 0;
        player.addChatMessage(
            new ChatComponentTranslation("tt.stellar_screen.shows", new ChatComponentTranslation(constant.key())));
    }

    @Override
    public void writeToStream(ByteBuf buffer) {
        super.writeToStream(buffer);
        StellarReadout.write(buffer, data);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void readFromStream(ByteBuf buffer) {
        super.readFromStream(buffer);
        screen = StellarReadout.Screen.decode(StellarReadout.read(buffer));
    }

    @Override
    public void encodeRenderData(ByteBuf buffer) {
        StellarReadout.write(buffer, data);
    }

    @Override
    public void decodeRenderData(ByteArrayDataInput buffer) {
        screen = StellarReadout.Screen.decode(StellarReadout.read(buffer));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderTESR(double x, double y, double z, float timeSinceLastTick) {
        if (screen != null) {
            RenderStellarDisplays.screen(screen, getBaseMetaTileEntity().getFrontFacing(), x, y, z);
        }
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox(int x, int y, int z) {
        return IMTERenderer.super.getRenderBoundingBox(x, y, z).expand(0.1, 0.1, 0.1);
    }

    @Override
    public void saveNBTData(NBTTagCompound tag) {
        super.saveNBTData(tag);
        tag.setInteger("constant", constant.ordinal());
    }

    @Override
    public void loadNBTData(NBTTagCompound tag) {
        super.loadNBTData(tag);
        constant = StellarReadout.Constant.VALUES[tag.getInteger("constant")];
    }

    @Override
    public String[] getDescription() {
        String[] lines = new String[3];
        for (int i = 0; i < lines.length; i++) {
            lines[i] = StatCollector.translateToLocal("tt.stellar_screen.tooltip." + i);
        }
        return lines;
    }

    @Override
    public ITexture[] getTexturesActive(ITexture baseTexture) {
        return getTexturesInactive(baseTexture);
    }

    @Override
    public ITexture[] getTexturesInactive(ITexture baseTexture) {
        return new ITexture[] { baseTexture, TextureFactory.of(Textures.BlockIcons.OVERLAY_SCREEN) };
    }

    @Override
    public boolean isFacingValid(ForgeDirection facing) {
        return true;
    }

    @Override
    public boolean isValidSlot(int index) {
        return false;
    }

    @Override
    public boolean allowPullStack(IGregTechTileEntity tileEntity, int index, ForgeDirection side, ItemStack stack) {
        return false;
    }

    @Override
    public boolean allowPutStack(IGregTechTileEntity tileEntity, int index, ForgeDirection side, ItemStack stack) {
        return false;
    }
}
