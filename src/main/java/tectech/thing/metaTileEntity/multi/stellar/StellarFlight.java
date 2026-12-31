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

    private StellarFlight() {}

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
