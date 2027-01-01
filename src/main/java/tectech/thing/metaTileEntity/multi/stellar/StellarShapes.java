package tectech.thing.metaTileEntity.multi.stellar;

import java.util.Arrays;

/** What the reactor and its modules do to the shapes of {@link StellarReactorShapes}. */
class StellarShapes {

    private StellarShapes() {}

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
