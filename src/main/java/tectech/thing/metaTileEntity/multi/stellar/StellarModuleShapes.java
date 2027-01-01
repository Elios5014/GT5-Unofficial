package tectech.thing.metaTileEntity.multi.stellar;

/**
 * The craft modules of a {@link MTEStellarReactor}, as {@code [c][b][a]}. Each one follows the multiblock that does the
 * same job earlier in the game, around the glass cage of its tool. The controller is in the second layer, at (5, 0).
 */
final class StellarModuleShapes {

    static final int A = 5, C = 0, DEPTH = 7;

    // spotless:off
    static final String[][] BENDING = {
        { "FFFFFFFFFFF", "XXGGGGGGGXX", "XXGGGGGGGXX", "XXGGGGGGGXX", "XXGGGGGGGXX", "XXXXX~XXXXX", "XXXXXXXXXXX" },
        { "XX       XX", "XX       XX", "XX       XX", "XX       XX", "XX       XX", "XX       XX", "XXXXXXXXXXX" },
        { "XX       XX", "bg       gb", "bg       gb", "bg       gb", "bg       gb", "XX       XX", "XXXXXXXXXXX" },
        { "XX       XX", "bg       gb", "Og       gO", "Og       gO", "bg       gb", "XX       XX", "XXXXXXXXXXX" },
        { "XX       XX", "bg       gb", "bg       gb", "bg       gb", "bg       gb", "XX       XX", "XXXXXXXXXXX" },
        { "XX       XX", "XX       XX", "XX       XX", "XX       XX", "XX       XX", "XX       XX", "XXXXXXXXXXX" },
        { "FFFFFFFFFFF", "XXGGGGGGGXX", "XXGGGGGGGXX", "XXGGGGGGGXX", "XXGGGGGGGXX", "XXXXXXXXXXX", "XXXXXXXXXXX" } };

    static final String[][] WIREMILL = {
        { "           ", "           ", "FFGGGGGGGGX", "XXGGGGGGGGX", "XXGGGGGGGGX", "XXGGGGGGGGX", "XXXXX~XXXXX", "XXXXXXXXXXX" },
        { "           ", " FGGGGGGGGX", "FF        X", "XX        X", "XX        X", "XX        X", "XX       XX", "XXXXXXXXXXX" },
        { " FGGGGGGGGX", " F        X", "FF        g", "XX        g", " X        g", " X        X", "XX       XX", "XXXXXXXXXXX" },
        { " FGGGGGGGGX", " F        X", "FF        g", "XX        O", " X        g", " X        X", "XX       XX", "XXXXXXXXXXX" },
        { " FGGGGGGGGX", " F        X", "FF        g", "XX        g", " X        g", " X        X", "XX       XX", "XXXXXXXXXXX" },
        { "           ", " FGGGGGGGGX", "FF        X", "XX        X", "XX        X", "XX        X", "XX       XX", "XXXXXXXXXXX" },
        { "           ", "           ", "FFGGGGGGGGX", "XXGGGGGGGGX", "XXGGGGGGGGX", "XXGGGGGGGGX", "XXXXXXXXXXX", "XXXXXXXXXXX" } };

    static final String[][] CUTTING = {
        { " FFFFFFFFF ", "FXGGGGGGGXF", "XXGGGGGGGXF", "XXGGGGGGGXF", "XXGGGGGGGXF", "XXXXX~XXXXX", "XXXXXXXXXXX" },
        { "    XXX    ", "FX         ", "XX         ", "XX         ", "XX         ", "XXKKKKKKKKK", "XXXXXXXXXXX" },
        { "    XgX    ", "FX         ", "XX         ", "XX         ", "           ", "XXKKKKKKKKK", "XXXXXXXXXXX" },
        { "    XgX    ", "FX         ", "XX         ", "XX         ", "           ", "XXKKKKKKKKK", "XXXXXXXXXXX" },
        { "    XgX    ", "FX         ", "XX         ", "XX         ", "           ", "XXKKKKKKKKK", "XXXXXXXXXXX" },
        { "    XXX    ", "FX         ", "XX         ", "XX         ", "XX         ", "XXKKKKKKKKK", "XXXXXXXXXXX" },
        { " FFFFFFFFF ", "FXGGGGGGGXF", "XXGGGGGGGXF", "XXGGGGGGGXF", "XXGGGGGGGXF", "XXXXXXXXXXX", "XXXXXXXXXXX" } };

    static final String[][] LATHE = {
        { "           ", "XXX        ", "XXXGGGGGGGX", "XXXGGGGGGGX", "XXXGGGGGGGX", "XXXXX~XXXXX", "XXXXXXXXXXX" },
        { " XX        ", "XXXGGGGGGGX", "XXX       X", "XXX       X", "XXX       X", "XXX       X", "XXXXXXXXXXX" },
        { " XXFFFFFFF ", "XXX       X", "rXg       r", "rXg       r", "rXg       r", "XXX       X", "XXXXXXXXXXX" },
        { " XX        ", "XXX       X", "rXg       r", "rXg       r", "rXg       r", "XXX       X", "XXXXXXXXXXX" },
        { " XXFFFFFFF ", "XXX       X", "rXg       r", "rXg       r", "rXg       r", "XXX       X", "XXXXXXXXXXX" },
        { " XX        ", "XXXGGGGGGGX", "XXX       X", "XXX       X", "XXX       X", "XXX       X", "XXXXXXXXXXX" },
        { "           ", "XXX        ", "XXXGGGGGGGX", "XXXGGGGGGGX", "XXXGGGGGGGX", "XXXXXXXXXXX", "XXXXXXXXXXX" } };

    static final String[][] EXTRUDING = {
        { "           ", "           ", "XbXbFFFFFFF", "XbXbGGGGGGF", "XbXbGGGGGGF", "XbXbGGGGGGF", "XbXbX~XXXXX", "XXXXXXXXXXX" },
        { "           ", "XbXb       ", "XXXX      F", "XXXX       ", "XXXX       ", "XXXX       ", "XXXXKKKKKKK", "XXXXXXXXXXX" },
        { "FFF        ", "XbXb       ", "XXg       F", "XXg        ", "XXg        ", "XXg        ", "XXXXKKKKKKK", "XXXXXXXXXXX" },
        { "FOF        ", "XbXb       ", "XXg       F", "XXg        ", "XXg        ", "XXg        ", "XXXXKKKKKKK", "XXXXXXXXXXX" },
        { "FFF        ", "XbXb       ", "XXg       F", "XXg        ", "XXg        ", "XXg        ", "XXXXKKKKKKK", "XXXXXXXXXXX" },
        { "           ", "XbXb       ", "XXXX      F", "XXXX       ", "XXXX       ", "XXXX       ", "XXXXKKKKKKK", "XXXXXXXXXXX" },
        { "           ", "           ", "XbXbFFFFFFF", "XbXbGGGGGGF", "XbXbGGGGGGF", "XbXbGGGGGGF", "XbXbXXXXXXX", "XXXXXXXXXXX" } };

    static final String[][] FORGING = {
        { "           ", "           ", " FXXOOOXXF ", " FGGGGGGGF ", " FGGGGGGGF ", " FGGGGGGGF ", " FGGGGGGGF ", " FGGGGGGGF ", " FGGGGGGGF ", "XFXXX~XXXFX", "XXXXXXXXXXX" },
        { "           ", "XXXCCCCCXXX", "XXXXXXXXXXX", "X         X", "X         X", "X         X", "X         X", "X         X", "X         X", "X         X", "XXXXXXXXXXX" },
        { "   XXXXX   ", "XXXC   CXXX", "XXXX   XXXX", "F         F", "F         F", "F         F", "F         F", "F         F", "F         F", "X         X", "XXXXXXXXXXX" },
        { "   XXgXX   ", "XXXC   CXXX", "XXXX   XXXX", "F         F", "F         F", "F         F", "F         F", "F         F", "F         F", "X         X", "XXXXXXXXXXX" },
        { "   XXXXX   ", "XXXC   CXXX", "XXXX   XXXX", "F         F", "F         F", "F         F", "F         F", "F         F", "F         F", "X         X", "XXXXXXXXXXX" },
        { "           ", "XXXCCCCCXXX", "XXXXXXXXXXX", "X         X", "X         X", "X         X", "X         X", "X         X", "X         X", "X         X", "XXXXXXXXXXX" },
        { "           ", "           ", " FXXOOOXXF ", " FGGGGGGGF ", " FGGGGGGGF ", " FGGGGGGGF ", " FGGGGGGGF ", " FGGGGGGGF ", " FGGGGGGGF ", "XFXXXXXXXFX", "XXXXXXXXXXX" } };

    // spotless:on

    private StellarModuleShapes() {}

    /** From the top. */
    static int controllerB(String[][] shape) {
        return shape[0].length - 2;
    }
}
