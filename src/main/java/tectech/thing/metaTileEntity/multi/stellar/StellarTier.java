package tectech.thing.metaTileEntity.multi.stellar;

/**
 * The physics of the star. All tiers follow the same laws, and only their limits differ. Loads, tunings and fractions
 * go from 0 to 1, masses are in solar masses, temperatures in megakelvins, pressures in petapascals and flows in mB/t.
 */
public enum StellarTier {

    /** Lit with external EU: it exports nothing, and is never lost. The player only runs its temperature. */
    FUSION(1, 200, 25, 1, 1_200, 1, 1),
    /** Too light to become a singularity. Its safe window widens with its Universium, see {@link DwarfStar}. */
    DWARF(10, 600, 25, 8, 2_400, 0.1, 0.3),
    /** Heavy enough to leave a black hole behind. Less forgiving, but it follows the same rules. */
    STAR(27, 3_500, 2_500, 64, 6_000, 0.05, 0.15);

    /** Ticks for a star in the worst conditions to go from stable to lost. */
    public static final int COLLAPSE_TICKS = 800;
    public static final double CRITICAL_INSTABILITY = 0.7;

    private static final double EU_PER_CUBIC_MASS = 1e12;
    static final double SUN_TEMPERATURE = 15;
    private static final double SUN_PRESSURE = 25;
    /** EU that the Tier I star can hold. */
    public static final double ENERGY_CAPACITY = 2.5e13;
    private static final double RADIUS = 4.3;
    private static final double COOLANT_PER_MASS = 10, DTR_PER_MASS = 30;
    /** Part of the maximum temperature. */
    public static final double OVERHEATING = 0.8;
    /** Startup EU of the easiest fusion recipes, which run at the temperature of the sun. */
    private static final double COLDEST_STARTUP = 4e7;

    public final double maxMass, maxTemperature, maxPressure, maxBonus;
    /** Ticks to go from no mass to the maximum. */
    public final int growthTicks;
    private final double window, tunedWindow;

    StellarTier(double maxMass, double maxTemperature, double maxPressure, double maxBonus, int growthTicks,
        double window, double tunedWindow) {
        this.maxMass = maxMass;
        this.maxTemperature = maxTemperature;
        this.maxPressure = maxPressure;
        this.maxBonus = maxBonus;
        this.growthTicks = growthTicks;
        this.window = window;
        this.tunedWindow = tunedWindow;
    }

    /** The mass moves towards the target at a constant speed. */
    public double mass(double from, double target, double elapsedTicks) {
        double step = maxMass * Math.max(0, elapsedTicks) / growthTicks;
        return from < target ? Math.min(target, from + step) : Math.max(target, from - step);
    }

    /** EU/t of a star that exports everything. Output grows with the cube of the mass, as for real stars. */
    public double output(double mass) {
        return this == FUSION ? 0 : EU_PER_CUBIC_MASS * mass * mass * mass;
    }

    /** In blocks. */
    public static double radius(double mass) {
        return RADIUS * Math.pow(mass, 0.4);
    }

    public double temperature(double heatTuning) {
        return SUN_TEMPERATURE * Math.pow(maxTemperature / SUN_TEMPERATURE, heatTuning);
    }

    /** Temperature needed by a fusion recipe, from 15 MK for the easiest ones to 150 MK for 6 billion EU. */
    public static double fusionTemperature(long startupEU) {
        return startupEU <= 0 ? 0 : Math.min(150, SUN_TEMPERATURE * Math.pow(startupEU / COLDEST_STARTUP, 0.46));
    }

    /**
     * One second of the Tier I core. Burning fuel heats it and only coolant can cool it. It settles within a minute, at
     * a temperature that is proportional to the mass and inverse to the coolant.
     *
     * @param anchors each one holds more fuel, which heats the core by 50% more
     * @param burning whether a recipe is running
     * @param coolant in mB/t of SpaceTime
     * @param drift   see {@link #drift}
     */
    public static double nextFusionTemperature(double temperature, int anchors, double mass, boolean burning,
        double coolant, double drift) {
        double heating = burning ? 3 * mass * (1 + 0.5 * anchors) * (1 + drift) : -0.01 * temperature;
        return temperature + heating - temperature * 0.0004 * coolant;
    }

    /**
     * Tier I: a core hotter than the recipe needs is up to 2x faster, and 1x more for each anchor. A colder one keeps
     * 75% of the speed. Above 80% of its maximum temperature it overheats, and gets down to a quarter of its speed.
     */
    public static double fusionSpeed(double temperature, double recipeTemperature, int anchors) {
        double needed = Math.max(SUN_TEMPERATURE, recipeTemperature);
        double heat = temperature / fusionMaxTemperature(anchors);
        double overheating = Math.max(0, Math.min(1, (heat - OVERHEATING) / (1 - OVERHEATING)));
        return Math.max(0.75, Math.min(2 + anchors, Math.sqrt(temperature / needed))) * (1 - 0.75 * overheating);
    }

    /** The core collapses when it stays at this temperature. */
    public static double fusionMaxTemperature(int anchors) {
        return FUSION.maxTemperature + 100 * anchors;
    }

    /**
     * Tier I yield, for the outputs as well as the EU: 120% for a cold core, 100% at 63% of its maximum temperature and
     * 70% at the limit.
     */
    public static double fusionEfficiency(double heat) {
        double limited = Math.min(1, heat);
        return 1.2 - 0.5 * limited * limited;
    }

    /**
     * The highest yield that the star can pay.
     *
     * @param energy what it holds for each EU of the craft, see {@link #storedEnergy}
     */
    public static double affordableEfficiency(double energy) {
        return (energy + Math.sqrt(energy * energy + 4)) / 2;
    }

    /**
     * What the star keeps of a craft that is worth 1 EU, negative when it gives. A yield under 100% costs 1 / yield EU
     * and only gives a part of the outputs: the star keeps both losses as energy. A higher yield takes them from it.
     */
    public static double storedEnergy(double efficiency) {
        return 1 / efficiency - efficiency;
    }

    public double pressure(double pressureTuning) {
        return SUN_PRESSURE * Math.pow(maxPressure / SUN_PRESSURE, pressureTuning);
    }

    /** Craft speed bonus. Heat drives fusion, and pressure drives metalworking. */
    public double speedBonus(double tuning) {
        return Math.pow(maxBonus, tuning);
    }

    /**
     * Part of the star's output that reaches a craft module, from 50% to 100%. It rewards flows held close to their
     * targets, and a star tuned only for the module at work.
     *
     * @param flowError    see {@link #flowError}
     * @param unusedTuning pressure for a fusion module, heat for a metalworking module
     */
    public static double moduleEfficiency(double flowError, double window, double unusedTuning) {
        return 0.5 + 0.5 * Math.max(0, 1 - flowError / window) * (1 - 0.5 * unusedTuning);
    }

    /** How far a flow may be from its target, as a fraction of the target. */
    public double safeWindow(double heatTuning, double pressureTuning) {
        return window + (tunedWindow - window) * Math.max(heatTuning, pressureTuning);
    }

    /**
     * @param use    how much of the output is exported or given to a job. An idle star heats up
     * @param fusion how much of their maximum the fusion modules use
     * @param drift  see {@link #drift}
     */
    public double coolantTarget(double mass, double use, double fusion, double heatTuning, double pressureTuning,
        double drift) {
        return COOLANT_PER_MASS * mass
            * (1 + 0.4 * (1 - use) + 0.5 * fusion)
            * (1 + heatTuning + 0.5 * pressureTuning)
            * (1 + drift);
    }

    /** @param metalworking how much of their maximum the metalworking modules use */
    public double dtrTarget(double mass, double use, double metalworking, double heatTuning, double pressureTuning,
        double drift) {
        return DTR_PER_MASS * mass
            * (1 + 0.4 * use + 0.5 * metalworking)
            * (1 + 0.5 * heatTuning + pressureTuning)
            * (1 + drift);
    }

    /** Pseudo-random pattern of one star, up to 10%, or 20% when fully tuned. Each flow needs its own seed. */
    public static double drift(long seed, long tick, double tuning) {
        double sum = 0;
        int[] periods = { 6_100, 2_700, 1_130 };
        for (int i = 0; i < periods.length; i++) {
            double phase = ((seed >>> (i * 16)) & 0xFFFF) / 65536.0;
            sum += Math.sin(2 * Math.PI * ((double) (tick % periods[i]) / periods[i] + phase));
        }
        return 0.1 * (1 + tuning) * sum / periods.length;
    }

    /** One tick of instability. Only the flow with the largest error counts, and none makes up for the other. */
    public static double nextInstability(double current, double coolant, double coolantTarget, double dtr,
        double dtrTarget, double window) {
        double excess = flowError(coolant, coolantTarget, dtr, dtrTarget) - window;
        double change = excess <= 1e-9 ? -1.5 : Math.min(1, excess / 0.3);
        return Math.max(0, Math.min(1, current + change / COLLAPSE_TICKS));
    }

    /** Error of the worst flow, as a fraction of its target. */
    public static double flowError(double coolant, double coolantTarget, double dtr, double dtrTarget) {
        return Math.max(error(coolant, coolantTarget), error(dtr, dtrTarget));
    }

    private static double error(double flow, double target) {
        return target <= 0 ? 0 : Math.abs(flow / target - 1);
    }
}
