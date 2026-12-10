package model

import model.CardType.Main
import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec
import scala.util.Random

class MainDeckSpec extends AnyWordSpec:
  "MainDeck.standard" should {
    "create a 40-card deck with four copies of each Main card from 1 to 10" in {
      val deck = MainDeck.standard(new Random(42))

      deck.size shouldEqual 40
      deck.isEmpty shouldBe false
      deck.cards.forall(_.cardType == Main) shouldBe true

      for value <- 1 to 10 do
        deck.cards.count(_.value == value) shouldEqual 4
    }

    "shuffle deterministically when given the same Random seed" in {
      val deck1 = MainDeck.standard(new Random(99))
      val deck2 = MainDeck.standard(new Random(99))

      deck1 shouldEqual deck2
    }
  }