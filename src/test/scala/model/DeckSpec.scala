package model

import model.CardType.Main
import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec
import scala.util.Random

class DeckSpec extends AnyWordSpec:
  "A Deck" should {
    "report size and emptiness accurately and draw cards in order" in {
      val emptyDeck = Deck(Nil)
      emptyDeck.isEmpty shouldBe true
      emptyDeck.size shouldEqual 0
      emptyDeck.draw shouldBe None

      val c1 = Card(4, Main)
      val c2 = Card(7, Main)
      val deck = Deck(List(c1, c2))
      deck.isEmpty shouldBe false
      deck.size shouldEqual 2

      val Some((drawn, rest)) = deck.draw: @unchecked
      drawn shouldEqual c1
      rest.size shouldEqual 1
    }

    "shuffle deterministically with a seeded Random" in {
      val cards = (1 to 10).toList.map(Card(_, Main))
      Deck(cards).shuffled(new Random(123)) shouldEqual Deck(cards).shuffled(new Random(123))
    }

    "shuffle with the default Random when none is provided" in {
      val deck = Deck((1 to 10).toList.map(Card(_, Main)))
      deck.shuffled().size shouldEqual 10
    }
  }