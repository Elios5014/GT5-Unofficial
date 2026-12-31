package tectech.thing.metaTileEntity.multi.stellar;

import net.minecraft.nbt.NBTTagCompound;

/** The state of a lit Tier 1.5 star, updated once per second. The reactor moves the fluids and the mass. */
public final class DwarfStar {

    static final StellarTier TIER = StellarTier.DWARF;
    /** In mB of each molten anchor material, for one cycle. A full star runs a cycle in 10 seconds. */
    static final int CORE = 16;
    private static final int CYCLE_SECONDS = 10;
    private static final double FLOW_SMOOTHING = 0.2;
    /** Times the target. The star swallows far more than it needs, so that no excess waits in the hatches. */
    static final double MAX_INTAKE = 20;
    /** Before a lost star can be lit again. */
    static final int COOLDOWN_SECONDS = 300;

    public enum State {
        OUT,
        LIT,
        /** A core is missing: it stays at its lowest mass and produces nothing. */
        HOLDING,
        /** It goes back to its lowest mass, and out once it is stable. */
        STOPPING
    }

    public State state = State.OUT;
    public int cooldown;
    /** Percents, set by the player. */
    private int load = 50, heatSetting;
    /** What the star really has. They follow the settings and jobs slowly, so that automation can react. */
    public double heat, use, fusion, coolant, dtr;
    public double coolantTarget, dtrTarget, instability;
    private double cycle;

    public boolean isLit() {
        return state != State.OUT;
    }

    boolean produces() {
        return state == State.LIT;
    }

    /** It starts on its targets, which leaves a few seconds for the flows to arrive. */
    void ignite() {
        state = State.LIT;
        heat = use = fusion = instability = cycle = 0;
        coolant = coolantTarget = TIER.coolantTarget(1, 0, 0, 0, 0, 0);
        dtr = dtrTarget = TIER.dtrTarget(1, 0, 0, 0, 0, 0);
    }

    public int getLoad() {
        return load;
    }

    public void setLoad(int percent) {
        load = clamp(percent);
    }

    public int getHeatSetting() {
        return heatSetting;
    }

    public void setHeatSetting(int percent) {
        heatSetting = clamp(percent);
    }

    private static int clamp(int percent) {
        return Math.max(0, Math.min(100, percent));
    }

    void goOut(boolean lost) {
        state = State.OUT;
        instability = coolant = coolantTarget = dtr = dtrTarget = 0;
        if (lost) cooldown = COOLDOWN_SECONDS;
    }

    double targetMass() {
        return state == State.LIT ? Math.max(1, TIER.maxMass * load / 100) : 1;
    }

    /** True when the star needs a new core from each anchor. */
    boolean advanceCycle(double mass) {
        cycle += mass / TIER.maxMass / CYCLE_SECONDS;
        return cycle >= 1;
    }

    void feed(boolean cores) {
        if (cores) cycle = 0;
        if (state != State.STOPPING) state = cores ? State.LIT : State.HOLDING;
    }

    /**
     * One second.
     *
     * @param fusionUse   how much of their maximum the fusion recipes use
     * @param coolantFlow in mB/t, like {@code dtrFlow}
     */
    void update(long seed, long time, double mass, double fusionUse, double coolantFlow, double dtrFlow) {
        heat = approach(heat, produces() ? heatSetting / 100D : 0, 0.02);
        use = approach(use, produces() ? 1 : 0, 0.05);
        fusion = approach(fusion, fusionUse, 0.05);
        // An average over a few seconds, for supplies that turn on and off
        coolant += (Math.min(coolantFlow, 2 * coolantTarget) - coolant) * FLOW_SMOOTHING;
        dtr += (Math.min(dtrFlow, 2 * dtrTarget) - dtr) * FLOW_SMOOTHING;
        coolantTarget = TIER.coolantTarget(mass, use, fusion, heat, 0, StellarTier.drift(seed, time, heat));
        dtrTarget = TIER.dtrTarget(mass, use, 0, heat, 0, StellarTier.drift(~seed, time, heat));
        for (int tick = 0; tick < 20; tick++) {
            instability = StellarTier.nextInstability(instability, coolant, coolantTarget, dtr, dtrTarget, window());
        }
    }

    private static double approach(double value, double target, double step) {
        return value < target ? Math.min(target, value + step) : Math.max(target, value - step);
    }

    public double window() {
        return TIER.safeWindow(heat, 0);
    }

    private double flowError() {
        return StellarTier.flowError(coolant, coolantTarget, dtr, dtrTarget);
    }

    /** From 120% with both flows on their targets to 70% at the edge of the safe window. */
    double efficiency() {
        return 0.7 + 0.5 * Math.max(0, 1 - flowError() / window());
    }

    /** An unstable star slows down to a quarter of its speed. */
    double speedBonus() {
        return (flowError() > window() ? 1 : TIER.speedBonus(heat)) * (1 - 0.75 * instability);
    }

    /** Before the star is lost with its current flows, or 0 while its instability does not rise. */
    int secondsLeft() {
        double excess = flowError() - window();
        if (!isLit() || excess <= 1e-9 || instability == 0) return 0;
        double ticks = (1 - instability) * StellarTier.COLLAPSE_TICKS / Math.min(1, excess / 0.3);
        return Math.max(1, (int) Math.ceil(ticks / 20));
    }

    /** What a sensor reads, from 0 to 100. Flows warn halfway to the edge of the safe window. */
    float read(MTEStellarSensor.Reading reading) {
        if (!isLit()) return 0;
        double margin = window() / 2;
        return switch (reading) {
            case INSTABILITY -> (float) (100 * instability);
            case COOLANT_LOW -> coolant < coolantTarget * (1 - margin) ? 100 : 0;
            case COOLANT_HIGH -> coolant > coolantTarget * (1 + margin) ? 100 : 0;
            case DTR_LOW -> dtr < dtrTarget * (1 - margin) ? 100 : 0;
            case DTR_HIGH -> dtr > dtrTarget * (1 + margin) ? 100 : 0;
            case CORE_MISSING -> state == State.HOLDING ? 100 : 0;
        };
    }

    NBTTagCompound save() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("state", state.ordinal());
        tag.setInteger("cooldown", cooldown);
        tag.setInteger("load", load);
        tag.setInteger("heatSetting", heatSetting);
        tag.setDouble("heat", heat);
        tag.setDouble("use", use);
        tag.setDouble("fusion", fusion);
        tag.setDouble("coolant", coolant);
        tag.setDouble("dtr", dtr);
        tag.setDouble("coolantTarget", coolantTarget);
        tag.setDouble("dtrTarget", dtrTarget);
        tag.setDouble("instability", instability);
        tag.setDouble("cycle", cycle);
        return tag;
    }

    void load(NBTTagCompound tag) {
        if (tag.hasNoTags()) return;
        state = State.values()[tag.getInteger("state")];
        cooldown = tag.getInteger("cooldown");
        load = tag.getInteger("load");
        heatSetting = tag.getInteger("heatSetting");
        heat = tag.getDouble("heat");
        use = tag.getDouble("use");
        fusion = tag.getDouble("fusion");
        coolant = tag.getDouble("coolant");
        dtr = tag.getDouble("dtr");
        coolantTarget = tag.getDouble("coolantTarget");
        dtrTarget = tag.getDouble("dtrTarget");
        instability = tag.getDouble("instability");
        cycle = tag.getDouble("cycle");
    }
}
