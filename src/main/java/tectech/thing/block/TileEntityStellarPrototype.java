package tectech.thing.block;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

public final class TileEntityStellarPrototype extends TileEntity {

    static final int RUNNING_FLOW = 100;
    static final int MIN_FLOW = 40;
    static final int COOLDOWN_TICKS = 160;
    static final float CRITICAL = 400;
    static final float COLLAPSE = 600;
    static final int GROWTH_TICKS = 160;

    private enum Phase {
        OFF,
        RUNNING,
        COOLING,
        COLLAPSED
    }

    private Phase phase = Phase.OFF;
    private int helium = RUNNING_FLOW;
    private int dtr = RUNNING_FLOW;
    private int phaseTicks;
    private float instability;
    private boolean formed;
    private long clientSnapshotTick;
    private boolean tidal;
    private boolean highMass, condensate;
    private int massTicks, priorityTicks, trend;
    private int cooldownCoolant = RUNNING_FLOW, cooldownDtr = RUNNING_FLOW;

    void setTidal(boolean tidal) {
        this.tidal = tidal;
    }

    public boolean isTidal() {
        return tidal;
    }

    public float mass(float partialTick) {
        if (!tidal) return 0;
        float elapsed = Math.max(0, Math.min(5, worldObj.getTotalWorldTime() - clientSnapshotTick + partialTick));
        return Math.max(0, Math.min(1, (massTicks + (phase == Phase.RUNNING ? (highMass ? elapsed : -elapsed) : 0)) / 200));
    }

    public int massPercent() {
        return massTicks / 2;
    }

    public int transitionPercent() {
        return condensate ? priorityTicks : 100 - priorityTicks;
    }

    public String priorityName() {
        return condensate ? "Condensate" : "Power";
    }

    public boolean diagnosticActive() {
        return phase == Phase.RUNNING || phase == Phase.COOLING;
    }

    public String diagnosticTrend() {
        return trend > 0 ? "Rising" : trend < 0 ? "Falling" : "Steady";
    }

    public int diagnosticFlow(int fluid) {
        return fluid == 0 ? helium : dtr;
    }

    static int tidalTarget(int fluid, int mass, int priority) {
        return fluid == 0 ? 100 + (30 * mass + 100) / 200 + (30 * priority + 50) / 100
            : 80 - (20 * priority + 50) / 100;
    }

    public int diagnosticTarget(int fluid) {
        if (!tidal) return target();
        if (phase == Phase.COOLING) {
            int start = fluid == 0 ? cooldownCoolant : cooldownDtr;
            return start - (start - MIN_FLOW) * (phaseTicks / 40) / (COOLDOWN_TICKS / 40);
        }
        return tidalTarget(fluid, massTicks, priorityTicks);
    }

    public int diagnosticDestination(int fluid) {
        if (!tidal) return target();
        return phase == Phase.COOLING ? MIN_FLOW : tidalTarget(fluid, highMass ? 200 : 0, condensate ? 100 : 0);
    }

    static float nextInstability(float current, int helium, int dtr, int target) {
        return nextInstability(current, helium, dtr, target, target);
    }

    static float nextInstability(float current, int coolant, int dtr, int coolantTarget, int dtrTarget) {
        int deviation = Math.max(Math.abs(coolant - coolantTarget) - coolantTarget / 10,
            Math.abs(dtr - dtrTarget) - dtrTarget / 10);
        if (deviation <= 0) return Math.max(0, current - 1.5F);
        return Math.min(COLLAPSE, current + Math.min(1, deviation / 30.0F));
    }

    private int target() {
        if (phase != Phase.COOLING) return RUNNING_FLOW;
        return RUNNING_FLOW - (RUNNING_FLOW - MIN_FLOW) * (phaseTicks / 40) / (COOLDOWN_TICKS / 40);
    }

    public void uiAction(int id) {
        if (worldObj == null || worldObj.isRemote) return;
        switch (id) {
            case 0 -> {
                if (phase != Phase.OFF || !checkStructure()
                    || nextInstability(0, helium, dtr, diagnosticTarget(0), diagnosticTarget(1)) != 0) return;
                phase = Phase.RUNNING;
                phaseTicks = 0;
            }
            case 1 -> {
                if (phase != Phase.RUNNING) return;
                startCooldown();
            }
            case 2, 3 -> helium = adjustFlow(helium, id == 3);
            case 4, 5 -> dtr = adjustFlow(dtr, id == 5);
            case 6 -> {
                collapseDemo();
                return;
            }
            case 7 -> {
                resetDemo();
                return;
            }
            case 8, 9 -> {
                if (!tidal || phase != Phase.RUNNING) return;
                if (id == 8) highMass = !highMass;
                else condensate = !condensate;
            }
            default -> {
                return;
            }
        }
        sync();
    }

    private static int adjustFlow(int flow, boolean increase) {
        return Math.max(0, Math.min(200, flow + (increase ? 10 : -10)));
    }

    private boolean checkStructure() {
        formed = StellarDemoCommand.matches(worldObj, xCoord, yCoord, zCoord, tidal);
        return formed;
    }

    private void startCooldown() {
        cooldownCoolant = diagnosticTarget(0);
        cooldownDtr = diagnosticTarget(1);
        phase = Phase.COOLING;
        phaseTicks = 0;
    }

    boolean resetDemo() {
        if (!checkStructure()) return false;
        helium = RUNNING_FLOW;
        dtr = tidal ? 80 : RUNNING_FLOW;
        highMass = condensate = false;
        massTicks = priorityTicks = trend = 0;
        instability = 0;
        phase = Phase.RUNNING;
        phaseTicks = 0;
        sync();
        return true;
    }

    boolean collapseDemo() {
        if (phase != Phase.RUNNING && phase != Phase.COOLING) return false;
        beginCollapse();
        return true;
    }

    private void beginCollapse() {
        instability = COLLAPSE;
        phase = Phase.COLLAPSED;
        phaseTicks = 0;
        worldObj.playSoundEffect(xCoord + 0.5, yCoord + (tidal ? 6.5 : 3.2), zCoord + (tidal ? -12.5 : 0.5),
            "random.explode", 0.65F, 0.65F);
        sync();
    }

    public String phaseName() {
        if (phase == Phase.COLLAPSED) return phaseTicks < GROWTH_TICKS ? "Collapsing" : "Black hole";
        if (instability >= CRITICAL) return phase.name() + " / CRITICAL";
        return phase.name();
    }

    public boolean isFormed() {
        return formed;
    }

    public int targetFlow() {
        return target();
    }

    public int heliumFlow() {
        return helium;
    }

    public int dtrFlow() {
        return dtr;
    }

    public int instabilityPercent() {
        return Math.round(100 * instability / COLLAPSE);
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        if (worldObj.getTotalWorldTime() % 20 == 0) {
            boolean wasFormed = formed;
            if (!checkStructure() && phase == Phase.RUNNING) startCooldown();
            if (wasFormed != formed) sync();
        }
        if (phase == Phase.OFF) return;
        if (phase == Phase.COLLAPSED) {
            if (phaseTicks < GROWTH_TICKS && ++phaseTicks % 5 == 0) sync();
            return;
        }

        if (phase == Phase.COOLING && phaseTicks < COOLDOWN_TICKS) phaseTicks++;
        if (tidal && phase == Phase.RUNNING) {
            massTicks = Math.max(0, Math.min(200, massTicks + (highMass ? 1 : -1)));
            priorityTicks = Math.max(0, Math.min(100, priorityTicks + (condensate ? 1 : -1)));
        }
        float previous = instability;
        instability = nextInstability(instability, helium, dtr, diagnosticTarget(0), diagnosticTarget(1));
        trend = Float.compare(instability, previous);
        if (instability >= COLLAPSE) {
            beginCollapse();
        } else if (phase == Phase.COOLING && phaseTicks == COOLDOWN_TICKS && instability == 0) {
            phase = Phase.OFF;
            phaseTicks = 0;
            sync();
        } else if (worldObj.getTotalWorldTime() % 5 == 0) {
            sync();
        }
    }

    private void sync() {
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
        if (tidal) BlockStellarDiagnostics.refresh(this);
    }

    boolean visible() {
        return phase != Phase.OFF;
    }

    float instability() {
        return instability / COLLAPSE;
    }

    float collapse(float partialTick) {
        if (phase != Phase.COLLAPSED) return 0;
        float elapsed = Math.max(0, Math.min(5, worldObj.getTotalWorldTime() - clientSnapshotTick + partialTick));
        return Math.min(1, (phaseTicks + 1F + elapsed) / GROWTH_TICKS);
    }

    @Override
    public AxisAlignedBB getRenderBoundingBox() {
        if (tidal) return AxisAlignedBB.getBoundingBox(xCoord - 16, yCoord - 2, zCoord - 29,
            xCoord + 17, yCoord + 21, zCoord + 4);
        return AxisAlignedBB.getBoundingBox(xCoord - 4, yCoord - 2, zCoord - 4, xCoord + 5, yCoord + 7, zCoord + 5);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("phase", phase.ordinal());
        tag.setInteger("helium", helium);
        tag.setInteger("dtr", dtr);
        tag.setInteger("phaseTicks", phaseTicks);
        tag.setFloat("instability", instability);
        tag.setBoolean("formed", formed);
        tag.setBoolean("tidal", tidal);
        tag.setBoolean("highMass", highMass);
        tag.setBoolean("condensate", condensate);
        tag.setInteger("massTicks", massTicks);
        tag.setInteger("priorityTicks", priorityTicks);
        tag.setInteger("trend", trend);
        tag.setInteger("cooldownCoolant", cooldownCoolant);
        tag.setInteger("cooldownDtr", cooldownDtr);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        int ordinal = tag.getInteger("phase");
        phase = ordinal >= 0 && ordinal < Phase.values().length ? Phase.values()[ordinal] : Phase.OFF;
        helium = tag.getInteger("helium");
        dtr = tag.getInteger("dtr");
        phaseTicks = tag.getInteger("phaseTicks");
        instability = tag.getFloat("instability");
        formed = tag.getBoolean("formed");
        tidal = tag.getBoolean("tidal");
        highMass = tag.getBoolean("highMass");
        condensate = tag.getBoolean("condensate");
        massTicks = tag.getInteger("massTicks");
        priorityTicks = tag.getInteger("priorityTicks");
        trend = tag.getInteger("trend");
        cooldownCoolant = tag.getInteger("cooldownCoolant");
        cooldownDtr = tag.getInteger("cooldownDtr");
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager network, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
        clientSnapshotTick = worldObj.getTotalWorldTime();
    }
}
