
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;

public record CastlingRights(
        boolean whiteKingside,
        boolean whiteQueenside,
        boolean blackKingside,
        boolean blackQueenside) {

    public static CastlingRights all() {
        return new CastlingRights(true, true, true, true);
    }

    public static CastlingRights none() {
        return new CastlingRights(false, false, false, false);
    }

    public static CastlingRights fromFen(String field) {

        if (field.equals("-")) {
            return none();
        }

        if (!field.matches("K?Q?k?q?") || field.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid castling rights: " + field);
        }

        return new CastlingRights(
                field.contains("K"),
                field.contains("Q"),
                field.contains("k"),
                field.contains("q")
        );
    }

    public boolean canCastleKingside(Color color) {
        return color == Color.WHITE
                ? whiteKingside
                : blackKingside;
    }

    public boolean canCastleQueenside(Color color) {
        return color == Color.WHITE
                ? whiteQueenside
                : blackQueenside;
    }

    public CastlingRights revokeKingside(Color color) {
        return color == Color.WHITE
                ? new CastlingRights(false, whiteQueenside,
                blackKingside, blackQueenside)
                : new CastlingRights(whiteKingside, whiteQueenside,
                false, blackQueenside);
    }

    public CastlingRights revokeQueenside(Color color) {
        return color == Color.WHITE
                ? new CastlingRights(whiteKingside, false,
                blackKingside, blackQueenside)
                : new CastlingRights(whiteKingside, whiteQueenside,
                blackKingside, false);
    }

    public CastlingRights revokeBoth(Color color) {
        return revokeKingside(color).revokeQueenside(color);
    }

    public String toFen() {

        StringBuilder result = new StringBuilder();

        if (whiteKingside) result.append('K');
        if (whiteQueenside) result.append('Q');
        if (blackKingside) result.append('k');
        if (blackQueenside) result.append('q');

        return result.isEmpty() ? "-" : result.toString();
    }
}
