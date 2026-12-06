
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

public final class Fen {

    private Fen() {
    }

    public static Game load(String fen) {

        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN is empty");
        }

        String[] fields = fen.trim().split("\\s+");

        if (fields.length != 6) {
            throw new IllegalArgumentException(
                    "FEN must contain six fields");
        }

        Board board = BoardFactory.fromFen(fen);

        Color sideToMove = switch (fields[1]) {
            case "w" -> Color.WHITE;
            case "b" -> Color.BLACK;
            default -> throw new IllegalArgumentException(
                    "Invalid side to move: " + fields[1]);
        };

        CastlingRights rights =
                CastlingRights.fromFen(fields[2]);

        Position enPassantTarget = null;

        if (!fields[3].equals("-")) {

            enPassantTarget = Position.parse(fields[3]);

            int expectedRank =
                    sideToMove == Color.WHITE ? 5 : 2;

            if (enPassantTarget.rank() != expectedRank) {
                throw new IllegalArgumentException(
                        "Invalid en passant target: " + fields[3]);
            }
        }

        GameState state =
                new GameState(rights, enPassantTarget);

        return new Game(board, sideToMove, state);
    }
}
