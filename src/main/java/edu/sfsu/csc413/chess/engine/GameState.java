
package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Position;

import java.util.Objects;

public record GameState(
        CastlingRights castlingRights,
        Position enPassantTarget) {

    public GameState {
        Objects.requireNonNull(castlingRights);
    }

    public static GameState initial() {
        return new GameState(CastlingRights.all(), null);
    }

    public static GameState empty() {
        return new GameState(CastlingRights.none(), null);
    }
}
