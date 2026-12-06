
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.List;

public final class Perft {

    private Perft() {
    }

    public static long count(Game game, int depth) {

        if (depth < 0) {
            throw new IllegalArgumentException(
                    "Depth cannot be negative");
        }

        if (depth == 0) {
            return 1L;
        }

        List<Move> moves = List.copyOf(game.legalMoves());

        if (depth == 1) {
            return moves.size();
        }

        long nodes = 0L;

        for (Move move : moves) {

            game.play(move);

            try {
                nodes += count(game, depth - 1);
            } finally {
                game.undoLastMove();
            }
        }

        return nodes;
    }
}
