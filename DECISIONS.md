# M8 Design Decisions

## 1. Castling rights

**Context.**
Castling does not depend on the board configuration alone since the king or the rook may have
already made their first moves and returned to their original positions, also, capturing a rook
from its original positions must make it ineligible for castling.

**Options.**
Store hasMoved flags with directe association with pieces but complicated in FEN initialization, 
store four boolean values in an unchangeable record and easy to restore since its readable 
and centralized but overly huge, and store rights using a four-bit bitmask which is compact but 
less intuitive.

**Decision.**
I chose an unchangeable CastlingRights record which has four boolean values, I also stored the
castling rights within GameState, for enforcing castling legality, I used MoveGenerator.

**How we'd know it's wrong.**
If castling is permitted after the king and the rook have already moved, when the king is in check,
or with an incorrect rook.

## 2. En passant eligibility

**Context.**
Legal only if immediately following an opposing pawn's two-square advance, it should not be 
permitted after the next pawn move, and undo should restore the previous eligibility.

**Options.**
Ensure that the most recent move in the game history is examined to avoid a separate target field
and storing an explicit en passant target in GameState.

**Decision.**
I chose the nullable Position enPassanTarget within the unchangeable GameState, used
Game.stateAfterMove to calculate the intermediate square after a two-square pawn advances.

**How we'd know it's wrong.**
If En passant is permitted without following a double pawn move by the opponent, if it is allowed
and yet it exposes the moving player's king, or when the undo fails to restore the target.

## 3. Special move representation and undo

**Context.**
En passant affects three board squares, castling affects four, while regular moves affect two.
Undo should restore the piece placement, castling and en passant rights, as well as turn and 
move history.

**Options.**
Make sure to copy the entire board before every  move for straightforward restoration,
extend Move with the special-moves so as to implement the undo operations to minimize changes
to the existing architecture.

**Decision.**
Used the existing Move record for the extention, implemented special-move execution in Board.apply
and identified the en passant using an explicit boolean component.

**How we'd know it's wrong.**
If undo fails to put back the king and rook after castling, if the original M7 regression tests
fail, and the move history or current turn is not working or corrupted.