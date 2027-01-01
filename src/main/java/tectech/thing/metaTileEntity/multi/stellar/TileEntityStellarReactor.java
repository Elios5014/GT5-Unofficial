package tectech.thing.metaTileEntity.multi.stellar;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

/** What clients show of the reactor: the flight of its modules, its star and what the star feeds. */
public class TileEntityStellarReactor extends TileEntity {

    private static final int RENDER_RADIUS = 150;

    private long launchTick;
    private long landingTick = StellarFlight.NOT_LANDING;

    private double massFrom, massTarget;
    private long massTick;

    private StellarTier tier = StellarTier.FUSION;

    /** Percents of the cores of a dwarf star, one per byte from White Dwarf down, or 0. */
    private int mix;
    /** How badly the star is doing, from 0 to 1: instability, or overheating of a Tier I core. */
    private float stress;
    private boolean muffled;
    private long collapseTick;
    private float collapseRadius;
    /** On the client, to move from one step of the stress to the next. */
    private float stressFrom;
    private long stressTick;
    /** The hum that the client plays. */
    Object hum;

    /** How long the flash of a lost star lasts. */
    private static final int COLLAPSE_FLASH_TICKS = 40;

    /** The controller. Clients do not need it. */
    private int ownerX, ownerY, ownerZ;

    void setOwner(int x, int y, int z) {
        ownerX = x;
        ownerY = y;
        ownerZ = z;
    }

    boolean isOwnedBy(int x, int y, int z) {
        return x == ownerX && y == ownerY && z == ownerZ;
    }

    /** The stress is sent in steps of 5%, so that it rarely changes. */
    void setState(int mix, double stress, boolean muffled) {
        float step = Math.round(20 * stress) / 20F;
        if (mix == this.mix && step == this.stress && muffled == this.muffled) return;
        this.mix = mix;
        this.stress = step;
        this.muffled = muffled;
        sync();
    }

    /** @param radius in blocks, of the star that is lost */
    void collapse(float radius) {
        collapseTick = worldObj.getTotalWorldTime();
        collapseRadius = radius;
        sync();
    }

    public int mix() {
        return mix;
    }

    public float stress(float partialTicks) {
        float part = (float) Math.max(0, Math.min(1, (time(partialTicks) - stressTick) / 40));
        return stressFrom + (stress - stressFrom) * part;
    }

    /** From 0 to 1 while the flash of a lost star runs, and 1 afterwards. */
    public float collapseProgress(float partialTicks) {
        if (collapseRadius <= 0) return 1;
        return (float) Math.max(0, Math.min(1, (time(partialTicks) - collapseTick) / COLLAPSE_FLASH_TICKS));
    }

    public float collapseRadius() {
        return collapseRadius;
    }

    /** While a star burns here, unless the reactor is muffled. */
    boolean isHumming() {
        return !muffled && power(0) > 0 && mass(0) > 0;
    }

    /** @param tick when the change started, so a new one always has another tick */
    void setMass(double from, double target, long tick, StellarTier tier) {
        if (tick == massTick && tier == this.tier) return;
        this.tier = tier;
        massFrom = from;
        massTarget = target;
        massTick = tick;
        sync();
    }

    private float temperature;

    /** Sent in steps, because only its color shows. */
    void setTemperature(double temperature) {
        if (Math.abs(temperature - this.temperature) < 3) return;
        this.temperature = (float) temperature;
        sync();
    }

    /** Points of the White Dwarf and of the Black Dwarf above what the jobs want, or below. */
    private int whiteError, blackError;
    /** On the client, to move the modules slowly. */
    private final float[] leadFrom = new float[2];
    private long leadTick;
    private static final int LEAD_TICKS = 60;

    void setMixErrors(int white, int black) {
        if (white == whiteError && black == blackError) return;
        whiteError = white;
        blackError = black;
        sync();
    }

    /** @param module 0 for a plain one, or the number of its anchor */
    public float lead(int module, float partialTicks) {
        if (module != 1 && module != 2) return 0;
        float from = leadFrom[module - 1], to = StellarFlight.lead(module == 1 ? whiteError : blackError);
        float part = (float) Math.max(0, Math.min(1, (time(partialTicks) - leadTick) / LEAD_TICKS));
        return from + (to - from) * part * part * (3 - 2 * part);
    }

    /** In megakelvins. */
    public float temperature() {
        return temperature;
    }

    private int modules;

    /** @param modules four bits for each direction: +X, +Z, -X and -Z. */
    void setModules(int modules) {
        if (modules == this.modules) return;
        this.modules = modules;
        sync();
    }

    private int feeds;
    /** On the client, to fade the arcs in and out. */
    private final float[] feedShown = new float[4];
    private final int[] feedProcess = new int[4];
    private float feedDrawnAt;

    /** @param feeds one byte for each direction, as in {@link #feed} */
    void setFeeds(int feeds) {
        if (feeds == this.feeds) return;
        this.feeds = feeds;
        sync();
    }

    /** What a craft module takes from the star: its process, then from 1 to 15 with its speed. */
    static int feed(MTEStellarMetalworks.Process process, double speed) {
        double part = Math.log(speed / 5) / Math.log(128);
        return process.ordinal() << 4 | 1 + (int) Math.round(14 * Math.max(0, Math.min(1, part)));
    }

    /** @param now in seconds */
    void fadeFeeds(float now) {
        float part = Math.max(0, Math.min(1, 3 * (now - feedDrawnAt)));
        feedDrawnAt = now;
        for (int i = 0; i < feedShown.length; i++) {
            int feed = feeds >> 8 * i & 255;
            if (feed != 0) feedProcess[i] = feed >> 4;
            feedShown[i] += ((feed & 15) / 15F - feedShown[i]) * part;
        }
    }

    /** From 0 without a craft to 1 at the highest speed. */
    float feedStrength(int direction) {
        return feedShown[direction];
    }

    MTEStellarMetalworks.Process feedProcess(int direction) {
        return MTEStellarMetalworks.Process.VALUES[feedProcess[direction]];
    }

    /** 0 for a plain module, or the number of its anchor. */
    public int module(int direction) {
        return modules >> 4 * direction & 15;
    }

    /** Whether the star has a mix, unlike a Tier I core. */
    public boolean isStar() {
        return tier != StellarTier.FUSION;
    }

    void setFlight(long launchTick, long landingTick) {
        if (launchTick == this.launchTick && landingTick == this.landingTick) return;
        this.launchTick = launchTick;
        this.landingTick = landingTick;
        sync();
    }

    private void sync() {
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    public float lift(float partialTicks) {
        return StellarFlight.lift(time(partialTicks), launchTick, landingTick);
    }

    public float power(float partialTicks) {
        return StellarFlight.power(time(partialTicks), launchTick, landingTick);
    }

    public float orbit(float partialTicks) {
        return StellarFlight.orbit(time(partialTicks), launchTick, landingTick);
    }

    public double mass(float partialTicks) {
        return tier.mass(massFrom, massTarget, time(partialTicks) - massTick);
    }

    private double time(float partialTicks) {
        return worldObj.getTotalWorldTime() + (double) partialTicks;
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord + 1, yCoord + 1, zCoord + 1)
            .expand(RENDER_RADIUS, RENDER_RADIUS, RENDER_RADIUS);
    }

    /** First what is solid, then the glows. */
    @Override
    public boolean shouldRenderInPass(int pass) {
        return pass == 0 || pass == 1;
    }

    @Override
    public double getMaxRenderDistanceSquared() {
        return Double.MAX_VALUE;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("ownerX", ownerX);
        tag.setInteger("ownerY", ownerY);
        tag.setInteger("ownerZ", ownerZ);
        tag.setInteger("modules", modules);
        tag.setInteger("feeds", feeds);
        tag.setLong("launchTick", launchTick);
        tag.setLong("landingTick", landingTick);
        tag.setDouble("massFrom", massFrom);
        tag.setDouble("massTarget", massTarget);
        tag.setLong("massTick", massTick);
        tag.setByte("tier", (byte) tier.ordinal());
        tag.setFloat("temperature", temperature);
        tag.setInteger("mix", mix);
        tag.setFloat("stress", stress);
        tag.setInteger("whiteError", whiteError);
        tag.setInteger("blackError", blackError);
        tag.setBoolean("muffled", muffled);
        tag.setLong("collapseTick", collapseTick);
        tag.setFloat("collapseRadius", collapseRadius);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        ownerX = tag.getInteger("ownerX");
        ownerY = tag.getInteger("ownerY");
        ownerZ = tag.getInteger("ownerZ");
        modules = tag.getInteger("modules");
        feeds = tag.getInteger("feeds");
        launchTick = tag.getLong("launchTick");
        landingTick = tag.getLong("landingTick");
        massFrom = tag.getDouble("massFrom");
        massTarget = tag.getDouble("massTarget");
        massTick = tag.getLong("massTick");
        tier = StellarTier.values()[tag.getByte("tier")];
        temperature = tag.getFloat("temperature");
        mix = tag.getInteger("mix");
        stress = tag.getFloat("stress");
        whiteError = tag.getInteger("whiteError");
        blackError = tag.getInteger("blackError");
        muffled = tag.getBoolean("muffled");
        collapseTick = tag.getLong("collapseTick");
        collapseRadius = tag.getFloat("collapseRadius");
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        float shown = stress(0), white = lead(1, 0), black = lead(2, 0);
        int oldWhite = whiteError, oldBlack = blackError;
        readFromNBT(packet.func_148857_g());
        stressFrom = shown;
        stressTick = worldObj.getTotalWorldTime();
        // Other packets must not slow a move that runs
        if (oldWhite == whiteError && oldBlack == blackError) return;
        leadFrom[0] = white;
        leadFrom[1] = black;
        leadTick = stressTick;
    }
}
