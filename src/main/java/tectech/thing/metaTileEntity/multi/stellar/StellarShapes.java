package tectech.thing.metaTileEntity.multi.stellar;

import java.util.Arrays;

/** What the reactor and its modules do to the shapes of {@link StellarReactorShapes}. */
class StellarShapes {

    /** The direction of each dock from the star, one per quarter turn. */
    static final int[] DOCK_A = { 0, 1, 0, -1 }, DOCK_C = { -1, 0, 1, 0 };
    static final int DOCK_DISTANCE = 54;

    private StellarShapes() {}

    /** Where the controller is in a dock, as StructureLib wants it: (a, b, c) from the corner of the shape. */
    static int[] dockOffsets(int dock) {
        // Where the middle of the module floats in the dock
        return offsets(StellarReactorShapes.DOCK, 8, 18, dock);
    }

    /** The same for the module in that dock. */
    static int[] moduleOffsets(String[][] shape, int dock) {
        return offsets(shape, shape[0].length / 2, shape.length / 2, dock);
    }

    /** @param shape as it is on the first dock, with its middle at b and c */
    private static int[] offsets(String[][] shape, int middleB, int middleC, int dock) {
        int depth = shape.length, width = shape[0][0].length();
        int middleA = width / 2;
        // Same quarter turns as rotate
        for (int i = 0; i < dock; i++) {
            int previousA = middleA;
            middleA = depth - 1 - middleC;
            middleC = previousA;
            int previousDepth = depth;
            depth = width;
            width = previousDepth;
        }
        return new int[] { middleA - MTEStellarReactor.STAR_A - DOCK_A[dock] * DOCK_DISTANCE,
            middleB - MTEStellarReactor.STAR_B - MTEStellarReactor.STAR_ABOVE_DOCKS,
            middleC - MTEStellarReactor.STAR_C - DOCK_C[dock] * DOCK_DISTANCE };
    }

    /** Turns a shape by a quarter around the vertical axis, so that {@code (a, c)} becomes {@code (-c, a)}. */
    static String[][] rotate(String[][] shape) {
        int depth = shape.length;
        int width = shape[0][0].length();
        String[][] rotated = new String[width][shape[0].length];
        for (int c = 0; c < width; c++) {
            for (int b = 0; b < rotated[c].length; b++) {
                StringBuilder row = new StringBuilder(depth);
                for (int a = 0; a < depth; a++) {
                    row.append(shape[depth - 1 - a][b].charAt(c));
                }
                rotated[c][b] = row.toString();
            }
        }
        return rotated;
    }

    /** With another element in place of one. */
    static String[][] replace(String[][] shape, char from, char to) {
        return Arrays.stream(shape)
            .map(
                slice -> Arrays.stream(slice)
                    .map(row -> row.replace(from, to))
                    .toArray(String[]::new))
            .toArray(String[][]::new);
    }

    /** Two shapes of the same size in one. */
    static String[][] merge(String[][] first, String[][] second) {
        String[][] merged = new String[first.length][first[0].length];
        for (int c = 0; c < first.length; c++) {
            for (int b = 0; b < first[c].length; b++) {
                StringBuilder row = new StringBuilder(first[c][b]);
                for (int a = 0; a < row.length(); a++) {
                    if (row.charAt(a) == ' ') row.setCharAt(a, second[c][b].charAt(a));
                }
                merged[c][b] = row.toString();
            }
        }
        return merged;
    }

    static int count(String[][] shape, char element) {
        return (int) Arrays.stream(shape)
            .flatMap(Arrays::stream)
            .flatMapToInt(String::chars)
            .filter(block -> block == element)
            .count();
    }

    static String[][] replaceBlocks(String[][] shape, char element) {
        String[][] replaced = new String[shape.length][];
        for (int c = 0; c < shape.length; c++) {
            replaced[c] = shape[c].clone();
            for (int b = 0; b < replaced[c].length; b++) {
                replaced[c][b] = replaced[c][b].replaceAll("[^ ]", String.valueOf(element));
            }
        }
        return replaced;
    }
}
