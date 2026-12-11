package model

// FP vs Java: an enum that CARRIES DATA (a "sum type" / ADT).
// A Java enum is only a fixed list of constants — it cannot hold a winner name and a
// reason. In Java you'd model this with a class hierarchy or extra nullable fields.
// Here each case is its own constructor: `SetFinished(None, "tied")` is a distinct
// value, and `MatchFinished(Some("Alice"))` carries the winner.
enum GameStatus:
  case InProgress
  case SetFinished(winnerName: Option[String], reason: String)
  case MatchFinished(winnerName: Option[String])

// FP vs Java: the whole game as one *immutable snapshot*.
// OO Java: a mutable `Game` object whose fields change over time (activePlayer++, ...).
// Functional Scala: we NEVER change a GameState. Every move produces a brand-new
// GameState (see `step` in Main.scala). The old state is still valid and untouched —
// which makes undo, replay and testing almost free.
case class GameState(
                      player1: Player,
                      player2: Player,
                      activePlayer: Int = 1,
                      setNumber: Int = 1,
                      status: GameStatus = GameStatus.InProgress,
                      lastMessage: String = ""
                    ):
  // FP vs Java: `if/else` is an EXPRESSION (returns a value), not a statement.
  // Java:  Player current = activePlayer == 1 ? player1 : player2;  (or a statement block)
  // Scala: the `if` itself evaluates to a value, assigned directly to the method result.
  def currentPlayer: Player =
    if activePlayer == 1 then player1 else player2

  def withUpdatedCurrentPlayer(updated: Player): GameState =
    if activePlayer == 1 then copy(player1 = updated)
    else copy(player2 = updated)

  // Immutable update: returns a new state where the other player is active.
  def switchTurn: GameState =
    val nextPlayer = if activePlayer == 1 then 2 else 1
    copy(activePlayer = nextPlayer)
