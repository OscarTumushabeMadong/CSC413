package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Position;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;

/**
 * One game of chess: the board, whose turn it is, and the moves played so far.
 *
 * <p>Everything outside the engine — the console view, the controller,
 * eventually an AI — talks to this class and to nothing behind it. The view
 * never applies a move to a {@link Board} directly. That single rule is what
 * will let us swap the console for a graphical UI later without changing a
 * line of the rules.
 *
 * <p>{@code Game} is built by composition: it <em>has</em> a board, a history,
 * and a side to move, and it owns all three. Nothing else holds them.
 */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();

    private Color sideToMove;

    private GameState state;

    private final List<GameState> stateHistory = new ArrayList<>();

    /**
     * Starts a game from the standard opening position.
     */

    public Game() {
        this(BoardFactory.standard(),
                Color.WHITE,
                GameState.initial());
    }

    public Game(Board board, Color sideToMove) {
        this(board, sideToMove, GameState.empty());
    }

    public Game(Board board, Color sideToMove, GameState state) {
        this.board = board;
        this.sideToMove = sideToMove;
        this.state = java.util.Objects.requireNonNull(state);
    }

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }


    public GameState state() {
        return state;
    }

    public CastlingRights castlingRights() {
        return state.castlingRights();
    }

    public Position enPassantTarget() {
        return state.enPassantTarget();
    }


    /**
     * The moves played so far, oldest first.
     *
     * <p>Returns a copy. The list {@code Game} keeps is private, and handing it
     * out would let any caller rewrite the game's past.
     */
    public List<Move> history() {
        return List.copyOf(history);
    }

    /**
     * Every move the side to move may play right now.
     *
     * <p>At M3 "legal" means the right colour and the right geometry: every
     * pseudo-legal move of every piece belonging to {@link #sideToMove()}. King
     * safety arrives in M5 and tightens this method without changing its name
     * or its callers.
     */
    public List<Move> legalMoves() {
        return MoveGenerator.legalMoves(board, sideToMove, state);
    }

    /**
     * Finds the legal move matching notation such as {@code "e2e4"} or
     * {@code "e7e8q"}, if there is one.
     *
     * <p>Returning an {@link Optional} rather than null or an exception says
     * plainly that "no such move" is an ordinary outcome here — the player
     * simply typed something they cannot play — and it makes the caller deal
     * with that case.
     */
    public Optional<Move> findLegalMove(String notation) {
        for (Move move : legalMoves()) {
            if (move.toString().equalsIgnoreCase(notation)) {
                return Optional.of(move);
            }
        }

        return Optional.empty();
    }

    /**
     * Plays a move and passes the turn.
     *
     * @throws IllegalArgumentException if the move is not currently legal —
     *         a programming error, since callers should choose from
     *         {@link #legalMoves()}
     */


    public void play(Move move) {

        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException(
                    "Illegal move: " + move);
        }

        GameState previousState = state;

        GameState nextState = stateAfterMove(move);

        board.apply(move);

        stateHistory.add(previousState);
        history.add(move);

        state = nextState;

        sideToMove = sideToMove.opposite();
    }


    private GameState stateAfterMove(Move move) {

        CastlingRights rights = state.castlingRights();

        Piece moved = move.moved();
        Color color = moved.color();

        if (moved.type() == PieceType.KING) {
            rights = rights.revokeBoth(color);
        }

        if (moved.type() == PieceType.ROOK) {
            rights = revokeRookRight(
                    rights, color, move.from());
        }

        Piece captured = move.captured();

        if (captured != null
                && captured.type() == PieceType.ROOK) {

            rights = revokeRookRight(
                    rights, captured.color(), move.to());
        }

        Position enPassantTarget = null;

        if (moved.type() == PieceType.PAWN
                && move.from().file() == move.to().file()
                && Math.abs(move.to().rank()
                - move.from().rank()) == 2) {

            int targetRank =
                    (move.from().rank() + move.to().rank()) / 2;

            enPassantTarget = new Position(
                    move.from().file(), targetRank);
        }

        return new GameState(rights, enPassantTarget);
    }


    private CastlingRights revokeRookRight(
            CastlingRights rights,
            Color color,
            Position square) {

        int homeRank = color == Color.WHITE ? 0 : 7;

        if (square.rank() != homeRank) {
            return rights;
        }

        if (square.file() == 0) {
            return rights.revokeQueenside(color);
        }

        if (square.file() == 7) {
            return rights.revokeKingside(color);
        }

        return rights;
    }



    /**
     * Takes back the most recent move, returning it if there was one.
     *
     * <p>Undo costs us almost nothing because {@link Move} already records what
     * was captured. In Week 10 this becomes the Command pattern proper.
     */


    public Optional<Move> undoLastMove() {

        if (history.isEmpty()) {
            return Optional.empty();
        }

        Move last = history.remove(history.size() - 1);

        board.undo(last);

        state = stateHistory.remove(
                stateHistory.size() - 1);

        sideToMove = sideToMove.opposite();

        return Optional.of(last);
    }




    /**
     * Returns the current status of this game.
     *
     * @return the current game status
     */

    public GameStatus status() {
        return MoveGenerator.status(board, sideToMove, state);
    }

    /**
     * Determines whether this game has ended.
     *
     * @return true if the game has ended
     */
    public boolean isGameOver() {
        return status().isGameOver();
    }


}
