package tectech.thing.metaTileEntity.multi.stellar;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import gregtech.api.enums.SoundResource;

/**
 * The sounds of the reactor. They are all mono: stereo ones are heard everywhere at full volume.
 */
@SideOnly(Side.CLIENT)
final class StellarSounds {

    private StellarSounds() {}

    /** Starts the hum of a burning star, or starts it again when the game has dropped it. Once per second at most. */
    static void hum(TileEntityStellarReactor tile) {
        if (!tile.isHumming()) return;
        long now = tile.getWorldObj()
            .getTotalWorldTime();
        SoundHandler sounds = Minecraft.getMinecraft()
            .getSoundHandler();
        if (tile.hum instanceof Hum hum && (now - hum.started < 20 || sounds.isSoundPlaying(hum))) return;
        Hum hum = new Hum(tile, now);
        tile.hum = hum;
        sounds.playSound(hum);
    }

    /** Two soft notes every two seconds, heard up to 16 blocks away. It stops as soon as this is no longer called. */
    static void alarm(int x, int y, int z, long tick) {
        long phase = tick % 40;
        if (phase != 0 && phase != 8) return;
        Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(
                new PositionedSoundRecord(
                    SoundResource.NOTE_PLING.resourceLocation,
                    1F,
                    phase == 0 ? 0.9F : 0.7F,
                    x + 0.5F,
                    y + 0.5F,
                    z + 0.5F));
    }

    private static final class Hum extends MovingSound {

        /** Above 1, the volume only widens the range: 16 blocks for each unit. */
        private static final float RANGE = 5F;

        private final TileEntityStellarReactor tile;
        private final long started;

        private Hum(TileEntityStellarReactor tile, long started) {
            super(SoundResource.GTCEU_LOOP_HUM.resourceLocation);
            this.tile = tile;
            this.started = started;
            repeat = true;
            volume = RANGE;
            field_147663_c = 0.55F;
            xPosF = tile.xCoord + 0.5F;
            yPosF = tile.yCoord + 0.5F;
            zPosF = tile.zCoord + 0.5F;
        }

        @Override
        public void update() {
            World world = Minecraft.getMinecraft().theWorld;
            if (world == null || world.getTileEntity(tile.xCoord, tile.yCoord, tile.zCoord) != tile
                || !tile.isHumming()) {
                donePlaying = true;
                return;
            }
            // It fades with the light of the star
            volume = tile.power(0);
        }
    }
}
