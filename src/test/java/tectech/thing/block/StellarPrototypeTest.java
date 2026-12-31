package tectech.thing.block;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tectech.thing.block.TileEntityStellarPrototype.COLLAPSE;
import static tectech.thing.block.TileEntityStellarPrototype.CRITICAL;
import static tectech.thing.block.TileEntityStellarPrototype.nextInstability;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class StellarPrototypeTest {

    @Test
    void demoChamberHasOneControllerAndAnOpenCore() {
        Set<String> occupied = new HashSet<>();
        int controllers = 0;
        for (StellarDemoCommand.Part part : StellarDemoCommand.layout()) {
            assertTrue(Math.abs(part.x()) <= 4 && Math.abs(part.z()) <= 4 && part.y() >= 0 && part.y() < 7);
            assertTrue(occupied.add(part.x() + "," + part.y() + "," + part.z()));
            assertTrue(part.x() != 0 || part.z() != 0 || part.y() == 0);
            if (part.shell() == StellarDemoCommand.Shell.CONTROLLER) controllers++;
        }
        assertEquals(1, controllers);
    }

    @Test
    void tidalChamberFitsAndLeavesTheStarClear() {
        Set<String> occupied = new HashSet<>();
        int hatches = 0;
        for (StellarDemoCommand.Part part : StellarDemoCommand.tidalLayout()) {
            assertTrue(part.x() >= StellarTidalLayout.MIN_X && part.x() <= StellarTidalLayout.MAX_X
                && part.y() >= StellarTidalLayout.MIN_Y && part.y() <= StellarTidalLayout.MAX_Y
                && part.z() >= StellarTidalLayout.MIN_Z && part.z() <= StellarTidalLayout.MAX_Z, part.toString());
            assertTrue(occupied.add(part.x() + "," + part.y() + "," + part.z()), part.toString());
            assertFalse(Math.abs(part.x()) <= 3 && Math.abs(part.y() - StellarTidalLayout.STAR_Y) <= 3
                && Math.abs(part.z() - StellarTidalLayout.STAR_Z) <= 3, part.toString());
            if (part.shell() == StellarDemoCommand.Shell.DIAGNOSTICS) {
                assertEquals(new StellarDemoCommand.Part(2, 0, 0, StellarDemoCommand.Shell.DIAGNOSTICS), part);
                hatches++;
            }
        }
        assertEquals(1, hatches);
    }

    @Test
    void comparatorModesDoNotInvalidateTheChamber() {
        for (int mode = 0; mode < 3; mode++) assertTrue(StellarDemoCommand.Shell.DIAGNOSTICS.matchesMetadata(mode));
        assertFalse(StellarDemoCommand.Shell.DIAGNOSTICS.matchesMetadata(3));
        assertEquals(0, BlockStellarDiagnostics.analog(false, 100, 100));
        assertEquals(1, BlockStellarDiagnostics.analog(true, 0, 100));
        assertEquals(8, BlockStellarDiagnostics.analog(true, 50, 100));
        assertEquals(15, BlockStellarDiagnostics.analog(true, 100, 100));
    }

    @Test
    void tidalTargetsMoveIndependentlyAndRecoverWhenBothFlowsMatch() {
        assertEquals(100, TileEntityStellarPrototype.tidalTarget(0, 0, 0));
        assertEquals(80, TileEntityStellarPrototype.tidalTarget(1, 0, 0));
        assertEquals(130, TileEntityStellarPrototype.tidalTarget(0, 100, 50));
        assertEquals(70, TileEntityStellarPrototype.tidalTarget(1, 100, 50));
        assertEquals(160, TileEntityStellarPrototype.tidalTarget(0, 200, 100));
        assertEquals(60, TileEntityStellarPrototype.tidalTarget(1, 200, 100));
        assertTrue(nextInstability(0, 100, 80, 130, 60) > 0);
        assertEquals(0F, nextInstability(1, 130, 60, 130, 60));
    }

    @Test
    void eitherBadFlowCausesDriftAndRestoringBothFlowsRecovers() {
        assertTrue(nextInstability(0, 0, 100, 100) > 0);
        assertTrue(nextInstability(0, 100, 200, 100) > 0);
        assertEquals(0F, nextInstability(1, 90, 110, 100));
        assertTrue(nextInstability(0, 100, 100, 40) > 0);
        assertEquals(0F, nextInstability(1, 40, 40, 40));
    }

    @Test
    void criticalWarningLeavesTenSecondsAtMaximumDrift() {
        float current = CRITICAL;
        for (int tick = 0; tick < 199; tick++) current = nextInstability(current, 0, 200, 100);
        assertTrue(current < COLLAPSE);
        assertEquals(COLLAPSE, nextInstability(current, 0, 200, 100));
    }
}
