package tectech.thing.metaTileEntity.multi.stellar;

/**
 * Where the modules are between take-off and landing. Server and clients derive everything from two timestamps, so
 * nothing has to be synchronised while the modules fly.
 */
public final class StellarFlight {

    /** Ticks needed to take off, and to land. */
    public static final int DURATION = 200;
    public static final long NOT_LANDING = -1;

    private static final double ORBIT_TICKS = 2400;
    private static final double SPEED = 2 * Math.PI / ORBIT_TICKS;

    /** In blocks, from the star to the middle of a module in orbit. */
    public static final float ORBIT_RADIUS = 42.5F;
    /**
     * Each module has a tilted orbit of its own, in radians: how steep it is, and how far along it the module is when
     * it
     * leaves its dock.
     */
    private static final double[] TILTS = { 0.47, 0.37, 0.44, 0.3 }, STARTS = { 0.35, 4.36, 2.27, 5.24 };
    /** The orbits are centered a bit above the star, so that they only dip a little over the docks. */
    private static final double RISE = Math.toRadians(7);
    /** How far a module runs ahead when its core is {@link #WORST_ERROR} over what the job wants. */
    private static final double MAX_LEAD = Math.toRadians(30);
    /** In points of the mix. No bonus is left there. */
    static final int WORST_ERROR = 20;

    private StellarFlight() {}

    /** Angle of a module above the star, in radians. */
    public static float latitude(int module, double orbit) {
        return (float) (RISE + TILTS[module] * Math.sin(orbit + STARTS[module]));
    }

    /** In radians along the orbit, negative when the module lags because the star lacks its core. */
    public static float lead(float error) {
        return (float) (MAX_LEAD * error / WORST_ERROR);
    }

    /** 0 when a module rests in its dock, 1 when it is in orbit. */
    public static float lift(double time, long launch, long landing) {
        return (float) smooth(airborne(time, launch, landing) / 0.6);
    }

    /** The part of the way up that a module has done. It leaves the dock straight up. */
    public static float climb(float lift) {
        return (float) smooth(lift / 0.7);
    }

    /** The part of the way towards the star that a module has done, once it is clear of its dock. */
    public static float approach(float lift) {
        return (float) smooth((lift - 0.6) / 0.4);
    }

    /** Brightness of the star, the ring and the grid: they light up last and fade first. */
    public static float power(double time, long launch, long landing) {
        return (float) smooth((airborne(time, launch, landing) - 0.5) / 0.5);
    }

    /** Angle travelled along the orbit, in radians. It is 0 whenever a module enters or leaves its dock. */
    public static float orbit(double time, long launch, long landing) {
        if (landing == NOT_LANDING) return (float) (travelled(time - launch) % (2 * Math.PI));
        // Go back the short way, and be above the dock before descending
        double angle = Math.IEEEremainder(travelled(landing - launch), 2 * Math.PI);
        return (float) (angle * smooth((airborne(time, launch, landing) - 0.6) / 0.4));
    }

    private static double airborne(double time, long launch, long landing) {
        double progress = landing == NOT_LANDING ? time - launch : landing + DURATION - time;
        return clamp(progress / DURATION);
    }

    private static double travelled(double elapsed) {
        double moving = Math.max(0, elapsed - 0.6 * DURATION);
        // Accelerate over one DURATION, then keep the speed
        return SPEED * (moving < DURATION ? moving * moving / (2 * DURATION) : moving - DURATION / 2.0);
    }

    private static double smooth(double value) {
        double t = clamp(value);
        return t * t * (3 - 2 * t);
    }

    private static double clamp(double value) {
        return Math.max(0, Math.min(1, value));
    }
}
