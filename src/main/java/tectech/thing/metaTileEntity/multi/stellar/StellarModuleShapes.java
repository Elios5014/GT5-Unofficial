package tectech.thing.metaTileEntity.multi.stellar;

/**
 * The craft modules of a {@link MTEStellarReactor}, as {@code [c][b][a]}: one silhouette for each process, with the
 * same console. The controller is at (4, 5, 0), and faces the star.
 */
final class StellarModuleShapes {

    static final int A = 4, B = 5, C = 0;

    // spotless:off
    static final String[][] BENDING = {
        { "         ", "         ", "         ", " LLLLLLL ", " HIIIIIH ", " HII~IIH ", " HIIIIIH ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "         ", "         ", "         ", "         ", "         ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "         ", "         ", "         ", "         ", "         ", "TTTTTTTTT", "OKKKKKKKO" },
        { "H       H", "H       H", "H       H", "H       H", "H       H", "H       H", "HBBBBBBBH", "TTTTTTTTT", "OKKKKKKKO" },
        { "HTTTTTTTH", "HTTTTTTTH", "HHHHHHHHH", "H       H", "H       H", "H       H", "HBBBBBBBH", "TTTTTTTTT", "OKKKKKKKO" },
        { "HLLLLLLLH", "HTTTTTTTH", "OHHHHHHHO", "OBBBBBBBO", "OPPPPPPPO", "O       O", "HOOOOOOOH", "TTTTTTTTT", "OKKKKKKKO" },
        { "HTTTTTTTH", "HTTTTTTTH", "HHHHHHHHH", "H       H", "H       H", "H       H", "HBBBBBBBH", "TTTTTTTTT", "OKKKKKKKO" },
        { "H       H", "H       H", "H       H", "H       H", "H       H", "H       H", "HBBBBBBBH", "TTTTTTTTT", "OKKKKKKKO" },
        { "         ", "         ", "         ", "         ", "         ", "         ", "         ", "T       T", "OKKKKKKKO" } };

    static final String[][] WIREMILL = {
        { "         ", "         ", "         ", " LLLLLLL ", " HIIIIIH ", " HII~IIH ", " HIIIIIH ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "         ", "H   H   H", "H   H   H", "         ", "         ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "H   H   H", "H   H   H", "H   H   H", "H   H   H", "H   H   H", "H   H   H", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "H   H   H", "HCCCHCCCH", "HCCCHCCCH", "HCCCHCCCH", "HCCCHCCCH", "HT  H  TH", " TTTTTTT ", "OKKKKKKKO" },
        { "H   H   H", "H   H   H", "HCCCHCCCH", "OBBBOBBBO", "OBBBOBBBO", "HCCCHCCCH", "HT  H  TH", "HTTTHTTTH", "OKKKKKKKO" },
        { "H   H   H", "H   H   H", "HCCCHCCCH", "OBBBOBBBO", "OBBBOBBBO", "HCCCHCCCH", "HT  H  TH", "HTTTHTTTH", "OKKKKKKKO" },
        { "         ", "H   H   H", "HCCCHCCCH", "HCCCHCCCH", "HCCCHCCCH", "HCCCHCCCH", "HT  H  TH", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "H   H   H", "H   H   H", "H   H   H", "H   H   H", "H   H   H", "H   H   H", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "         ", "H   H   H", "H   H   H", "         ", "         ", "         ", "OKKKKKKKO" } };

    static final String[][] CUTTING = {
        { "         ", "         ", "         ", " LLLLLLL ", " HIIIIIH ", " HII~IIH ", " HIIIIIH ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "         ", "    O    ", "    O    ", "         ", "TTTLTLTTT", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "    O    ", "    O    ", "    H    ", "    H    ", "    O    ", "KKKLOLKKK", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "    O    ", "    H    ", "    H    ", "    H    ", "    H    ", "KKKLOLKKK", " TTTTTTT ", "OKKKKKKKO" },
        { "    O    ", "    H    ", "    H    ", " HHPP    ", " HHPP    ", " H  H    ", "KKKLHLKKK", " TTTOTTT ", "OKKKKKKKO" },
        { "    O    ", "    H    ", "    H    ", " HHPP    ", " HHPP    ", " H  H    ", "KKKLHLKKK", " TTTOTTT ", "OKKKKKKKO" },
        { "         ", "    O    ", "    H    ", "    H    ", "    H    ", "    H    ", "KKKLOLKKK", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "    O    ", "    O    ", "    H    ", "    H    ", "    O    ", "KKKLOLKKK", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "         ", "    O    ", "    O    ", "         ", "TTTLTLTTT", "         ", "OKKKKKKKO" } };

    static final String[][] LATHE = {
        { "         ", "         ", "         ", " LLLLLLL ", " HIIIIIH ", " HII~IIH ", " HIIIIIH ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "         ", "         ", "         ", "         ", "         ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "HHH      ", "HHH      ", "HHH      ", "HHH      ", "HHH      ", "HHHLLLLLL", " TTTTTTT ", "OKKKKKKKO" },
        { "TTT      ", "HHH      ", "GBHP     ", "GBHP     ", "GBHP     ", "GBHP     ", "HHHTTTTTT", " TTTTTTT ", "OKKKKKKKO" },
        { "TTT      ", "HHH      ", "GBHP     ", "GBHOCOCBH", "GBHOCOCBH", "GBHP   HH", "HHH    HH", " TTTTTTT ", "OKKKKKKKO" },
        { "TTT      ", "HHH      ", "GBHP     ", "GBHOCOCBH", "GBHOCOCBH", "GBHP   HH", "HHH    HH", " TTTTTTT ", "OKKKKKKKO" },
        { "TTT      ", "HHH      ", "GBHP     ", "GBHP     ", "GBHP     ", "GBHP     ", "HHHTTTTTT", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "HHH      ", "HHH      ", "HHH      ", "HHH      ", "HHH      ", "HHHLLLLLL", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "         ", "         ", "         ", "         ", "         ", "         ", "OKKKKKKKO" } };

    static final String[][] EXTRUDING = {
        { "         ", "         ", "         ", " LLLLLLL ", " HIIIIIH ", " HII~IIH ", " HIIIIIH ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "         ", "         ", "         ", "         ", "         ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "HOH      ", "HOH      ", "HOH      ", "HOH      ", "         ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "HOH      ", "POHTO    ", "POHTO    ", "POHTO    ", "POHTO    ", "HOHT     ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "HOH      ", "POHTO    ", "POHTBTCCC", "POHTBTCCC", "POHTO TT ", "HOHT  TT ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "HOH      ", "POHTO    ", "POHTBTCCC", "POHTBTCCC", "POHTO TT ", "HOHT  TT ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "HOH      ", "POHTO    ", "POHTO    ", "POHTO    ", "POHTO    ", "HOHT     ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "HOH      ", "HOH      ", "HOH      ", "HOH      ", "         ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "         ", "         ", "         ", "         ", "         ", "         ", "OKKKKKKKO" } };

    static final String[][] FORGING = {
        { "         ", "         ", "         ", " LLLLLLL ", " HIIIIIH ", " HII~IIH ", " HIIIIIH ", " TTTTTTT ", "OKKKKKKKO" },
        { "         ", "         ", "         ", "         ", "         ", "         ", "         ", " TTTTTTT ", "OKKKKKKKO" },
        { "TTTTBTTTT", "T       T", "T       T", "O       O", "O       O", "T       T", "T       T", "TTTTTTTTT", "OKKKKKKKO" },
        { "T   B   T", "  HHHHH  ", "  PPPPP  ", "  HHHHH  ", "         ", "         ", "  O   O  ", " TTTTTTT ", "OKKKKKKKO" },
        { "T   B   T", "  HHHHH  ", "  PPPPP  ", "  HHHHH  ", "   BBB   ", "         ", "   PPP   ", " TTTTTTT ", "OKKKKKKKO" },
        { "T   B   T", "  HHHHH  ", "  PPPPP  ", "  HHHHH  ", "   BBB   ", "         ", "   POP   ", " TTTTTTT ", "OKKKKKKKO" },
        { "T   B   T", "  HHHHH  ", "  PPPPP  ", "  HHHHH  ", "   BBB   ", "         ", "   PPP   ", " TTTTTTT ", "OKKKKKKKO" },
        { "T   B   T", "  HHHHH  ", "  PPPPP  ", "  HHHHH  ", "         ", "         ", "  O   O  ", " TTTTTTT ", "OKKKKKKKO" },
        { "TTTTBTTTT", "T       T", "T       T", "O       O", "O       O", "T       T", "T       T", "T       T", "OKKKKKKKO" } };

    // spotless:on

    private StellarModuleShapes() {}
}
