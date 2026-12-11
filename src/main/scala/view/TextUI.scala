package view

import model.*
import controller.GameController

import scala.io.StdIn.readLine


object TextUI:
  def renderBoard(state: GameState): String =
    val active  = state.currentPlayer
    val warning = if active.score > GameController.TargetScore then " [OVER 20 - play a '-' card or bust!]" else ""
    val info    = if state.lastMessage.nonEmpty then s"Info: ${state.lastMessage}\n" else ""
    // Each line starts with `|` which is
    // removed. The `|` is only a source-code marker, not part of the output.
    s"""|=== Set ${state.setNumber} | Active: ${active.name}$warning ===
        |${playerLine(state.player1)}
        |  Board: ${state.player1.playedCards.mkString(" ")}
        |${playerLine(state.player2)}
        |  Board: ${state.player2.playedCards.mkString(" ")}
        |${active.name} Hand: ${active.hand}
        |${info}Commands: [play <1..n>] [end] [stand] [quit]""".stripMargin

  private def playerLine(p: Player): String =
    s"${p.name} | Sets: ${p.setsWon}/${GameController.SetsToWin} | Score: ${p.score} | Stood: ${p.stood}"

  @annotation.tailrec
  def loop(state: GameState): Unit =
    println(renderBoard(state))          
    state.status match
      case GameStatus.MatchFinished(winner) =>
        println(s"Match finished! Winner: ${winner.getOrElse("None")}")
      case GameStatus.SetFinished(winner, reason) =>
        println(s"Set ${state.setNumber} finished: $reason (Winner: ${winner.getOrElse("Tie")})")
        loop(GameController.startNextSet(state))        // tail call: start the next set and continue
      case GameStatus.InProgress =>
        print("> ")
        PlayerActionView.parse(Option(readLine()).getOrElse("quit")) match
          case Some(action) => loop(GameController.step(state, action))   // valid command → apply it
          case None         => loop(state.copy(lastMessage = "Unknown command. Try: play 1, end, stand, quit"))

  

// The entry point (`sbt run` calls this). Builds the two players' hands, draws the first
// card, and hands control to the interactive loop.
@main def runGame(): Unit =
  val p1Hand = Hand(SideDeckPreset.createDeck(SideDeckPreset.Balanced).cards)
  val p2Hand = Hand(SideDeckPreset.createDeck(SideDeckPreset.Aggressive).cards)
  val initial = GameController.beginTurn(
    GameState(
      player1 = Player("Player 1", hand = p1Hand),
      player2 = Player("Player 2", hand = p2Hand)
    ),
    "Match started!"
  )
  TextUI.loop(initial)
