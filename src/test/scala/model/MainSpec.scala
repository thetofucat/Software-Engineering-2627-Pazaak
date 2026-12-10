package view

import model.*
import model.CardType.Main
import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec

class MainSpec extends AnyWordSpec:
  "TextUI.renderBoard" should {
    "display both players, scores, and the current set number" in {
      val state = GameState(
        player1 = Player("Player 1", playedCards = List(Card(5, Main))).withUpdatedScore,
        player2 = Player("Player 2", playedCards = List(Card(8, Main))).withUpdatedScore
      )
      val board = TextUI.renderBoard(state)

      board.contains("Set 1") shouldBe true
      board.contains("Player 1") shouldBe true
      board.contains("Player 2") shouldBe true
      board.contains("Score: 5") shouldBe true
      board.contains("Score: 8") shouldBe true
    }
  }