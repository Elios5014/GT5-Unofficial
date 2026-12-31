package tectech.thing.metaTileEntity.multi.stellar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tectech.thing.metaTileEntity.multi.stellar.StellarTier.COLLAPSE_TICKS;
import static tectech.thing.metaTileEntity.multi.stellar.StellarTier.DWARF;
import static tectech.thing.metaTileEntity.multi.stellar.StellarTier.FUSION;
import static tectech.thing.metaTileEntity.multi.stellar.StellarTier.STAR;

import org.junit.jupiter.api.Test;

class StellarTierTest {

    @Test
    void outputStaysInTheLimitsOfEachTier() {
        assertEquals(0, FUSION.output(FUSION.maxMass));
        assertEquals(1e15, DWARF.output(DWARF.maxMass));
        // More than 32 of the best antimatter machines
        assertTrue(STAR.output(STAR.maxMass) > 1.8e16);
        assertEquals(STAR.output(STAR.maxMass) / 8, STAR.output(STAR.maxMass / 2));
    }

    @Test
    void massNeverGoesPastItsTarget() {
        assertEquals(0, STAR.mass(0, 27, 0));
        assertEquals(13.5, STAR.mass(0, 27, STAR.growthTicks / 2.0));
        assertEquals(27, STAR.mass(0, 27, 1e9));
        assertEquals(5, STAR.mass(27, 5, 1e9));
    }

    @Test
    void tuningTradesSafetyForSpeed() {
        assertEquals(1, STAR.speedBonus(0));
        assertEquals(8, STAR.speedBonus(0.5), 1e-9);
        assertEquals(64, STAR.speedBonus(1), 1e-9);
        assertEquals(0.05, STAR.safeWindow(0, 0), 1e-9);
        assertEquals(0.15, STAR.safeWindow(0, 1), 1e-9);
        assertEquals(3500, STAR.temperature(1), 1e-6);
    }

    @Test
    void temperatureFollowsTheStartupCost() {
        assertEquals(0, StellarTier.fusionTemperature(0));
        assertEquals(15, StellarTier.fusionTemperature(40_000_000L), 1e-6);
        assertEquals(150, StellarTier.fusionTemperature(6_000_000_000L), 1);
    }

    /** Temperature after ten minutes. */
    private static double settle(double mass, double coolant) {
        double temperature = 60;
        for (int second = 0; second < 600; second++) {
            temperature = StellarTier.nextFusionTemperature(temperature, 0, mass, true, coolant, 0);
        }
        return temperature;
    }

    @Test
    void coolantSetsTheTemperatureOfTheFusionCore() {
        assertTrue(settle(1, 0) > FUSION.maxTemperature, "a full core needs coolant");
        assertEquals(150, settle(1, 50), 1);
        assertEquals(75, settle(1, 100), 1);
        assertTrue(settle(0.3, 0) > FUSION.maxTemperature, "even a small one");
        assertTrue(StellarTier.nextFusionTemperature(100, 0, 1, false, 0, 0) < 100);
    }

    @Test
    void aHotFusionCoreIsFasterButWastesMore() {
        assertEquals(1, StellarTier.fusionSpeed(66, 66, 0));
        assertEquals(2, StellarTier.fusionSpeed(150, 15, 0));
        assertEquals(0.5, StellarTier.fusionSpeed(200, 15, 0), 1e-9, "overheating");
        assertEquals(4, StellarTier.fusionSpeed(300, 15, 2));
        assertEquals(0.75, StellarTier.fusionSpeed(0, 150, 0));
        assertEquals(1.2, StellarTier.fusionEfficiency(0));
        assertEquals(1, StellarTier.fusionEfficiency(0.6325), 1e-3);
        assertEquals(0.7, StellarTier.fusionEfficiency(1), 1e-9);
    }

    @Test
    void theStarOnlyGivesBackWhatItKept() {
        assertEquals(0, StellarTier.storedEnergy(1));
        assertEquals(1, StellarTier.affordableEfficiency(0));
        assertEquals(1.2, StellarTier.affordableEfficiency(-StellarTier.storedEnergy(1.2)), 1e-9);
        assertTrue(StellarTier.fusionEfficiency(3) > 0, "a core that lost its anchors is still too hot");
        assertTrue(StellarTier.storedEnergy(0.7) > 0 && StellarTier.storedEnergy(1.2) < 0);
    }

    @Test
    void modulesNeedAWellRunStar() {
        assertEquals(1, StellarTier.moduleEfficiency(0, 0.1, 0), 1e-9);
        assertEquals(0.75, StellarTier.moduleEfficiency(0, 0.1, 1), 1e-9);
        assertEquals(0.5, StellarTier.moduleEfficiency(0.2, 0.1, 0), 1e-9);
    }

    @Test
    void theStarFitsInsideTheOrbit() {
        // The noses of the modules are 29 blocks from the middle of the star
        assertTrue(StellarTier.radius(STAR.maxMass) < 25);
    }

    @Test
    void anIdleStarHeatsUp() {
        assertTrue(STAR.coolantTarget(27, 0, 0, 0, 0, 0) > STAR.coolantTarget(27, 1, 0, 0, 0, 0));
        assertTrue(STAR.dtrTarget(27, 0, 0, 0, 0, 0) < STAR.dtrTarget(27, 1, 0, 0, 0, 0));
        assertTrue(STAR.coolantTarget(27, 0, 0, 0, 0, 0) > STAR.coolantTarget(10, 0, 0, 0, 0, 0));
    }

    @Test
    void oneWrongFlowIsEnoughToLoseTheStar() {
        double instability = 0;
        for (int i = 0; i < COLLAPSE_TICKS - 1; i++) {
            instability = StellarTier.nextInstability(instability, 100, 100, 0, 80, 0.1);
        }
        assertTrue(instability < 1);
        assertEquals(1, StellarTier.nextInstability(instability, 100, 100, 0, 80, 0.1), 1e-9);
        assertTrue(StellarTier.nextInstability(0.5, 109, 100, 73, 80, 0.1) < 0.5);
        assertTrue(StellarTier.nextInstability(0.5, 112, 100, 80, 80, 0.1) > 0.5);
    }

    @Test
    void driftIsBoundedSmoothAndDifferentForEachStar() {
        double previous = StellarTier.drift(123456789L, 0, 1);
        for (long tick = 1; tick < 20_000; tick++) {
            double drift = StellarTier.drift(123456789L, tick, 1);
            assertTrue(Math.abs(drift) <= 0.2);
            assertTrue(Math.abs(drift - previous) < 0.001, "jump at " + tick);
            previous = drift;
        }
        assertTrue(StellarTier.drift(1, 0, 0) != StellarTier.drift(2, 0, 0));
    }
}
