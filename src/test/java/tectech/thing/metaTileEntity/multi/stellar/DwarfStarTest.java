package tectech.thing.metaTileEntity.multi.stellar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;

import org.junit.jupiter.api.Test;

class DwarfStarTest {

    private static final long SEED = 42;

    private static DwarfStar lit() {
        DwarfStar star = new DwarfStar();
        star.ignite(StellarTier.DWARF);
        return star;
    }

    /** Half way on a log scale between the easiest and the hardest recipes, so 40% White Dwarf is ideal. */
    private static final long STARTUP = Math.round(Math.sqrt(4e7 * 6e9));

    @Test
    void flowsOnTheirTargetsKeepItStable() {
        DwarfStar star = lit();
        System.arraycopy(new double[] { 0.4, 0.4, 0.2 }, 0, star.mix, 0, 3);
        double coolant = star.coolantTarget, dtr = star.dtrTarget;
        for (int second = 0; second < 1200; second++) {
            double mass = StellarTier.DWARF.mass(1, 10, second * 20);
            star.update(SEED, second * 20L, mass, second > 600 ? 1 : 0, 0, coolant, dtr);
            assertTrue(star.instability < StellarTier.CRITICAL_INSTABILITY, "second " + second);
            coolant = star.coolantTarget;
            dtr = star.dtrTarget;
        }
        assertEquals(0, star.instability);
        assertEquals(8, star.speedBonus(STARTUP, 10), 1e-6);
        assertEquals(Math.sqrt(8), star.speedBonus(STARTUP, 5.5), 1e-6);
        assertEquals(1, star.speedBonus(STARTUP, 1), 1e-6);
        assertTrue(star.efficiency() > 0.9);
    }

    /** One regulator and one sensor for each fluid, set for the highest load. */
    @Test
    void sensorsAndRegulatorsAreEnough() {
        assertTrue(worstInstability(StellarTier.DWARF, 400, 1500) < StellarTier.CRITICAL_INSTABILITY);
        assertTrue(worstInstability(StellarTier.STAR, 1000, 4000) < StellarTier.CRITICAL_INSTABILITY);
    }

    private static double worstInstability(StellarTier tier, double coolantSupply, double dtrSupply) {
        DwarfStar star = new DwarfStar();
        star.ignite(tier);
        double[] hatch = new double[2];
        double worst = 0;
        for (int second = 0; second < 3600; second++) {
            double mass = tier.mass(1, tier.maxMass, second * 20);
            if (star.read(MTEStellarSensor.Reading.COOLANT_LOW) > 0) hatch[0] += coolantSupply;
            if (star.read(MTEStellarSensor.Reading.DTR_LOW) > 0) hatch[1] += dtrSupply;
            double coolant = Math.min(hatch[0], DwarfStar.MAX_INTAKE * star.coolantTarget),
                dtr = Math.min(hatch[1], DwarfStar.MAX_INTAKE * star.dtrTarget);
            hatch[0] -= coolant;
            hatch[1] -= dtr;
            star.update(SEED, second * 20L, mass, second % 600 > 300 ? 1 : 0, second % 900 > 450 ? 1 : 0, coolant, dtr);
            worst = Math.max(worst, star.instability);
        }
        return worst;
    }

    @Test
    void itGoesOutWithoutFluids() {
        DwarfStar star = lit();
        int seconds = 0;
        while (star.instability < 1) star.update(SEED, 20L * seconds++, 1, 0, 0, 0, 0);
        assertTrue(seconds >= 40 && seconds < 50, "lost after " + seconds + " s");
        star.goOut(true);
        assertFalse(star.isLit());
        assertEquals(DwarfStar.COOLDOWN_SECONDS, star.cooldown);
    }

    @Test
    void aFullStarNeedsACoreEveryTenSeconds() {
        DwarfStar star = lit();
        int cores = 0;
        for (int second = 0; second < 100; second++) {
            if (star.advanceCycle(10)) {
                star.feed(true);
                cores++;
            }
        }
        assertTrue(cores >= 9 && cores <= 10, cores + " cores");
        while (!star.advanceCycle(10)) assertTrue(star.produces());
        star.feed(false);
        assertTrue(star.produces(), "a late core");
        for (int second = 0; second < 5; second++) star.advanceCycle(10);
        star.feed(false);
        assertFalse(star.produces());
        assertEquals(1, star.targetMass());
    }

    @Test
    void theFlowsSetTheMix() {
        double[][] supplies = { { 2.4, 0, 0 }, { 5, 5, 5 }, { 2, 2, 0.1 }, { 0.1, 2, 3 }, { 2.4, 1.2, 1.2 } };
        for (double[] supply : supplies) {
            DwarfStar star = lit();
            for (int second = 0; second < 200; second++) star.supply(supply);
            double sum = 0;
            int litres = 0;
            for (int core = 0; core < 3; core++) {
                assertTrue(star.offered[core] >= 0.2 - 1e-9 && star.offered[core] <= 0.6 + 1e-9);
                sum += star.offered[core];
                litres += star.cycleParts()[core];
            }
            assertEquals(1, sum, 1e-9);
            assertEquals(DwarfStar.CYCLE_MB, litres);
        }
    }

    @Test
    void exactFlowsFeedTheStarAndMissingOnesDoNot() {
        for (double universium : new double[] { 1.2, 0 }) {
            DwarfStar star = lit();
            int fed = 0;
            for (int second = 0; second < 3600; second++) {
                // Regulators that deliver every five seconds
                star.supply(second % 5 == 0 ? new double[] { 10.8, 7.2, 5 * universium } : new double[3]);
                if (star.advanceCycle(10)) {
                    boolean burned = star.burnCycle();
                    star.feed(burned);
                    if (burned) fed++;
                }
            }
            assertTrue(universium > 0 ? fed > 340 : fed == 0, fed + " cycles");
            if (universium > 0) assertEquals(0.45, star.mix[DwarfStar.WHITE], 0.01);
        }
    }

    @Test
    void theMixStaysWhenNothingArrives() {
        DwarfStar star = lit();
        // One pulse every ten seconds
        for (int second = 0; second < 600; second++) {
            star.supply(second % 10 == 0 ? new double[] { 24, 12, 12 } : new double[3]);
        }
        assertEquals(0.5, star.offered[DwarfStar.WHITE], 1e-9);
        for (int second = 0; second < 100_000; second++) star.supply(new double[3]);
        assertEquals(0.5, star.offered[DwarfStar.WHITE], 1e-9);
        assertEquals(0, star.flows[DwarfStar.WHITE], 1e-9);
    }

    @Test
    void theMixSetsSpeedAndWindow() {
        assertEquals(0.25, DwarfStar.idealWhiteShare(40_000_000L), 1e-9);
        assertEquals(0.55, DwarfStar.idealWhiteShare(6_000_000_000L), 1e-9);
        assertEquals(8, DwarfStar.mixBonus(StellarTier.DWARF, 0.25, DwarfStar.idealWhiteShare(40_000_000L)), 1e-9);
        assertEquals(1, DwarfStar.mixBonus(StellarTier.DWARF, 0.6, DwarfStar.idealWhiteShare(40_000_000L)), 1e-9);
        assertEquals(0.1, DwarfStar.safeWindow(StellarTier.DWARF, 0.2), 1e-9);
        assertEquals(0.3, DwarfStar.safeWindow(StellarTier.DWARF, 0.6), 1e-9);
    }

    @Test
    void itIsSaved() {
        DwarfStar star = lit();
        star.setLoad(1000);
        assertEquals(100, star.getLoad());
        star.update(SEED, 0, 5, 1, 0, 100, 100);
        DwarfStar loaded = new DwarfStar();
        NBTTagCompound tag = star.save();
        loaded.load(tag);
        assertEquals(tag, loaded.save());
        assertTrue(loaded.produces());
    }

    /** The full star follows the same rules, with a higher bonus, more output and a smaller window. */
    @Test
    void theFullStarGoesFurther() {
        DwarfStar star = new DwarfStar();
        star.ignite(StellarTier.STAR);
        star.setLoad(100);
        assertEquals(27, star.targetMass());
        assertEquals(64, DwarfStar.mixBonus(StellarTier.STAR, 0.25, DwarfStar.idealWhiteShare(40_000_000L)), 1e-9);
        assertTrue(DwarfStar.safeWindow(StellarTier.STAR, 0.6) < DwarfStar.safeWindow(StellarTier.DWARF, 0.6));
        System.arraycopy(new double[] { 0.25, 0.5, 0.25 }, 0, star.mix, 0, 3);
        assertTrue(star.export(27) > 1.8e16);
        // Universium, and not the output, makes the Horizon Matter
        double calm = star.horizon(27);
        System.arraycopy(new double[] { 0.2, 0.3, 0.5 }, 0, star.mix, 0, 3);
        assertTrue(star.horizon(27) > 1.5 * calm);
        assertTrue(star.horizon(27) <= DwarfStar.HORIZON_PER_TICK);
        assertTrue(star.yield() <= 1 && star.surplus() >= 1);
        DwarfStar loaded = new DwarfStar();
        loaded.load(star.save());
        assertEquals(StellarTier.STAR, loaded.tier());
        star.goOut(true);
        assertEquals(3 * DwarfStar.COOLDOWN_SECONDS, star.cooldown);
    }
}
