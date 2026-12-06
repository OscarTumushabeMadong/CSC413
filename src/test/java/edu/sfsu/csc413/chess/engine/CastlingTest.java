
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CastlingTest {

    private static final String OPEN =
            "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1";

    private void play(Game game, String notation) {
        game.play(game.findLegalMove(notation).orElseThrow());
    }

    @Test
    void allowsBothWhiteCastles() {

        Game game = Fen.load(OPEN);

        assertTrue(game.findLegalMove("e1g1").isPresent());
        assertTrue(game.findLegalMove("e1c1").isPresent());
    }

    @Test
    void allowsBothBlackCastles() {

        Game game = Fen.load(
                "r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1");

        assertTrue(game.findLegalMove("e8g8").isPresent());
        assertTrue(game.findLegalMove("e8c8").isPresent());
    }

    @Test
    void rejectsCastlingWithoutRights() {

        Game game = Fen.load(
                "r3k2r/8/8/8/8/8/8/R3K2R w - - 0 1");

        assertTrue(game.findLegalMove("e1g1").isEmpty());
        assertTrue(game.findLegalMove("e1c1").isEmpty());
    }

    @Test
    void rejectsCastlingOutOfCheck() {

        Game game = Fen.load(
                "k3r3/8/8/8/8/8/8/R3K2R w KQ - 0 1");

        assertTrue(game.findLegalMove("e1g1").isEmpty());
        assertTrue(game.findLegalMove("e1c1").isEmpty());
    }

    @Test
    void rejectsCastlingThroughCheck() {

        Game game = Fen.load(
                "k4r2/8/8/8/8/8/8/R3K2R w KQ - 0 1");

        assertTrue(game.findLegalMove("e1g1").isEmpty());
    }

    @Test
    void rejectsCastlingIntoCheck() {

        Game game = Fen.load(
                "k5r1/8/8/8/8/8/8/R3K2R w KQ - 0 1");

        assertTrue(game.findLegalMove("e1g1").isEmpty());
    }

    @Test
    void rejectsCastlingWhenPathIsBlocked() {

        Game game = Fen.load(
                "4k3/8/8/8/8/8/8/R3KB1R w KQ - 0 1");

        assertTrue(game.findLegalMove("e1g1").isEmpty());
    }

    @Test
    void rejectsCastlingWithoutRook() {

        Game game = Fen.load(
                "4k3/8/8/8/8/8/8/4K3 w KQ - 0 1");

        assertTrue(game.findLegalMove("e1g1").isEmpty());
        assertTrue(game.findLegalMove("e1c1").isEmpty());
    }

    @Test
    void appliesAndUndoesKingsideCastling() {

        Game game = Fen.load(OPEN);

        String originalBoard = game.board().toString();
        GameState originalState = game.state();

        Move castle =
                game.findLegalMove("e1g1").orElseThrow();

        assertTrue(castle.isCastling());

        game.play(castle);

        assertEquals(PieceType.KING,
                game.board().pieceAt(
                        Position.parse("g1")).type());

        assertEquals(PieceType.ROOK,
                game.board().pieceAt(
                        Position.parse("f1")).type());

        assertTrue(game.board().isEmpty(Position.parse("e1")));
        assertTrue(game.board().isEmpty(Position.parse("h1")));

        assertFalse(game.castlingRights()
                .canCastleKingside(Color.WHITE));

        assertFalse(game.castlingRights()
                .canCastleQueenside(Color.WHITE));

        game.undoLastMove();

        assertEquals(originalBoard, game.board().toString());
        assertEquals(originalState, game.state());
        assertEquals(Color.WHITE, game.sideToMove());
        assertTrue(game.history().isEmpty());
    }

    @Test
    void kingMoveRevokesBothRights() {

        Game game = Fen.load(OPEN);

        play(game, "e1e2");

        assertFalse(game.castlingRights()
                .canCastleKingside(Color.WHITE));

        assertFalse(game.castlingRights()
                .canCastleQueenside(Color.WHITE));
    }

    @Test
    void rookMoveRevokesOnlyItsOwnRight() {

        Game game = Fen.load(OPEN);

        play(game, "h1h2");

        assertFalse(game.castlingRights()
                .canCastleKingside(Color.WHITE));

        assertTrue(game.castlingRights()
                .canCastleQueenside(Color.WHITE));
    }

    @Test
    void capturedHomeRookLosesCastlingRight() {

        Game game = Fen.load(OPEN);

        play(game, "a1a8");

        assertFalse(game.castlingRights()
                .canCastleQueenside(Color.BLACK));

        assertTrue(game.castlingRights()
                .canCastleKingside(Color.BLACK));
    }
}
