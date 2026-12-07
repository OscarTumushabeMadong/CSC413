
package edu.sfsu.csc413.chess;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.view.BoardView;
import edu.sfsu.csc413.chess.view.ConsoleView;
import edu.sfsu.csc413.chess.view.EmojiView;
import edu.sfsu.csc413.chess.view.GameController;
import edu.sfsu.csc413.chess.view.SwingView;
import edu.sfsu.csc413.chess.view.RotatingConsoleView;

import java.util.Locale;

/**
 * Entry point for the interactive chess game.
 */
public class Main {

    public static void main(String[] args) {

        Game game = new Game();

        String mode = args.length > 0
                ? args[0].toLowerCase(Locale.ROOT)
                : "console";

        BoardView view = switch (mode) {
            case "swing" -> new SwingView();
            case "rotate" -> new RotatingConsoleView();
            case "emoji" -> new EmojiView();
            default -> new ConsoleView();
        };

        GameController controller =
                new GameController(game, view);

        controller.start();
    }
}
