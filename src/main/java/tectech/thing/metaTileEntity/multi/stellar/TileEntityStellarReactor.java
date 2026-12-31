package tectech.thing.metaTileEntity.multi.stellar;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

/** Tells clients when the modules took off and when they started to land. */
public class TileEntityStellarReactor extends TileEntity {

    private static final int RENDER_RADIUS = 150;

    private long launchTick;
    private long landingTick = StellarFlight.NOT_LANDING;

    private double massFrom, massTarget;
    private long massTick;

    private boolean dwarf;

    void setMass(double from, double target, long tick, boolean dwarf) {
        if (tick == massTick && dwarf == this.dwarf) return;
        this.dwarf = dwarf;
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

    /** 0 for a plain module, or the number of its anchor. */
    public int module(int direction) {
        return modules >> 4 * direction & 15;
    }

    public boolean isDwarf() {
        return dwarf;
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
        return (dwarf ? StellarTier.DWARF : StellarTier.FUSION)
            .mass(massFrom, massTarget, time(partialTicks) - massTick);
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

    @Override
    public double getMaxRenderDistanceSquared() {
        return Double.MAX_VALUE;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("modules", modules);
        tag.setLong("launchTick", launchTick);
        tag.setLong("landingTick", landingTick);
        tag.setDouble("massFrom", massFrom);
        tag.setDouble("massTarget", massTarget);
        tag.setLong("massTick", massTick);
        tag.setBoolean("dwarf", dwarf);
        tag.setFloat("temperature", temperature);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        modules = tag.getInteger("modules");
        launchTick = tag.getLong("launchTick");
        landingTick = tag.getLong("landingTick");
        massFrom = tag.getDouble("massFrom");
        massTarget = tag.getDouble("massTarget");
        massTick = tag.getLong("massTick");
        dwarf = tag.getBoolean("dwarf");
        temperature = tag.getFloat("temperature");
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }
}
