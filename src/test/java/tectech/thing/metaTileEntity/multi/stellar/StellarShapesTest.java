package tectech.thing.metaTileEntity.multi.stellar;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static tectech.thing.metaTileEntity.multi.stellar.StellarFlight.DURATION;
import static tectech.thing.metaTileEntity.multi.stellar.StellarFlight.NOT_LANDING;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

class StellarShapesTest {

    @Test
    void modulesStartAndEndInTheirDocks() {
        long launch = 1000, landing = 7777;
        assertEquals(0, StellarFlight.lift(launch, launch, NOT_LANDING));
        assertEquals(0, StellarFlight.orbit(launch, launch, NOT_LANDING));
        assertEquals(1, StellarFlight.lift(launch + DURATION, launch, NOT_LANDING));
        assertEquals(1, StellarFlight.power(launch + DURATION, launch, NOT_LANDING));
        assertEquals(0, StellarFlight.lift(landing + DURATION, launch, landing));
        assertEquals(0, StellarFlight.orbit(landing + DURATION, launch, landing), 1e-6);
        assertEquals(0, StellarFlight.power(landing + DURATION, launch, landing));
    }

    @Test
    void modulesOnlyDescendAboveTheirDocks() {
        long launch = 0, landing = 5000;
        for (int tick = 0; tick <= DURATION; tick++) {
            float lift = StellarFlight.lift(landing + tick, launch, landing);
            if (lift < 1) assertEquals(0, StellarFlight.orbit(landing + tick, launch, landing), 1e-6);
        }
    }

    @Test
    void modulesOnlyMoveSidewaysOnceClearOfTheirDocks() {
        // The docks reach 8 blocks above the axis of the module, which is 5 blocks thick around it
        for (float lift = 0; lift <= 1; lift += 0.01F) {
            if (StellarFlight.approach(lift) > 0.01F) {
                assertTrue(StellarFlight.climb(lift) * MTEStellarReactor.STAR_ABOVE_DOCKS > 13, "at " + lift);
            }
        }
    }

    @Test
    void movementHasNoJumps() {
        long launch = 0, landing = 4321;
        double previous = 0;
        for (double time = 0; time < landing + DURATION; time += 0.5) {
            double orbit = StellarFlight.orbit(time, launch, time < landing ? NOT_LANDING : landing);
            // Whole turns look the same
            assertTrue(Math.abs(Math.IEEEremainder(orbit - previous, 2 * Math.PI)) < 0.05, "jump at " + time);
            previous = orbit;
        }
    }

    /** Even when the two that show the mix are as early or late as they can be. */
    @Test
    void orbitsKeepTheModulesApartAndAboveTheDocks() {
        float[] leads = { StellarFlight.lead(-StellarFlight.WORST_ERROR), 0,
            StellarFlight.lead(StellarFlight.WORST_ERROR) };
        for (double orbit = 0; orbit < 2 * Math.PI; orbit += 0.02) {
            for (float white : leads) for (float black : leads) {
                double[][] places = { place(0, orbit, white), place(1, orbit, black), place(2, orbit, 0),
                    place(3, orbit, 0) };
                for (int i = 0; i < places.length; i++) {
                    // The docks reach 8 blocks up, and half a tilted module takes 10 with its swing
                    assertTrue(places[i][1] > 18 - MTEStellarReactor.STAR_ABOVE_DOCKS, "at " + orbit);
                    for (int j = 0; j < i; j++) {
                        double a = places[i][0] - places[j][0], b = places[i][1] - places[j][1],
                            c = places[i][2] - places[j][2];
                        assertTrue(Math.sqrt(a * a + b * b + c * c) > 20, i + " meets " + j + " at " + orbit);
                    }
                }
            }
        }
    }

    private static double[] place(int module, double orbit, float lead) {
        double latitude = StellarFlight.latitude(module, orbit), angle = module * Math.PI / 2 + orbit + lead;
        double flat = StellarFlight.ORBIT_RADIUS * Math.cos(latitude);
        return new double[] { flat * Math.cos(angle), StellarFlight.ORBIT_RADIUS * Math.sin(latitude),
            flat * Math.sin(angle) };
    }

    @Test
    void fourQuarterTurnsGiveTheSameShape() {
        String[][] shape = { { "ab", "cd", "e " }, { "fg", "hi", "jk" }, { "lm", "no", "pq" } };
        String[][] turned = shape;
        for (int i = 0; i < 4; i++) turned = StellarShapes.rotate(turned);
        assertTrue(java.util.Arrays.deepEquals(shape, turned));
        assertFalse(java.util.Arrays.deepEquals(shape, StellarShapes.rotate(shape)));
    }

    @Test
    void flightShapeOnlyKeepsEmptySpace() {
        String[][] flight = StellarShapes.replaceBlocks(new String[][] { { "H T", " L " } }, '-');
        assertArrayEquals(new String[] { "- -", " - " }, flight[0]);
    }

    /** The cells of a piece, from the star. */
    private static Set<List<Integer>> cells(int[] offset, int dock, String[][] shape) {
        for (int i = 0; i < dock; i++) shape = StellarShapes.rotate(shape);
        Set<List<Integer>> cells = new HashSet<>();
        for (int c = 0; c < shape.length; c++) {
            for (int b = 0; b < shape[c].length; b++) {
                for (int a = 0; a < shape[c][b].length(); a++) {
                    if (shape[c][b].charAt(a) != ' ') cells.add(
                        List.of(
                            a - offset[0] - MTEStellarReactor.STAR_A,
                            b - offset[1],
                            c - offset[2] - MTEStellarReactor.STAR_C));
                }
            }
        }
        return cells;
    }

    private static Set<List<Integer>> module(int dock, String[][] shape) {
        return cells(StellarShapes.moduleOffsets(shape, dock), dock, shape);
    }

    @Test
    void modulesNeverShareACellWithTheDocks() {
        Set<List<Integer>> taken = new HashSet<>();
        for (int i = 0; i < 4; i++) {
            for (List<Integer> cell : cells(StellarShapes.dockOffsets(i), i, StellarReactorShapes.DOCK)) {
                assertTrue(taken.add(cell), "two docks share " + cell);
            }
        }
        for (int i = 0; i < 4; i++) {
            Set<List<Integer>> plain = module(i, StellarReactorShapes.PLAIN_MODULE);
            Set<List<Integer>> anchor = module(i, StellarReactorShapes.ANCHORS[i]);
            assertTrue(Collections.disjoint(taken, plain), "plain module on dock " + i);
            assertTrue(Collections.disjoint(taken, anchor), "anchor on dock " + i);
        }
    }

    @Test
    void theFourDocksAreTheSameAroundTheStar() {
        Set<List<Integer>> turned = cells(StellarShapes.dockOffsets(0), 0, StellarReactorShapes.DOCK);
        for (int i = 1; i < 4; i++) {
            turned = turned.stream()
                .map(cell -> List.of(-cell.get(2), cell.get(1), cell.get(0)))
                .collect(Collectors.toSet());
            assertEquals(turned, cells(StellarShapes.dockOffsets(i), i, StellarReactorShapes.DOCK));
        }
    }
}
