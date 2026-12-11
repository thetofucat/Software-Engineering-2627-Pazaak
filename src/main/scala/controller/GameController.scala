package controller
import model.{GameState, GameStatus, MainDeck, Player}
import scala.util.Random

object GameController:

  val TargetScore = 20
  val SetsToWin   = 3
  
  def beginTurn(state: GameState, prefix: String = "", rng: Random = new Random()): GameState =
    val active = state.currentPlayer
    if active.stood then state
    else
      val drawn   = MainDeck.draw(rng)
      val updated = active.copy(playedCards = active.playedCards :+ drawn).withUpdatedScore
      val message = s"${withPrefix(prefix)}${active.name} drew $drawn (score: ${updated.score})."
      state.withUpdatedCurrentPlayer(updated).copy(lastMessage = message)

  def startNextSet(state: GameState, rng: Random = new Random()): GameState =
    val nextSetNum = state.setNumber + 1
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

  def step(state: GameState, action: PlayerAction, rng: Random = new Random()): GameState =
    val active     = state.currentPlayer
    val otherPlayer = if state.activePlayer == 1 then 2 else 1

    action match
      case PlayerAction.Quit =>
        state.copy(status = GameStatus.MatchFinished(None), lastMessage = "Game quit.")

      case PlayerAction.PlayCard(idx) =>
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
        if active.score > TargetScore then bust(state, active, otherPlayer)
        else stand(state, active, rng)

      case PlayerAction.EndTurn =>
        // Over 20 = bust (opponent wins); otherwise pass the turn.
        if active.score > TargetScore then bust(state, active, otherPlayer)
        else endTurn(state, active, rng)

  // ---- Action implementations ----------------------------------------------

  private def stand(state: GameState, active: Player, rng: Random): GameState =
    val nextState = state.withUpdatedCurrentPlayer(active.copy(stood = true))
    // Both stood → the set is decided by score; otherwise the opponent keeps playing.
    if nextState.player1.stood && nextState.player2.stood then resolveByScore(nextState)
    else beginTurn(nextState.switchTurn, s"${active.name} stands at ${active.score}.", rng)

  private def endTurn(state: GameState, active: Player, rng: Random): GameState =
    // Once a player stands, the other keeps drawing until they stand or bust,
    // otherwise the turn simply passes to the opponent.
    val next = if state.player1.stood || state.player2.stood then state else state.switchTurn
    beginTurn(next, s"${active.name} ended turn.", rng)

  private def bust(state: GameState, active: Player, winner: Int): GameState =
    resolveSetWinner(state, Some(winner), s"${active.name} busted with ${active.score}!")

  private def resolveByScore(state: GameState): GameState =
    val p1 = state.player1
    val p2 = state.player2
    val (winner, reason) =
      if p1.score > p2.score then (Some(1), s"${p1.name} wins the set (${p1.score} vs ${p2.score})!")
      else if p2.score > p1.score then (Some(2), s"${p2.name} wins the set (${p2.score} vs ${p1.score})!")
      else (None, s"Set tied at ${p1.score}!")
    resolveSetWinner(state, winner, reason)

  // ---- Set resolution ------------------------------------------------------

  private def resolveSetWinner(state: GameState, winnerIndex: Option[Int], reason: String): GameState =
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
  
  private def withPrefix(prefix: String): String = if prefix.nonEmpty then s"$prefix " else ""