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
            if (star.read(MTEStellarSensor.Reading.TEMPERATURE_RATIO) > 100) hatch[0] += coolantSupply;
            if (star.read(MTEStellarSensor.Reading.PRESSURE_RATIO) < 100) hatch[1] += dtrSupply;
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
        assertTrue(seconds >= 120 && seconds < 130, "lost after " + seconds + " s");
        star.goOut(true);
        assertFalse(star.isLit());
        assertEquals(DwarfStar.COOLDOWN_SECONDS, star.cooldown);
    }

    /** Seconds of a full star until it is critical and lost, or -1, once its supply changes after ten minutes. */
    private static int[] run(StellarTier tier, double part) {
        DwarfStar star = new DwarfStar();
        star.ignite(tier);
        star.setLoad(100);
        double mass = 1;
        int critical = -1;
        for (int second = 0; second < 3000; second++) {
            double supply = second < 600 ? 1 : part;
            // Every ten seconds
            star.supply(second % 10 == 0 ? new double[] { 21.6 * supply, 14.4 * supply, 12 * supply } : new double[3]);
            if (star.advanceCycle(mass)) star.feed(true);
            mass = tier.mass(mass, star.targetMass(), 20);
            // Regulated
            double coolant = star.temperatureRatio() > 1 ? 2 * star.coolantTarget : 0;
            star.update(SEED, second * 20L, mass, 0, 0, coolant, star.pressureRatio() < 1 ? 2 * star.dtrTarget : 0);
            if (second == 599) assertEquals(tier.maxMass, mass, 1e-6);
            if (critical < 0 && star.instability >= StellarTier.CRITICAL_INSTABILITY) critical = second - 600;
            if (star.instability >= 1) return new int[] { critical, second - 600 };
        }
        assertEquals(0.45, star.mix[DwarfStar.WHITE], 0.01);
        assertEquals(tier.maxMass * Math.min(1, part / 0.9), mass, tier.maxMass * 0.12);
        return new int[] { critical, -1 };
    }

    @Test
    void aStarShrinksToItsSupplyAndStarvesSlowly() {
        for (StellarTier tier : new StellarTier[] { StellarTier.DWARF, StellarTier.STAR }) {
            assertEquals(-1, run(tier, 1)[1]);
            assertEquals(-1, run(tier, 0.5)[1]);
            int[] cut = run(tier, 0);
            assertTrue(cut[0] > 300, tier + " critical after " + cut[0] + " s");
        }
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
    void theMixStaysWhenNothingArrives() {
        DwarfStar star = lit();
        // One pulse every ten seconds
        for (int second = 0; second < 3000; second++) {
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

    @Test
    void aFullHatchLasts() {
        DwarfStar star = new DwarfStar();
        star.ignite(StellarTier.STAR);
        star.setLoad(100);
        assertEquals(10, star.maxIntake());
        for (int second = 0; second < 600; second++) star.supply(new double[] { 10, 10, 10 });
        assertEquals(StellarTier.STAR.maxMass, star.targetMass(), 1e-9);
        star.setLoad(0);
        assertEquals(1, star.maxIntake());
    }

    /** What the GUI wants of each core is exactly what makes the wanted mix and keeps the star at its load. */
    @Test
    void wantedFlowsGiveTheWantedMix() {
        DwarfStar star = lit();
        star.setLoad(100);
        double[] mix = DwarfStar.mixFor(DwarfStar.BLACK, 0.5);
        double[] flows = new double[3];
        for (int i = 0; i < 3; i++) flows[i] = star.wantedFlow(mix[i]);
        for (int second = 0; second < 600; second++) star.supply(flows);
        for (int i = 0; i < 3; i++) {
            assertEquals(mix[i], star.offered[i], 0.001);
            assertEquals(flows[i], star.arrival(i), 1e-9);
            assertTrue(star.isFed(i));
        }
        assertEquals(StellarTier.DWARF.maxMass, star.targetMass(), 1e-6);
    }

    /** Regulators set once, before the star is lit, with what the GUI gives. */
    @Test
    void constantFlowsHoldAStar() {
        for (int run = 0; run < 20; run++) {
            StellarTier tier = run < 10 ? StellarTier.DWARF : StellarTier.STAR;
            long seed = SEED * (run + 1);
            DwarfStar star = new DwarfStar();
            star.setLoad(100);
            double[] mix = DwarfStar.mixFor(DwarfStar.BLACK, 0.5);
            double[] flows = star.settledFlows(tier, mix), cores = new double[3];
            star.ignite(tier);
            for (int i = 0; i < 3; i++) cores[i] = star.wantedFlow(mix[i]);
            double mass = 1, worst = 0;
            for (int second = 0; second < 3600; second++) {
                star.supply(cores);
                if (star.advanceCycle(mass)) star.feed(true);
                mass = tier.mass(mass, star.targetMass(), 20);
                star.update(seed, second * 20L, mass, 0, 0, flows[0], flows[1]);
                worst = Math.max(worst, star.instability);
            }
            assertEquals(tier.maxMass, mass, 1e-6);
            assertTrue(worst < StellarTier.CRITICAL_INSTABILITY, tier + " " + worst);
        }
    }
}
