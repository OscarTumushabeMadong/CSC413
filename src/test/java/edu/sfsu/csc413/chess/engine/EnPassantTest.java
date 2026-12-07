
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnPassantTest {

    private static final String WHITE_EP =
            "4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1";

    private static final String BLACK_EP =
            "4k3/8/8/8/3Pp3/8/8/4K3 b - d3 0 1";

    private void play(Game game, String notation) {
        game.play(
                game.findLegalMove(notation).orElseThrow());
    }

    @Test
    void allowsWhiteEnPassant() {

        Game game = Fen.load(WHITE_EP);

        Move move =
                game.findLegalMove("e5d6").orElseThrow();

        assertTrue(move.isEnPassant());
        assertTrue(move.isCapture());

        assertEquals(Position.parse("d5"),
                move.enPassantCapturedSquare());
    }

    @Test
    void allowsBlackEnPassant() {

        Game game = Fen.load(BLACK_EP);

        Move move =
                game.findLegalMove("e4d3").orElseThrow();

        assertTrue(move.isEnPassant());

        assertEquals(Position.parse("d4"),
                move.enPassantCapturedSquare());

        game.play(move);

        assertTrue(game.board()
                .isEmpty(Position.parse("d4")));

        assertEquals(Color.BLACK,
                game.board().pieceAt(
                        Position.parse("d3")).color());
    }

    @Test
    void rejectsEnPassantWithoutTarget() {

        Game game = Fen.load(
                "4k3/8/8/3pP3/8/8/8/4K3 w - - 0 1");

        assertTrue(
                game.findLegalMove("e5d6").isEmpty());
    }

    @Test
    void rejectsEnPassantWithoutEnemyPawn() {

        Game game = Fen.load(
                "4k3/8/8/4P3/8/8/8/4K3 w - d6 0 1");

        assertTrue(
                game.findLegalMove("e5d6").isEmpty());
    }

    @Test
    void appliesEnPassantCapture() {

        Game game = Fen.load(WHITE_EP);

        play(game, "e5d6");

        assertTrue(game.board()
                .isEmpty(Position.parse("e5")));

        assertTrue(game.board()
                .isEmpty(Position.parse("d5")));

        assertEquals(PieceType.PAWN,
                game.board().pieceAt(
                        Position.parse("d6")).type());

        assertEquals(Color.WHITE,
                game.board().pieceAt(
                        Position.parse("d6")).color());

        assertNull(game.enPassantTarget());

        assertEquals(Color.BLACK,
                game.sideToMove());
    }

    @Test
    void undoRestoresEnPassantState() {

        Game game = Fen.load(WHITE_EP);

        String originalBoard = game.board().toString();
        GameState originalState = game.state();

        play(game, "e5d6");

        game.undoLastMove();

        assertEquals(originalBoard,
                game.board().toString());

        assertEquals(originalState, game.state());

        assertEquals(Color.WHITE,
                game.sideToMove());

        assertTrue(game.history().isEmpty());

        assertTrue(
                game.findLegalMove("e5d6").isPresent());
    }

    @Test
    void doublePawnMoveCreatesTarget() {

        Game game = new Game();

        play(game, "e2e4");

        assertEquals(Position.parse("e3"),
                game.enPassantTarget());
    }

    @Test
    void targetExpiresAfterOneMove() {

        Game game = new Game();

        play(game, "e2e4");
        play(game, "a7a6");

        assertNull(game.enPassantTarget());
    }

    @Test
    void undoRestoresPreviousTarget() {

        Game game = new Game();

        play(game, "e2e4");
        play(game, "a7a6");

        game.undoLastMove();

        assertEquals(Position.parse("e3"),
                game.enPassantTarget());
    }

    @Test
    void rejectsEnPassantExposingKing() {

        Game game = Fen.load(
                "4k3/8/8/K2pP2r/8/8/8/8 w - d6 0 1");

        assertTrue(
                game.findLegalMove("e5d6").isEmpty());
    }

    @Test
    void supportsEnPassantDuringNormalGameplay() {

        Game game = new Game();

        play(game, "e2e4");
        play(game, "a7a6");
        play(game, "e4e5");
        play(game, "d7d5");

        assertTrue(
                game.findLegalMove("e5d6").isPresent());

        play(game, "e5d6");

        assertTrue(game.board()
                .isEmpty(Position.parse("d5")));

        assertEquals(PieceType.PAWN,
                game.board().pieceAt(
                        Position.parse("d6")).type());
    }

    @Test
    void perftPreservesHistoricalState() {

        Game game = Fen.load(
                "r3k2r/8/8/3pP3/8/8/8/R3K2R"
                        + " w KQkq d6 0 1");

        String originalBoard = game.board().toString();

        GameState originalState = game.state();

        Color originalTurn = game.sideToMove();

        var originalHistory = game.history();

        long first = Perft.count(game, 3);

        assertEquals(originalBoard,
                game.board().toString());

        assertEquals(originalState, game.state());

        assertEquals(originalTurn, game.sideToMove());

        assertEquals(originalHistory, game.history());

        long second = Perft.count(game, 3);

        assertEquals(first, second);

        assertEquals(originalBoard,
                game.board().toString());

        assertEquals(originalState, game.state());

        assertEquals(originalTurn, game.sideToMove());

        assertEquals(originalHistory, game.history());
    }
}
