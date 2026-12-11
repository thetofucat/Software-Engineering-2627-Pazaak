package model

import model.CardType.{Main, Minus, Plus}
import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec

class PlayerSpec extends AnyWordSpec:
  "A Player" when {
    "created with defaults" should {
      val player = Player("Anakin")

      "have expected initial values" in {
        player.name shouldEqual "Anakin"
        player.setsWon shouldEqual 0
        player.score shouldEqual 0
        player.playedCards shouldBe empty
        player.hand.isEmpty shouldBe true
        player.stood shouldBe false
      }
    }

    "calculating score from played cards" should {
      "sum Main and Plus cards and subtract Minus cards" in {
        val player = Player(
          name = "Ahsoka",
          playedCards = List(
            Card(10, Main),
            Card(4, Plus),
            Card(3, Minus)
          )
        )

        player.recalculateScore shouldEqual 11
        player.withUpdatedScore.score shouldEqual 11
      }
    }

    "producing a string representation" should {
      "include name, sets won, score and hand cards" in {
        val player = Player(
          name = "Alice",
          setsWon = 1,
          score = 15,
          hand = Hand(List(Card(3, Plus)))
        )

        player.toString shouldEqual "Spieler: Alice | Gewonnene Sätze: 1 | Punkte: 15\n Handkarten: +3"
      }
    }
  }