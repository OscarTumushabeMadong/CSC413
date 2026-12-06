
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FenTest {

    @Test
    void loadsAllCastlingRights() {

        Game game = Fen.load(
                "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");

        assertTrue(game.castlingRights()
                .canCastleKingside(Color.WHITE));

        assertTrue(game.castlingRights()
                .canCastleQueenside(Color.WHITE));

        assertTrue(game.castlingRights()
                .canCastleKingside(Color.BLACK));

        assertTrue(game.castlingRights()
                .canCastleQueenside(Color.BLACK));
    }

    @Test
    void loadsNoCastlingRights() {

        Game game = Fen.load(
                "r3k2r/8/8/8/8/8/8/R3K2R w - - 0 1");

        assertEquals(CastlingRights.none(),
                game.castlingRights());
    }

    @Test
    void loadsPartialCastlingRights() {

        Game game = Fen.load(
                "r3k2r/8/8/8/8/8/8/R3K2R w Kq - 0 1");

        assertTrue(game.castlingRights()
                .canCastleKingside(Color.WHITE));

        assertFalse(game.castlingRights()
                .canCastleQueenside(Color.WHITE));

        assertFalse(game.castlingRights()
                .canCastleKingside(Color.BLACK));

        assertTrue(game.castlingRights()
                .canCastleQueenside(Color.BLACK));
    }

    @Test
    void loadsEnPassantTarget() {

        Game game = Fen.load(
                "4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");

        assertEquals(Position.parse("d6"),
                game.enPassantTarget());
    }

    @Test
    void loadsBlackToMove() {

        Game game = Fen.load(
                "4k3/8/8/8/4P3/8/8/4K3 b - e3 0 1");

        assertEquals(Color.BLACK, game.sideToMove());

        assertEquals(Position.parse("e3"),
                game.enPassantTarget());
    }

    @Test
    void loadsAbsentEnPassantTarget() {

        Game game = Fen.load(
                "4k3/8/8/8/8/8/8/4K3 w - - 0 1");

        assertNull(game.enPassantTarget());
    }
}
