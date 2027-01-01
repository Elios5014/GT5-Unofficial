package tectech.thing.metaTileEntity.multi.stellar;

/**
 * The craft modules of a {@link MTEStellarReactor}, as {@code [c][b][a]}. Each one follows the multiblock that does the
 * same job earlier in the game, with the casing of that one and the tool in the open. The controller is in the second
 * layer, at (5, 1).
 */
final class StellarModuleShapes {

    static final int A = 5, C = 1, DEPTH = 11;

    // spotless:off
    static final String[][] BENDING = {
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "XT  X~X  TX", " TKXXXXXKT " },
        { "           ", "           ", "           ", "           ", "OT       TO", "XT       TX", "XT       TX", "XTXLLLLLXTX", "XTKKKKKKKTX" },
        { "           ", "           ", "           ", "XT       TX", "XT       TX", "XT       TX", "XT       TX", "XT       TX", "XTKKKKKKKTX" },
        { "           ", "O   XXX   O", "XT       TX", "XT       TX", "XT       TX", "XT       TX", "PT       TP", "XT       TX", "XTKKKKKKKTX" },
        { "     L     ", "OTTTXXXTTTO", "XT       TX", "PT       TP", "XT       TX", "XT       TX", "XT       TX", "XT       TX", "XTKKKKKKKTX" },
        { "           ", "O   XXX   O", "XT       TX", "XT       TX", "XT       TX", "XT       TX", "PT       TP", "XT       TX", "XTKKKKKKKTX" },
        { "           ", "           ", "           ", "XT       TX", "XT       TX", "XT       TX", "XT       TX", "XT       TX", "XTKKKKKKKTX" },
        { "           ", "           ", "           ", "           ", "OT       TO", "XT       TX", "XT       TX", "XTXXXXXXXTX", "XTKKKKKKKTX" },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "XT       TX", " TKKKKKKKT " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " } };

    static final String[][] WIREMILL = {
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "    X~X    ", " KKXXXXXKK " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "       T   ", "  XTTTTTTTX", "KKKKKKKKKKK" },
        { "           ", "           ", "           ", "XX         ", "OO         ", "XX         ", "XX        X", "XX        X", "KKKKKKKKKKK" },
        { "           ", "           ", "TT         ", "XX         ", "XX         ", "C          ", "C         X", "XX        X", "KKKKKKKKKKK" },
        { "           ", "L          ", "TT         ", "XX         ", "XX         ", "C          ", "C         X", "XX        X", "KKKKKKKKKKK" },
        { "           ", "           ", "TT         ", "XX         ", "XX         ", "C          ", "C         X", "XX        X", "KKKKKKKKKKK" },
        { "           ", "           ", "           ", "XX         ", "XX         ", "XX         ", "XX        X", "XX        X", "KKKKKKKKKKK" },
        { "      XOX  ", "    OX   XO", "    X     X", "   X   P   ", "   O  PPP  ", "   X   P   ", "    X     X", "  TTTTTTTTT", "KKKKKKKKKKK" },
        { "      XXX  ", "    XXTTTXX", "    XTTTTTX", "   XTTTTTTT", "   XTTTTTTT", "   XTTTTTTT", "    XTTTTTX", "    XXTTTXX", " KKKKKKKKK " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " } };

    static final String[][] CUTTING = {
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "    X~X    ", " KKXXXXXKK " },
        { "           ", "           ", "           ", "           ", "           ", "O         O", "X         X", "X         X", "X         X", "XXLXLXXLXLX", "KKKKKKKKKKK" },
        { "           ", "     OO    ", "   XXXXXX  ", "  X      X ", " X        X", " X        X", "XX        X", "           ", "           ", "KKKKKKKKKKK", "KKKKKKKKKKK" },
        { "           ", "     PP    ", "   TT  TT  ", "  T      T ", " T        T", " T        T", "T          ", "           ", "           ", "KKKKKKKKKKK", "KKKKKKKKKKK" },
        { "     PP    ", "     PP    ", "   TT  TT  ", "  T      T ", " T        T", " T        T", "T          ", "           ", "           ", "KKKKKKKKKKK", "KKKKKKKKKKK" },
        { "           ", "     PP    ", "   TT  TT  ", "  T      T ", " T        T", " T        T", "T          ", "           ", "           ", "KKKKKKKKKKK", "KKKKKKKKKKK" },
        { "           ", "     OO    ", "   XXXXXX  ", "  X      X ", " X        X", " X        X", "XX        X", "           ", "           ", "KKKKKKKKKKK", "KKKKKKKKKKK" },
        { "           ", "           ", "           ", "           ", "           ", "O         O", "X         X", "X         X", "X         X", "XXXXXXXXXXX", "KKKKKKKKKKK" },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", " KKKKKKKKK " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " } };

    static final String[][] LATHE = {
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " },
        { "           ", "           ", "           ", " O         ", "           ", "           ", "    X~X    ", " KKXXXXXKK " },
        { "           ", "           ", "XXT        ", "XXT        ", "XXT        ", "           ", "   XXXXXX  ", "KKKKKKKKKKK" },
        { "           ", "XXT        ", "XX         ", "XX       XX", "XX       XX", "XXT      XX", "         XX", "KKKKKKKKKKK" },
        { "XOT  L  L  ", "XX         ", "PX        T", "PX        X", "PX        O", "XX        X", "XXTrrrrrrXX", "KKKKKKKKKKK" },
        { "XOT  X  X  ", "XX         ", "PX        T", "PX        X", "PX        O", "XX        X", "XXTrrrrrrXX", "KKKKKKKKKKK" },
        { "XOXXXXXXXXX", "XX         ", "PX        T", "PX        X", "PX        O", "XX        X", "XXTrrrrrrXX", "KKKKKKKKKKK" },
        { "           ", "XXT  T  T  ", "XX         ", "XX       XX", "XX       XX", "XXT      XX", "         XX", "KKKKKKKKKKK" },
        { "           ", "           ", "XXT  T  T  ", "XXT  T  T  ", "XXT  T  T  ", "     T  T  ", "   XXXXXX  ", "KKKKKKKKKKK" },
        { "           ", "           ", "           ", " O         ", "           ", "           ", "           ", " KKKKKKKKK " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " } };

    static final String[][] EXTRUDING = {
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "    X~X    ", " KKXXXXXKK " },
        { "           ", "           ", "           ", "           ", "  O        ", "  O       L", "  O       T", "          T", "     XLLLLT", "KKKKKKKKKKK" },
        { "           ", "           ", "           ", "XXXX       ", "XXXXT      ", "XXXXT      ", "XXXXT      ", "XXXX       ", "TTTT       ", "KKKKKKKKKKK" },
        { " TT        ", " XX        ", " XX        ", "XXXXT      ", "PXX        ", "PXX        ", "PXX        ", "XXXXT      ", "TTTT       ", "KKKKKKKKKKK" },
        { " PP        ", " XX        ", " XX        ", "XXXXT      ", "PXX        ", "PXX        ", "PXX        ", "XXXXT      ", "TTTT       ", "KKKKKKKKKKK" },
        { " TT        ", " XX        ", " XX        ", "XXXXT      ", "PXX        ", "PXX        ", "PXX        ", "XXXXT      ", "TTTT       ", "KKKKKKKKKKK" },
        { "           ", "           ", "           ", "XXXX       ", "XXXXT      ", "XXXXT      ", "XXXXT      ", "XXXX       ", "TTTT       ", "KKKKKKKKKKK" },
        { "           ", "           ", "           ", "           ", "  O        ", "  O       L", "  O       T", "          T", "     XXXXXT", "KKKKKKKKKKK" },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", " KKKKKKKKK " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " } };

    static final String[][] FORGING = {
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "XO       OX", "XX       XX", "XX  X~X  XX", " KKXXXXXKK " },
        { "           ", "           ", "           ", "           ", "  XLLLLLX  ", "           ", " XX     XX ", " XX     XX ", " XX     XX ", "TXX     XXT", "TT       TT", "TT       TT", "KKKKKKKKKKK" },
        { "           ", "   TTTTT   ", "   OOOOO   ", "   XXXXX   ", "  X     X  ", "  XX   XX  ", " TXX   XXT ", " TT     TT ", " TT     TT ", " TT     TT ", "           ", "T         T", "KKKKKKKKKKK" },
        { "    PPP    ", "   TTTTT   ", "   OXXXO   ", "   X   X   ", "  X     X  ", "  TT   TT  ", "  TT   TT  ", "           ", "           ", "           ", "           ", "T         T", "KKKKKKKKKKK" },
        { "    PPP    ", "   TTTTT   ", "   OXXXO   ", "   X   X   ", "  X     X  ", "           ", "           ", "           ", "           ", "           ", "           ", "T         T", "KKKKKKKKKKK" },
        { "    PPP    ", "   TTTTT   ", "   OXXXO   ", "   X   X   ", "  X     X  ", "  TT   TT  ", "  TT   TT  ", "           ", "           ", "           ", "           ", "T         T", "KKKKKKKKKKK" },
        { "           ", "   TTTTT   ", "   OOOOO   ", "   XXXXX   ", "  X     X  ", "  XX   XX  ", " TXX   XXT ", " TT     TT ", " TT     TT ", " TT     TT ", "           ", "T         T", "KKKKKKKKKKK" },
        { "           ", "           ", "           ", "           ", "  XXXXXXX  ", "           ", " XX     XX ", " XX     XX ", " XX     XX ", "TXX     XXT", "TT       TT", "TT       TT", "KKKKKKKKKKK" },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "XO       OX", "XX       XX", "XX       XX", " KKKKKKKKK " },
        { "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "           ", "  KKKKKKK  " } };

    // spotless:on

    private StellarModuleShapes() {}

    /**
     * Where the plasma of the star lands: the middle of the top of the module, as {a, b, c}, with b from the bottom.
     */
    static float[] receiver(String[][] shape) {
        float a = 0, c = 0;
        int blocks = 0;
        for (int i = 0; i < shape.length; i++) {
            String row = shape[i][0];
            for (int j = 0; j < row.length(); j++) {
                if (row.charAt(j) == ' ') continue;
                a += j;
                c += i;
                blocks++;
            }
        }
        return new float[] { a / blocks, shape[0].length, c / blocks };
    }

    /** From the top. */
    static int controllerB(String[][] shape) {
        return shape[0].length - 2;
    }
}
