# M8 Submission

## 1. Group
Student Name: Oscar Tumushabe Madong
GitHub username: OscarTumushabeMadong
Repository: CSC413
Group arrangment: Alone

## 2. Tools
AI agens is ChatGPT, the model is GPT-6.2, IntelliJ IDEA as the Java development environment,
Java 25 (JDK) as te programming language and runtime environment, Maven Wrapper for compilation
and test execution, JUnit 5 as the Automated unit, Git for Version control, and GitHub for
remote repository hosting and milestone submission.

I have used AI for checking the previous M7 source code, finding the limits in the game engine,
developing the PerftTest.java, Fen.java, and Perft.java as well as understanding the test failures.

## 3. The gap

Within my Game.java class, my M7 engine currently maintains the private final Board board, 
private final List<Move> history = new ArrayList<>(), and private Color sideToMove.

My engine now needs to be able to remember whether each player is still allowed to castle on either
side of the board since the board by itself is not able to know whether a king or rook previously
moved and returned back to its original position. Castling is not permitted if the king or rook
already moved or the rook was captured.

Also, the engine needs to remember if an opposing pawn has just advanced two squares and which
square it skipped so we are able to know the opportunity for an en passant target square and the 
location of the pawn to be captured and to store the previous state if the move is undone.

Because castling and en passant are special moves, my current engine is not able to execute them
since it only carries out ordinary moves, captures, and promotion, so I need to modify the board.

I anticipate to adjust these classes; Game.java, MoveGenerator.java, Board.java, Move.java, 
Fen.java, Perft.java, Perft.java, PerftTest.java, and GameController.java. This will require the
use of software engineering concepts such as encapsulation, single responsibility principle,
separation of concerns, low coupling, and regression testing among others.

## 4. Requests

## 5. The first red
My initial test conditions included 83: Original tests passed, 6: New tests passed, and
5: New tests failed, a total of 94 tests.

The complete Perft results had 6 passes; 4 start positions and 2 position 3s, and 5 failures;
3 Kiwipete and 2 position 3s.

## 6. A bug perft found

## 7. Review

## 8. Comparison