package tectech.thing.block;

import java.util.ArrayList;
import java.util.List;

import tectech.thing.block.StellarDemoCommand.Part;
import tectech.thing.block.StellarDemoCommand.Shell;

final class StellarTidalLayout {

    static final int MIN_X = -24, MAX_X = 24;
    static final int MIN_Y = -8, MAX_Y = 17;
    static final int MIN_Z = -29, MAX_Z = 5;
    static final int STAR_Y = 6, STAR_Z = -13;
    static final List<Part> PARTS = build();

    private static List<Part> build() {
        List<Part> parts = new ArrayList<>();
        for (int z = -4; z <= MAX_Z; z++) {
            int bevel = Math.max(0, Math.abs(z) - 2);
            for (int x = -7 + bevel; x <= 6 - bevel; x++) {
                boolean rim = z == -4 || z == MAX_Z || x == -7 + bevel || x == 6 - bevel;
                parts.add(new Part(x, -1, z, Shell.FRAME));
                if (!rim) parts.add(new Part(x, -2, z, Shell.FRAME));
                Shell top = rim ? Shell.WHITE_DWARF : x == -2 || x == 4 ? Shell.LIGHT : Shell.FLOOR;
                if (z == 0 && x == 0) top = Shell.CONTROLLER;
                if (z == 0 && x == 2) top = Shell.DIAGNOSTICS;
                parts.add(new Part(x, 0, z, top));
            }
        }

        // Stations run from the outer crown to the inner lens: x, deck y, center z, half-width, depth.
        span(parts, Shell.WHITE_DWARF, Shell.COOLANT_GLASS, new int[][] {
            { -22, 13, -27, 2, 4 }, { -18, 15, -26, 3, 5 }, { -15, 14, -24, 3, 5 },
            { -12, 11, -22, 2, 4 }, { -10, 8, -20, 2, 3 }, { -8, 7, -18, 1, 2 } });
        span(parts, Shell.BLACK_DWARF, Shell.DTR_GLASS, new int[][] {
            { MAX_X, 14, -24, 2, 5 }, { 21, 16, -24, 3, 5 }, { 17, 15, -25, 3, 5 },
            { 14, 12, -24, 2, 4 }, { 12, 9, -21, 2, 3 }, { 8, 8, -16, 1, 2 } });
        span(parts, Shell.UNIVERSIUM, Shell.COOLANT_GLASS, new int[][] {
            { MIN_X, 1, -7, 2, 4 }, { -20, 4, -6, 3, 5 }, { -16, 4, -7, 3, 4 },
            { -13, 2, -9, 2, 4 }, { -10, 1, -10, 2, 3 }, { -7, 2, -12, 1, 2 } });
        span(parts, Shell.FOURTH_CORE, Shell.DTR_GLASS, new int[][] {
            { 23, -4, -1, 2, 5 }, { 19, -3, -3, 3, 5 }, { 16, -4, -5, 2, 4 },
            { 13, -3, -8, 2, 4 }, { 11, -1, -10, 2, 3 }, { 8, 0, -12, 1, 2 } });
        return List.copyOf(parts);
    }

    private static void span(List<Part> parts, Shell casing, Shell glass, int[][] stations) {
        int step = Integer.signum(stations[1][0] - stations[0][0]);
        int tip = stations[stations.length - 1][0];
        for (int i = 1; i < stations.length; i++) {
            int[] from = stations[i - 1];
            int[] to = stations[i];
            for (int x = from[0]; x != to[0] + (i == stations.length - 1 ? step : 0); x += step) {
                float t = (float) (x - from[0]) / (to[0] - from[0]);
                int y = between(from[1], to[1], t);
                int z = between(from[2], to[2], t);
                int width = between(from[3], to[3], t);
                int depth = between(from[4], to[4], t);
                boolean rib = x == from[0];
                for (int dz = -width; dz <= width; dz++) {
                    int bevel = Math.max(0, Math.abs(dz) - 1);
                    for (int dy = 1 - depth + bevel; dy <= 0; dy++) {
                        parts.add(new Part(x, y + dy, z + dz, dy == 0 || !rib ? casing : Shell.FRAME));
                    }
                }
                parts.add(new Part(x, y + 1, z, rib ? Shell.LIGHT : glass));
                if (x == tip) parts.add(new Part(x, y + 2, z, glass));
            }
        }
    }

    private static int between(int from, int to, float t) {
        return Math.round(from + (to - from) * t);
    }
}
