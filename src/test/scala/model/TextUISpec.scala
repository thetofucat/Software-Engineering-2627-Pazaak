package view

import model.*
import model.CardType.{Main, Minus}
import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec
import scala.util.Random

class TextUISpec extends AnyWordSpec:
  "TextUI" when {
    "starting a turn with beginTurn" should {
      "automatically draw a main card and update the active player's score" in {
        val state = GameState(Player("P1"), Player("P2"))
        val next = TextUI.beginTurn(state, rng = new Random(42))

        next.player1.playedCards should have size 1
        next.player1.score shouldEqual next.player1.playedCards.head.value
      }

      "not draw again if the active player already stood" in {
        val state = GameState(Player("P1", stood = true), Player("P2"))
        TextUI.beginTurn(state, rng = new Random(42)) shouldEqual state
      }
    }

    "handling PlayCard" should {
      "set an invalid card message when index is out of range" in {
        val state = GameState(Player("P1", hand = Hand(List(Card(2, Minus)))), Player("P2"))
        val next = TextUI.step(state, PlayerAction.PlayCard(5), new Random(42))

        next.lastMessage should include("Invalid card number")
        next.player1.hand.size shouldEqual 1
      }
    }

    "handling Quit" should {
      "finish the match with no winner" in {
        val state = GameState(Player("P1"), Player("P2"))
        val next = TextUI.step(state, PlayerAction.Quit, new Random(42))

        next.status shouldEqual GameStatus.MatchFinished(None)
      }
    }

    "a player goes over 20" should {
      "allow lowering the score with a Minus hand card before ending turn or standing" in {
        val p1 = Player(
          name = "P1",
          playedCards = List(Card(10, Main), Card(8, Main), Card(5, Main)),
          hand = Hand(List(Card(3, Minus)))
        ).withUpdatedScore
        val state = GameState(p1, Player("P2"))

        p1.score shouldEqual 23
        TextUI.renderBoard(state) should include("OVER 20")

        val afterPlay = TextUI.step(state, PlayerAction.PlayCard(0), new Random(42))
        afterPlay.player1.score shouldEqual 20
        afterPlay.status shouldEqual GameStatus.InProgress
      }

      "bust the player if they end turn or stand while still over 20" in {
        val p1 = Player("P1", playedCards = List(Card(10, Main), Card(10, Main), Card(2, Main))).withUpdatedScore
        val state = GameState(p1, Player("P2"))

        val bustedEnd = TextUI.step(state, PlayerAction.EndTurn, new Random(42))
        bustedEnd.player2.setsWon shouldEqual 1
        bustedEnd.status shouldBe a[GameStatus.SetFinished]

        val bustedStand = TextUI.step(state, PlayerAction.Stand, new Random(42))
        bustedStand.player2.setsWon shouldEqual 1
      }
    }

    "both players stand under or at 20" should {
      "award the set to Player 1 and win the match at 3 sets" in {
        val p1 = Player("P1", setsWon = 2, playedCards = List(Card(10, Main), Card(10, Main)), stood = true).withUpdatedScore
        val p2 = Player("P2", setsWon = 1, playedCards = List(Card(10, Main), Card(8, Main))).withUpdatedScore
        val state = GameState(p1, p2, activePlayer = 2)

        val finished = TextUI.step(state, PlayerAction.Stand, new Random(42))
        finished.player1.setsWon shouldEqual 3
        finished.status shouldEqual GameStatus.MatchFinished(Some("P1"))
      }

      "award the set to Player 2 when Player 2 has the higher score" in {
        val p1 = Player("P1", playedCards = List(Card(10, Main), Card(7, Main)), stood = true).withUpdatedScore
        val p2 = Player("P2", playedCards = List(Card(10, Main), Card(9, Main))).withUpdatedScore
        val state = GameState(p1, p2, activePlayer = 2)

        val finished = TextUI.step(state, PlayerAction.Stand, new Random(42))
        finished.player2.setsWon shouldEqual 1
        finished.status shouldEqual GameStatus.SetFinished(Some("P2"), "P2 wins the set (19 vs 17)!")
      }

      "finish the set with no set point when scores are tied" in {
        val p1 = Player("P1", playedCards = List(Card(10, Main), Card(8, Main)), stood = true).withUpdatedScore
        val p2 = Player("P2", playedCards = List(Card(9, Main), Card(9, Main))).withUpdatedScore
        val state = GameState(p1, p2, activePlayer = 2)

        val finished = TextUI.step(state, PlayerAction.Stand, new Random(42))
        finished.player1.setsWon shouldEqual 0
        finished.player2.setsWon shouldEqual 0
        finished.status shouldEqual GameStatus.SetFinished(None, "Set tied at 18!")
      }
    }

    "starting the next set and rendering the board" should {
      "reset playedCards and stood status and render info messages" in {
        val p1 = Player("P1", playedCards = List(Card(10, Main)), stood = true).withUpdatedScore
        val p2 = Player("P2", playedCards = List(Card(8, Main)), stood = true).withUpdatedScore
        val state = GameState(p1, p2, setNumber = 1, lastMessage = "Set 1 finished!")

        val board = TextUI.renderBoard(state)
        board should include("Info: Set 1 finished!")

        val nextSet = TextUI.startNextSet(state, new Random(42))
        nextSet.setNumber shouldEqual 2
        nextSet.activePlayer shouldEqual 2
        nextSet.player2.stood shouldBe false
        nextSet.player2.playedCards should have size 1
      }
    }
  }