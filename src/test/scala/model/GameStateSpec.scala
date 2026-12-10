package model

import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec

class GameStateSpec extends AnyWordSpec:
  "A GameState" when {
    val p1 = Player("Alice", score = 15)
    val p2 = Player("Bob", score = 18)
    val state = GameState(p1, p2)

    "initialized" should {
      "have player 1 as currentPlayer and status InProgress" in {
        state.currentPlayer shouldEqual p1
        state.activePlayer shouldEqual 1
        state.setNumber shouldEqual 1
        state.status shouldEqual GameStatus.InProgress
      }
    }

    "switching turns" should {
      "toggle activePlayer between 1 and 2" in {
        val next = state.switchTurn
        next.activePlayer shouldEqual 2
        next.currentPlayer shouldEqual p2

        val back = next.switchTurn
        back.activePlayer shouldEqual 1
        back.currentPlayer shouldEqual p1
      }
    }

    "updating the current player" should {
      "update player1 when activePlayer is 1" in {
        val updatedP1 = p1.copy(score = 20)
        val next = state.withUpdatedCurrentPlayer(updatedP1)
        next.player1 shouldEqual updatedP1
        next.player2 shouldEqual p2
      }

      "update player2 when activePlayer is 2" in {
        val p2Turn = state.switchTurn
        val updatedP2 = p2.copy(score = 20)
        val next = p2Turn.withUpdatedCurrentPlayer(updatedP2)
        next.player2 shouldEqual updatedP2
        next.player1 shouldEqual p1
      }
    }
  }