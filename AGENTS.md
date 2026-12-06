
# CSC 413 — M8 Coding Agent Instructions

## Project
Java 25 chess application using MVC architecture.

Package root: edu.sfsu.csc413.chess

- model/: pieces, positions, moves and board
- engine/: game state, legal moves and game status
- factory/: object construction
- view/: presentation and user interaction

## M8 Objectives
- Implement castling.
- Implement en passant.
- Load complete M8 game state from FEN.
- Verify legal move generation using Perft.
- Preserve game state after undo and Perft.

## Required Public Entry Points
- Fen.load(String fen): Game
- Perft.count(Game game, int depth): long

## Allowed Changes
- Modify model and engine classes as required.
- Add classes supporting historical game state.
- Modify factories only when necessary.
- Add new tests without altering existing tests.
- Modify views only if compatibility requires it.

## Restrictions
- Do not modify or delete the original 83 tests.
- Do not weaken the eleven Perft assertions.
- Do not modify pom.xml.
- Do not add external dependencies.
- Preserve existing public method contracts.
- Do not implement unrelated chess rules.
- Do not duplicate chess rules in the views.

## Architecture
- Game owns historical game state.
- Board manages piece placement.
- MoveGenerator determines move legality.
- Fen initializes game state from FEN.
- Perft counts legal move sequences.
- Views obtain legal moves through Game.
- Undo must restore all relevant game state.

## Development Workflow
- Preserve the committed red-test baseline.
- Implement one functional change at a time.
- Run all tests after every change.
- Review the diff before committing.
- Report actual failures and unresolved problems.

## Documentation
The student owns DECISIONS.md and m8-submission.md.
The agent may explain technical facts but must not
author the student's graded write-up.

## Acceptance Criteria
- All original 83 tests pass.
- All eleven Perft reference counts pass.
- Perft leaves the game unchanged.
- Castling and en passant work in console and Swing.
