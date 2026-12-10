package view

import model.*
import scala.io.StdIn.readLine
import scala.util.Random

object TextUI:
  def renderBoard(state: GameState): String =
    val p1Played = state.player1.playedCards.mkString(" ")
    val p2Played = state.player2.playedCards.mkString(" ")
    val active = state.currentPlayer
    val bustWarning = if active.score > 20 then " [OVER 20 - play a '-' card or bust!]" else ""
    s"""
       |=== Set ${state.setNumber} | Active: ${active.name}$bustWarning ===
       |${state.player1.name} | Sets: ${state.player1.setsWon}/3 | Score: ${state.player1.score} | Stood: ${state.player1.stood}
       |  Board: $p1Played
       |${state.player2.name} | Sets: ${state.player2.setsWon}/3 | Score: ${state.player2.score} | Stood: ${state.player2.stood}
       |  Board: $p2Played
       |${active.name} Hand: ${active.hand}
       |${if state.lastMessage.nonEmpty then s"Info: ${state.lastMessage}\n" else ""}Commands: [play <1..n>] [end] [stand] [quit]""".stripMargin

  def beginTurn(state: GameState, prefix: String = "", rng: Random = new Random()): GameState =
    val active = state.currentPlayer
    if active.stood then state
    else
      val drawn = MainDeck.draw(rng)
      val updated = active
        .copy(playedCards = active.playedCards :+ drawn)
        .withUpdatedScore
      val msg =
        if prefix.nonEmpty then s"$prefix ${active.name} drew $drawn (score: ${updated.score})."
        else s"${active.name} drew $drawn (score: ${updated.score})."
      state.withUpdatedCurrentPlayer(updated).copy(lastMessage = msg)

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
      if p1.setsWon >= 3 then GameStatus.MatchFinished(Some(p1.name))
      else if p2.setsWon >= 3 then GameStatus.MatchFinished(Some(p2.name))
      else GameStatus.SetFinished(winnerName, reason)

    state.copy(player1 = p1, player2 = p2, status = status, lastMessage = reason)

  def startNextSet(state: GameState, rng: Random = new Random()): GameState =
    val p1Reset = state.player1.copy(playedCards = Nil, stood = false).withUpdatedScore
    val p2Reset = state.player2.copy(playedCards = Nil, stood = false).withUpdatedScore
    val nextSetNum = state.setNumber + 1
    val startingPlayer = if nextSetNum % 2 == 1 then 1 else 2
    val fresh = state.copy(
      player1 = p1Reset,
      player2 = p2Reset,
      activePlayer = startingPlayer,
      setNumber = nextSetNum,
      status = GameStatus.InProgress
    )
    beginTurn(fresh, s"Set $nextSetNum started!", rng)

  def step(state: GameState, action: PlayerAction, rng: Random = new Random()): GameState =
    val active = state.currentPlayer
    val otherIndex = if state.activePlayer == 1 then 2 else 1

    action match
      case PlayerAction.Quit =>
        state.copy(status = GameStatus.MatchFinished(None), lastMessage = "Game quit.")

      case PlayerAction.PlayCard(idx) =>
        active.hand.playCard(idx) match
          case Some((card, remainingHand)) =>
            val updatedPlayer = active
              .copy(hand = remainingHand, playedCards = active.playedCards :+ card)
              .withUpdatedScore
            state
              .withUpdatedCurrentPlayer(updatedPlayer)
              .copy(lastMessage = s"${active.name} played $card (score: ${updatedPlayer.score}).")
          case None =>
            state.copy(lastMessage = "Invalid card number.")

      case PlayerAction.Stand =>
        if active.score > 20 then
          resolveSetWinner(state, Some(otherIndex), s"${active.name} busted with ${active.score}!")
        else
          val updated = active.copy(stood = true)
          val nextState = state.withUpdatedCurrentPlayer(updated)
          if nextState.player1.stood && nextState.player2.stood then
            val p1Score = nextState.player1.score
            val p2Score = nextState.player2.score
            if p1Score > p2Score then
              resolveSetWinner(nextState, Some(1), s"${nextState.player1.name} wins the set ($p1Score vs $p2Score)!")
            else if p2Score > p1Score then
              resolveSetWinner(nextState, Some(2), s"${nextState.player2.name} wins the set ($p2Score vs $p1Score)!")
            else
              resolveSetWinner(nextState, None, s"Set tied at $p1Score!")
          else
            beginTurn(nextState.switchTurn, s"${active.name} stands at ${updated.score}.", rng)

      case PlayerAction.EndTurn =>
        if active.score > 20 then
          resolveSetWinner(state, Some(otherIndex), s"${active.name} busted with ${active.score}!")
        else
          val nextTurnState =
            if state.player1.stood || state.player2.stood then state
            else state.switchTurn
          beginTurn(nextTurnState, s"${active.name} ended turn.", rng)

  @annotation.tailrec
  def loop(state: GameState): Unit =
    println(renderBoard(state))
    state.status match
      case GameStatus.MatchFinished(winner) =>
        println(s"Match finished! Winner: ${winner.getOrElse("None")}")
      case GameStatus.SetFinished(winner, reason) =>
        println(s"Set ${state.setNumber} finished: $reason (Winner: ${winner.getOrElse("Tie")})")
        loop(startNextSet(state))
      case GameStatus.InProgress =>
        print("> ")
        val line = Option(readLine()).getOrElse("quit")
        PlayerAction.parse(line) match
          case Some(action) => loop(step(state, action))
          case None         => loop(state.copy(lastMessage = "Unknown command. Try: play 1, end, stand, quit"))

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