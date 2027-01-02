package tectech.thing.metaTileEntity.multi.stellar;

import java.util.Arrays;

import net.minecraft.nbt.NBTTagCompound;

/**
 * The state of a lit star, updated once per second: a dwarf star of Tier 1.5, or the full star of Tier II. The reactor
 * moves the fluids and the mass.
 */
public final class DwarfStar {

    /** In mB of all three molten anchor materials, for one cycle. A full star runs a cycle in 10 seconds. */
    static final int CYCLE_MB = 48;
    /** Strange Matter of a cycle of the full star, in mB. It is not a part of the mix. */
    static final int STRANGE_MB = 16;
    /** Indexes of the mix. */
    public static final int WHITE = 0, BLACK = 1, UNIVERSIUM = 2;
    private static final double MIN_SHARE = 0.2, MAX_SHARE = 0.6;
    /** Part of the star that each cycle renews. */
    private static final double RENEWAL = 0.05;
    private static final int CYCLE_SECONDS = 10;
    /** In cycles. Strange Matter may come a little late. */
    private static final double STARVED = 1.5;
    /** Per second. A heavy star reacts slowly, so that switched supplies can hold its smaller window. */
    private static final double FLOW_SMOOTHING = 0.2, HEAVY_FLOW_SMOOTHING = 0.06;
    /** Per second. Pumps and buses rarely deliver every second. */
    private static final double SUPPLY_SMOOTHING = 0.02;
    /** Part of the flow that is enough, so that a supply every ten seconds holds a full star. */
    private static final double ENOUGH = 0.9;
    /** For a star at its lowest mass and without cores to get from stable to lost. */
    private static final int STARVING_SECONDS = 600;
    /** In mB/s, for all cores. Less tells nothing about the mix. */
    private static final double MIN_SUPPLY = 0.01;
    /** Times the target. The star swallows far more than it needs, so that no excess waits in the hatches. */
    static final double MAX_INTAKE = 20;
    /** The alarm of the control room starts this long before the loss, at the current pace. */
    private static final int ALARM_SECONDS = 120;
    /** Two bursts of a regulator that works every 100 ticks. */
    private static final int ARRIVAL_SECONDS = 10;
    /** Before a lost star can be lit again. */
    static final int COOLDOWN_SECONDS = 300;
    /** In mB, at the highest output of the full star. */
    static final double HORIZON_PER_TICK = 2;

    public enum State {
        OUT,
        LIT,
        /** A core is missing: it shrinks to its lowest mass, produces nothing, and then slowly gets unstable. */
        HOLDING,
        /** It goes back to its lowest mass, and out once it is stable. */
        STOPPING
    }

    public State state = State.OUT;
    private StellarTier tier = StellarTier.DWARF;
    public int cooldown;
    /** A percentage, set by the player. */
    private int load = 50;
    /** Shares of the three cores in the star, see {@link #WHITE}. */
    public final double[] mix = { 1D / 3, 1D / 3, 1D / 3 };
    /** What arrives for each core, in mB/s, and the mix that it makes. */
    public final double[] flows = new double[3], offered = { 1D / 3, 1D / 3, 1D / 3 };
    /** What the star really has. They follow the mix and jobs slowly, so that automation can react. */
    public double heat, density, use, fusion, metalworking, coolant, dtr;
    public double coolantTarget, dtrTarget, instability;
    /** What really arrived for each core in the last seconds, in mB. Players see it at once, unlike {@link #flows}. */
    private final double[][] arrivals = new double[ARRIVAL_SECONDS][3];
    private int arrivalIndex;
    private double cycle;
    /** Without cores, and too small to shrink any more. */
    private boolean starving;

    /** Of the star that burns, or of the last one. */
    public StellarTier tier() {
        return tier;
    }

    public boolean isLit() {
        return state != State.OUT;
    }

    /** False when it is out, or on its way. */
    public boolean isKeptOn() {
        return state == State.LIT || state == State.HOLDING;
    }

    boolean produces() {
        return state == State.LIT;
    }

    /** It starts on its targets, which leaves a little time for the flows to arrive. */
    void ignite(StellarTier tier) {
        this.tier = tier;
        state = State.LIT;
        heat = density = use = fusion = metalworking = instability = cycle = 0;
        Arrays.fill(mix, 1D / 3);
        for (int i = 0; i < flows.length; i++) flows[i] = offered[i] * CYCLE_MB / CYCLE_SECONDS;
        for (double[] second : arrivals) Arrays.fill(second, 0);
        coolant = coolantTarget = tier.coolantTarget(1, 0, 0, 0, 0, 0);
        dtr = dtrTarget = tier.dtrTarget(1, 0, 0, 0, 0, 0);
    }

    public int getLoad() {
        return load;
    }

    public void setLoad(int percent) {
        load = clamp(percent);
    }

    private static int clamp(int percent) {
        return Math.max(0, Math.min(100, percent));
    }

    /** 0 up to {@code from}, 1 from {@code to}, and linear in between. */
    private static double ramp(double value, double from, double to) {
        return Math.max(0, Math.min(1, (value - from) / (to - from)));
    }

    /**
     * One second of supply, which sets the mix of the next cycles and the mass that the star can keep.
     *
     * @param arrived in mB, for each core
     */
    void supply(double[] arrived) {
        System.arraycopy(arrived, 0, arrivals[arrivalIndex], 0, arrived.length);
        arrivalIndex = (arrivalIndex + 1) % ARRIVAL_SECONDS;
        double total = 0;
        for (int i = 0; i < flows.length; i++) {
            total += flows[i] += SUPPLY_SMOOTHING * (arrived[i] - flows[i]);
        }
        // The last mix stays when nothing arrives
        if (total > MIN_SUPPLY) System.arraycopy(offeredMix(flows), 0, offered, 0, offered.length);
        if (state != State.STOPPING) state = litState();
    }

    /** The average of the last seconds for one core, in mB/s. */
    public double arrival(int core) {
        double total = 0;
        for (double[] second : arrivals) total += second[core];
        return total / ARRIVAL_SECONDS;
    }

    /** What to send of one core for a mix and the load, in mB/s. */
    double wantedFlow(double share) {
        return share * burnRate(wantedMass());
    }

    /** The mix for a job that wants this share of White Dwarf or Black Dwarf. */
    static double[] mixFor(int core, double share) {
        if (core == WHITE) return new double[] { share, (1 - share) / 2, (1 - share) / 2 };
        return new double[] { MIN_SHARE, share, 1 - MIN_SHARE - share };
    }

    private State litState() {
        return fuel() * tier.maxMass < 1 ? State.HOLDING : State.LIT;
    }

    /** Whether enough of a core arrives for the load. */
    boolean isFed(int core) {
        return flows[core] >= ENOUGH * offered[core] * burnRate(wantedMass());
    }

    private double wantedMass() {
        return Math.max(1, tier.maxMass * load / 100D);
    }

    /** The part of a full star that its cores can feed. The scarcest one sets it. */
    private double fuel() {
        if (cycle >= STARVED) return 0;
        double fuel = 1;
        for (int i = 0; i < flows.length; i++) {
            fuel = Math.min(fuel, flows[i] / (ENOUGH * offered[i] * CYCLE_MB / CYCLE_SECONDS));
        }
        return fuel;
    }

    /** The shares of the flows, where each core gets 20% to 60%. */
    static double[] offeredMix(double[] flows) {
        double[] shares = new double[flows.length];
        double total = 0;
        for (double flow : flows) total += flow;
        for (int i = 0; i < flows.length; i++) shares[i] = flows[i] / total;
        // Move all shares by the same amount until the clamped ones add up to 1
        double low = -1, high = 1;
        for (int step = 0; step < 50; step++) {
            double shift = (low + high) / 2, sum = 0;
            for (double share : shares) sum += Math.max(MIN_SHARE, Math.min(MAX_SHARE, share + shift));
            if (sum > 1) high = shift;
            else low = shift;
        }
        for (int i = 0; i < shares.length; i++) {
            shares[i] = Math.max(MIN_SHARE, Math.min(MAX_SHARE, shares[i] + low));
        }
        return shares;
    }

    /** What a new star takes of each core, in whole mB. */
    int[] cycleParts() {
        int white = (int) Math.round(CYCLE_MB * offered[WHITE]);
        int black = (int) Math.round(CYCLE_MB * (offered[WHITE] + offered[BLACK])) - white;
        return new int[] { white, black, CYCLE_MB - white - black };
    }

    /** What a star of this mass needs of the three cores together, in mB/s. */
    double burnRate(double mass) {
        return CYCLE_MB * mass / tier.maxMass / CYCLE_SECONDS;
    }

    /** What it takes of each core at most, in mB/s: twice what all three must bring, so that a full hatch lasts. */
    int maxIntake() {
        return (int) Math.ceil(2 * burnRate(wantedMass()));
    }

    /** The White Dwarf share that suits a recipe, from 25% at 40 million EU of startup to 55% at 6 billion EU. */
    public static double idealWhiteShare(long startupEU) {
        return 0.25 + 0.3 * ramp(Math.log(Math.max(1, startupEU)), Math.log(4e7), Math.log(6e9));
    }

    /** The best bonus of the tier on the ideal share, down to 1x at 20 points from it. */
    static double mixBonus(StellarTier tier, double share, double idealShare) {
        double distance = Math.abs(share - idealShare);
        return Math.max(1, Math.pow(tier.maxBonus, 1 - distance / 0.2));
    }

    /** Universium widens the safe window. */
    static double safeWindow(StellarTier tier, double universiumShare) {
        return tier.safeWindow(ramp(universiumShare, MIN_SHARE, MAX_SHARE));
    }

    byte[] mixPercents() {
        byte[] percents = new byte[mix.length];
        for (int i = 0; i < mix.length; i++) percents[i] = (byte) Math.round(100 * mix[i]);
        return percents;
    }

    void goOut(boolean lost) {
        state = State.OUT;
        instability = coolant = coolantTarget = dtr = dtrTarget = 0;
        if (lost) cooldown = tier == StellarTier.STAR ? 3 * COOLDOWN_SECONDS : COOLDOWN_SECONDS;
    }

    /** A star that waited for its cores still waits for them when it goes on. */
    void setStopping(boolean stopping) {
        state = stopping ? State.STOPPING : litState();
    }

    double targetMass() {
        if (state != State.LIT) return 1;
        // In steps, so that uneven supplies do not move it all the time
        double fed = Math.floor(50 * fuel() + 1e-9) / 50;
        return Math.max(1, tier.maxMass * Math.min(load / 100D, fed));
    }

    /** True when the star has burnt the cores of a cycle. The full star then needs Strange Matter. */
    boolean advanceCycle(double mass) {
        cycle += mass / tier.maxMass / CYCLE_SECONDS;
        return cycle >= 1;
    }

    /** @param burned whether the star got what it needed for the cycle */
    void feed(boolean burned) {
        if (burned) {
            // A late one catches up, but not for long
            cycle = Math.min(1, cycle - 1);
            for (int i = 0; i < mix.length; i++) mix[i] += RENEWAL * (offered[i] - mix[i]);
        }
    }

    /**
     * One second.
     *
     * @param fusionUse   how much of their maximum the fusion recipes use
     * @param metalUse    the same for the metalworking modules
     * @param coolantFlow in mB/t, like {@code dtrFlow}
     */
    void update(long seed, long time, double mass, double fusionUse, double metalUse, double coolantFlow,
        double dtrFlow) {
        heat = approach(heat, produces() ? ramp(mix[WHITE], MIN_SHARE, MAX_SHARE) : 0, 0.02);
        density = approach(density, produces() ? ramp(mix[BLACK], MIN_SHARE, MAX_SHARE) : 0, 0.02);
        use = approach(use, produces() ? 1 : 0, 0.05);
        fusion = approach(fusion, fusionUse, 0.05);
        metalworking = approach(metalworking, metalUse, 0.05);
        // An average over a few seconds, for supplies that turn on and off
        double smoothing = tier == StellarTier.STAR ? HEAVY_FLOW_SMOOTHING : FLOW_SMOOTHING;
        coolant += (Math.min(coolantFlow, 2 * coolantTarget) - coolant) * smoothing;
        dtr += (Math.min(dtrFlow, 2 * dtrTarget) - dtr) * smoothing;
        coolantTarget = tier.coolantTarget(mass, use, fusion, heat, density, StellarTier.drift(seed, time, heat));
        dtrTarget = tier.dtrTarget(mass, use, metalworking, heat, density, StellarTier.drift(~seed, time, heat));
        // While it grows an excess is only lost, so that supplies can be set once for its full mass
        if (mass < targetMass() - 0.01) {
            coolant = Math.min(coolant, coolantTarget);
            dtr = Math.min(dtr, dtrTarget);
        }
        double before = instability;
        for (int tick = 0; tick < 20; tick++) {
            instability = StellarTier.nextInstability(instability, coolant, coolantTarget, dtr, dtrTarget, window());
        }
        starving = state == State.HOLDING && mass <= 1;
        if (starving) instability = Math.min(1, Math.max(instability, before + 1D / STARVING_SECONDS));
    }

    /**
     * Coolant and DTR in mB/t once the star has grown to its load and has the mix that arrives.
     *
     * @param next   what a star that is not lit would be
     * @param wanted its mix
     */
    double[] settledFlows(StellarTier next, double[] wanted) {
        double[] shares = isLit() ? offered : wanted;
        double mass = isLit() ? targetMass() : Math.max(1, next.maxMass * load / 100D);
        double hot = ramp(shares[WHITE], MIN_SHARE, MAX_SHARE), dense = ramp(shares[BLACK], MIN_SHARE, MAX_SHARE);
        StellarTier settled = isLit() ? tier : next;
        return new double[] { settled.coolantTarget(mass, 1, fusion, hot, dense, 0),
            settled.dtrTarget(mass, 1, metalworking, hot, dense, 0) };
    }

    private static double approach(double value, double target, double step) {
        return value < target ? Math.min(target, value + step) : Math.max(target, value - step);
    }

    public double window() {
        return safeWindow(tier, mix[UNIVERSIUM]);
    }

    private double flowError() {
        return StellarTier.flowError(coolant, coolantTarget, dtr, dtrTarget);
    }

    /** From 120% with both flows on their targets to 70% at the edge of the safe window. */
    private double flowYield() {
        return 0.7 + 0.5 * Math.max(0, 1 - flowError() / window());
    }

    /** Black Dwarf lifts the best yield from 70% to 120%. It never goes under 70%. */
    double efficiency() {
        double best = 0.7 + 0.5 * ramp(mix[BLACK], MIN_SHARE, 0.5);
        return Math.max(0.7, flowYield() * best / 1.2);
    }

    /** Part of the outputs of the crafts. What is above 100% makes them faster instead. */
    double yield() {
        return Math.min(1, efficiency());
    }

    /** Times the speed of every craft. */
    double surplus() {
        return Math.max(1, efficiency());
    }

    /** Horizon Matter in mB/t. Universium raises it from 50% to 100%: the best star for it is not the one for EU. */
    double horizon(double mass) {
        double calm = 0.5 + 0.5 * ramp(mix[UNIVERSIUM], MIN_SHARE, 0.5);
        return HORIZON_PER_TICK * tier.output(mass) / tier.output(tier.maxMass) * Math.min(1, flowYield()) * calm;
    }

    /** EU/t that a star of this mass exports. Black Dwarf raises it from 60% to 100%. */
    double export(double mass) {
        double density = 0.6 + 0.4 * ramp(mix[BLACK], MIN_SHARE, 0.5);
        return Math.min(tier.output(tier.maxMass), tier.output(mass) * Math.min(1, flowYield()) * density);
    }

    /** An unstable star slows down to a quarter of its speed. */
    double speedBonus(long startupEU, double mass) {
        return bonus(mix[WHITE], idealWhiteShare(startupEU), mass);
    }

    /** Only the heaviest star gives the whole bonus, and the lightest one none. */
    double bonus(double share, double idealShare, double mass) {
        double bonus = flowError() > window() ? 1
            : Math.pow(mixBonus(tier, share, idealShare), ramp(mass, 1, tier.maxMass));
        return bonus * (1 - 0.75 * instability);
    }

    /** Before the star is lost with its current flows, or 0 while its instability does not rise. */
    int secondsLeft() {
        int seconds = secondsToLoss();
        return seconds <= ALARM_SECONDS ? seconds : 0;
    }

    private int secondsToLoss() {
        double excess = flowError() - window();
        if (!isLit() || instability == 0 || excess <= 1e-9 && !starving) return 0;
        double seconds = StellarTier.COLLAPSE_TICKS / 20D / Math.min(1, Math.max(0, excess) / 0.3);
        if (starving) seconds = Math.min(seconds, STARVING_SECONDS);
        return Math.max(1, (int) Math.ceil((1 - instability) * seconds));
    }

    /** In megakelvins. White Dwarf sets the ideal one, and the star gets hotter when it lacks coolant. */
    double temperature() {
        return tier.temperature(heat) * temperatureRatio();
    }

    /** 1 is ideal, up to 2 without coolant. */
    double temperatureRatio() {
        return coolant > coolantTarget / 2 ? coolantTarget / coolant : 2;
    }

    /** DTR confines the star. 1 is ideal. */
    public double pressureRatio() {
        return dtrTarget > 0 ? dtr / dtrTarget : 1;
    }

    /** What a sensor reads of a lit star. Flows warn halfway to the edge of the safe window. */
    double read(MTEStellarSensor.Reading reading) {
        double margin = window() / 2;
        return switch (reading) {
            case LIT -> 1;
            case CORE_MISSING -> state == State.HOLDING ? 1 : 0;
            case STOPPING -> state == State.STOPPING ? 1 : 0;
            case COOLANT_LOW -> error(coolant, coolantTarget) < -margin ? 1 : 0;
            case COOLANT_HIGH -> error(coolant, coolantTarget) > margin ? 1 : 0;
            case DTR_LOW -> error(dtr, dtrTarget) < -margin ? 1 : 0;
            case DTR_HIGH -> error(dtr, dtrTarget) > margin ? 1 : 0;
            case TEMPERATURE_RATIO -> 100 * temperatureRatio();
            case PRESSURE_RATIO -> 100 * pressureRatio();
            case INSTABILITY -> 100 * instability;
            case TIME_LEFT -> secondsToLoss() > 0 ? secondsToLoss() : MTEStellarSensor.NONE;
            case DENSITY -> 100 * density;
            case COOLANT_TARGET -> MTEStellarReactor.perSecond(coolantTarget);
            case COOLANT_ERROR -> 100 * error(coolant, coolantTarget);
            case DTR -> MTEStellarReactor.perSecond(dtr);
            case DTR_TARGET -> MTEStellarReactor.perSecond(dtrTarget);
            case DTR_ERROR -> 100 * error(dtr, dtrTarget);
            case WINDOW -> 100 * window();
            case WHITE -> 100 * mix[WHITE];
            case BLACK -> 100 * mix[BLACK];
            case UNIVERSIUM -> 100 * mix[UNIVERSIUM];
            case CYCLE -> 100 * Math.min(1, cycle);
            default -> MTEStellarSensor.NONE;
        };
    }

    /** From -1 without any flow, to 0 on the target. */
    private static double error(double flow, double target) {
        return target > 0 ? flow / target - 1 : 0;
    }

    NBTTagCompound save() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("state", state.ordinal());
        tag.setBoolean("full", tier == StellarTier.STAR);
        tag.setInteger("cooldown", cooldown);
        tag.setInteger("load", load);
        for (int i = 0; i < mix.length; i++) tag.setDouble("mix" + i, mix[i]);
        for (int i = 0; i < offered.length; i++) tag.setDouble("offered" + i, offered[i]);
        for (int i = 0; i < flows.length; i++) tag.setDouble("flow" + i, flows[i]);
        tag.setDouble("heat", heat);
        tag.setDouble("density", density);
        tag.setDouble("use", use);
        tag.setDouble("fusion", fusion);
        tag.setDouble("metalworking", metalworking);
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
        tier = tag.getBoolean("full") ? StellarTier.STAR : StellarTier.DWARF;
        cooldown = tag.getInteger("cooldown");
        load = tag.getInteger("load");
        if (tag.hasKey("mix0")) {
            for (int i = 0; i < mix.length; i++) mix[i] = tag.getDouble("mix" + i);
        }
        if (tag.hasKey("offered0")) {
            for (int i = 0; i < offered.length; i++) offered[i] = tag.getDouble("offered" + i);
            for (int i = 0; i < flows.length; i++) flows[i] = tag.getDouble("flow" + i);
        }
        heat = tag.getDouble("heat");
        density = tag.getDouble("density");
        use = tag.getDouble("use");
        fusion = tag.getDouble("fusion");
        metalworking = tag.getDouble("metalworking");
        coolant = tag.getDouble("coolant");
        dtr = tag.getDouble("dtr");
        coolantTarget = tag.getDouble("coolantTarget");
        dtrTarget = tag.getDouble("dtrTarget");
        instability = tag.getDouble("instability");
        cycle = tag.getDouble("cycle");
    }
}
