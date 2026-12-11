package view

import model.*
import scala.io.StdIn.readLine
import scala.util.Random

// This file is the TUI (Text User Interface) — the ONLY part of the program that talks
// to the outside world (printing and reading input).
//
// FP vs Java — the key architectural idea here is "functional core, imperative shell":
//   * The `model` package is PURE: no printing, no reading, no mutation. Given the same
//     GameState and action, it always returns the same new GameState.
//   * This `TextUI` object is the thin IMPURE shell that renders the state and reads
//     commands, then calls back into the pure core.
// In OO Java, I/O and game logic tend to be mixed together inside one class, which makes
// the logic hard to test. Here the logic (`step`, `beginTurn`, ...) is 100% testable
// without a console — that's why we have 100% coverage with no special mocking.
object TextUI:
  // Named constants instead of "magic numbers" scattered through the code.
  private val TargetScore = 20
  private val SetsToWin   = 3

  // ---- Rendering ---------------------------------------------------------

  // FP vs Java: a PURE function — takes a GameState and returns a String.
  // It does NOT print. In Java this might be a method that System.out.println's the board
  // directly; here it just builds the text, so it can be unit-tested and reused.
  def renderBoard(state: GameState): String =
    val active  = state.currentPlayer
    // `if/else` as an expression (returns a value), not a statement.
    val warning = if active.score > TargetScore then " [OVER 20 - play a '-' card or bust!]" else ""
    val info    = if state.lastMessage.nonEmpty then s"Info: ${state.lastMessage}\n" else ""
    // Triple-quoted multiline string + `.stripMargin`: each line starts with `|` which is
    // removed. The `|` is only a source-code marker, not part of the output.
    s"""|=== Set ${state.setNumber} | Active: ${active.name}$warning ===
        |${playerLine(state.player1)}
        |  Board: ${state.player1.playedCards.mkString(" ")}
        |${playerLine(state.player2)}
        |  Board: ${state.player2.playedCards.mkString(" ")}
        |${active.name} Hand: ${active.hand}
        |${info}Commands: [play <1..n>] [end] [stand] [quit]""".stripMargin

  private def playerLine(p: Player): String =
    s"${p.name} | Sets: ${p.setsWon}/$SetsToWin | Score: ${p.score} | Stood: ${p.stood}"

  // ---- Turn lifecycle -----------------------------------------------------

  // FP vs Java: pure state transition — returns a NEW GameState, mutates nothing.
  // In Java this would be `void drawCard()` that changes fields on `this`.
  // `rng` is injected as a parameter (with a default) so tests can pass a seeded Random
  // and make the "randomness" deterministic.
  def beginTurn(state: GameState, prefix: String = "", rng: Random = new Random()): GameState =
    val active = state.currentPlayer
    if active.stood then state            // already stood → nothing to do, return as-is
    else
      val drawn   = MainDeck.draw(rng)
      // Immutable updates: `copy(...)` + `:+` build new values; nothing is changed in place.
      val updated = active.copy(playedCards = active.playedCards :+ drawn).withUpdatedScore
      val message = s"${withPrefix(prefix)}${active.name} drew $drawn (score: ${updated.score})."
      state.withUpdatedCurrentPlayer(updated).copy(lastMessage = message)

  def startNextSet(state: GameState, rng: Random = new Random()): GameState =
    val nextSetNum = state.setNumber + 1
    // Alternate who opens the set: odd sets → player 1, even sets → player 2.
    val starting   = if nextSetNum % 2 == 1 then 1 else 2
    val fresh = state.copy(
      player1      = reset(state.player1),
      player2      = reset(state.player2),
      activePlayer = starting,
      setNumber    = nextSetNum,
      status       = GameStatus.InProgress
    )
    beginTurn(fresh, s"Set $nextSetNum started!", rng)

  private def reset(p: Player): Player =
    p.copy(playedCards = Nil, stood = false).withUpdatedScore

  // ---- Player actions ------------------------------------------------------

  // THE CORE OF THE GAME. A pure function: (GameState, PlayerAction) => GameState.
  // This is the whole rulebook expressed as pattern matching over the action.
  // FP vs Java: in OO you might implement each action as a method that mutates the game;
  // here every case simply produces a new state — easier to reason about and to test.
  def step(state: GameState, action: PlayerAction, rng: Random = new Random()): GameState =
    val active     = state.currentPlayer
    val otherIndex = if state.activePlayer == 1 then 2 else 1

    action match
      case PlayerAction.Quit =>
        state.copy(status = GameStatus.MatchFinished(None), lastMessage = "Game quit.")

      case PlayerAction.PlayCard(idx) =>
        // `playCard` returns Option; matching on it handles valid vs invalid explicitly.
        active.hand.playCard(idx) match
          case Some((card, remainingHand)) =>
            val updated = active
              .copy(hand = remainingHand, playedCards = active.playedCards :+ card)
              .withUpdatedScore
            state.withUpdatedCurrentPlayer(updated)
              .copy(lastMessage = s"${active.name} played $card (score: ${updated.score}).")
          case None =>
            state.copy(lastMessage = "Invalid card number.")

      case PlayerAction.Stand =>
        // Over 20 = bust (opponent wins); otherwise stand normally.
        if active.score > TargetScore then bust(state, active, otherIndex)
        else stand(state, active, rng)

      case PlayerAction.EndTurn =>
        // Over 20 = bust (opponent wins); otherwise pass the turn.
        if active.score > TargetScore then bust(state, active, otherIndex)
        else endTurn(state, active, rng)

  // ---- Action implementations ----------------------------------------------

  private def stand(state: GameState, active: Player, rng: Random): GameState =
    val nextState = state.withUpdatedCurrentPlayer(active.copy(stood = true))
    // Both stood → the set is decided by score; otherwise the opponent keeps playing.
    if nextState.player1.stood && nextState.player2.stood then resolveByScore(nextState)
    else beginTurn(nextState.switchTurn, s"${active.name} stands at ${active.score}.", rng)

  private def endTurn(state: GameState, active: Player, rng: Random): GameState =
    // Once a player stands, the other keeps drawing until they stand or bust;
    // otherwise the turn simply passes to the opponent.
    val next = if state.player1.stood || state.player2.stood then state else state.switchTurn
    beginTurn(next, s"${active.name} ended turn.", rng)

  private def bust(state: GameState, active: Player, winner: Int): GameState =
    resolveSetWinner(state, Some(winner), s"${active.name} busted with ${active.score}!")

  private def resolveByScore(state: GameState): GameState =
    val p1 = state.player1
    val p2 = state.player2
    // `(winner, reason)` is a tuple — Scala's lightweight way to return two values at once
    // (Java would need a small class or an out-parameter).
    val (winner, reason) =
      if p1.score > p2.score then (Some(1), s"${p1.name} wins the set (${p1.score} vs ${p2.score})!")
      else if p2.score > p1.score then (Some(2), s"${p2.name} wins the set (${p2.score} vs ${p1.score})!")
      else (None, s"Set tied at ${p1.score}!")
    resolveSetWinner(state, winner, reason)

  // ---- Set resolution ------------------------------------------------------

  private def resolveSetWinner(state: GameState, winnerIndex: Option[Int], reason: String): GameState =
    // Pattern matching on Option: Some(1), Some(2), or None (a tie).
    val (p1, p2, winnerName) = winnerIndex match
      case Some(1) =>
        val updated = state.player1.copy(setsWon = state.player1.setsWon + 1)
        (updated, state.player2, Some(updated.name))
      case Some(2) =>
        val updated = state.player2.copy(setsWon = state.player2.setsWon + 1)
        (state.player1, updated, Some(updated.name))
      case _ =>
        (state.player1, state.player2, None)

    val status =
      if p1.setsWon >= SetsToWin then GameStatus.MatchFinished(Some(p1.name))
      else if p2.setsWon >= SetsToWin then GameStatus.MatchFinished(Some(p2.name))
      else GameStatus.SetFinished(winnerName, reason)

    state.copy(player1 = p1, player2 = p2, status = status, lastMessage = reason)

  // ---- Interactive loop ----------------------------------------------------

  // FP vs Java: recursion (with @tailrec) replaces a `while` loop.
  // `@annotation.tailrec` guarantees the compiler turns this recursion into an efficient
  // loop — so it won't overflow the stack, but you still write it declaratively.
  // This is the ONLY method (besides runGame) with side effects: it prints and reads.
  @annotation.tailrec
  def loop(state: GameState): Unit =
    println(renderBoard(state))          // side effect: print the pure render output
    state.status match
      case GameStatus.MatchFinished(winner) =>
        println(s"Match finished! Winner: ${winner.getOrElse("None")}")
      case GameStatus.SetFinished(winner, reason) =>
        println(s"Set ${state.setNumber} finished: $reason (Winner: ${winner.getOrElse("Tie")})")
        loop(startNextSet(state))        // tail call: start the next set and continue
      case GameStatus.InProgress =>
        print("> ")
        // `Option(readLine())` — readLine can be null at end-of-input, so wrap it in
        // Option and default to "quit". `parse` returns Option, matched below.
        PlayerAction.parse(Option(readLine()).getOrElse("quit")) match
          case Some(action) => loop(step(state, action))   // valid command → apply it
          case None         => loop(state.copy(lastMessage = "Unknown command. Try: play 1, end, stand, quit"))

  private def withPrefix(prefix: String): String = if prefix.nonEmpty then s"$prefix " else ""

// The entry point (`sbt run` calls this). Builds the two players' hands, draws the first
// card, and hands control to the interactive loop.
@main def runGame(): Unit =
  val p1Hand = Hand(SideDeckPreset.createDeck(SideDeckPreset.Balanced).cards)
  val p2Hand = Hand(SideDeckPreset.createDeck(SideDeckPreset.Aggressive).cards)
  val initial = TextUI.beginTurn(
    GameState(
      player1 = Player("Player 1", hand = p1Hand),
      player2 = Player("Player 2", hand = p2Hand)
    ),
    "Match started!"
  )
  TextUI.loop(initial)
