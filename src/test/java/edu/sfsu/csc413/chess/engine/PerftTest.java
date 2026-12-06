
package edu.sfsu.csc413.chess.engine;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PerftTest {

    private static final String START =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR"
                    + " w KQkq - 0 1";

    private static final String KIWIPETE =
            "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/"
                    + "2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1";

    private static final String POSITION_3 =
            "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1";

    @ParameterizedTest
    @CsvSource({
            "1, 20",
            "2, 400",
            "3, 8902",
            "4, 197281"
    })
    void startingPosition(int depth, long expected) {
        assertEquals(expected,
                Perft.count(Fen.load(START), depth));
    }

    @ParameterizedTest
    @CsvSource({
            "1, 48",
            "2, 2039",
            "3, 97862"
    })
    void kiwipete(int depth, long expected) {
        assertEquals(expected,
                Perft.count(Fen.load(KIWIPETE), depth));
    }

    @ParameterizedTest
    @CsvSource({
            "1, 14",
            "2, 191",
            "3, 2812",
            "4, 43238"
    })
    void positionThree(int depth, long expected) {
        assertEquals(expected,
                Perft.count(Fen.load(POSITION_3), depth));
    }
}
