package model

import model.CardType.{Minus, Plus}
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class HandSpec extends AnyWordSpec with Matchers {

  "A Hand" should {
    "start empty by default" in {
      val hand = Hand()

      hand.size.shouldEqual(0)
      hand.isEmpty.shouldEqual(true)
      hand.cards.shouldEqual(List.empty)
      hand.toString.shouldEqual("")
    }

    "expose size, cards, and formatted string for a list of cards" in {
      val c1 = Card(3, Plus)
      val c2 = Card(-1, Minus)
      val hand = Hand(List(c1, c2))

      hand.size.shouldEqual(2)
      hand.isEmpty.shouldEqual(false)
      hand.cards.shouldEqual(List(c1, c2))
      hand.toString.shouldEqual(s"${c1.toString} ${c2.toString}")
    }

    "add a card immutably via add and addCard" in {
      val c1 = Card(3, Plus)
      val c2 = Card(-1, Minus)
      val initial = Hand(List(c1))
      val updated = initial.add(c2)

      initial.size.shouldEqual(1)
      updated.cards.shouldEqual(List(c1, c2))
      updated.addCard(c1).cards.shouldEqual(List(c1, c2, c1))
    }

    "play a card by index and return both the played card and remaining hand" in {
      val c1 = Card(3, Plus)
      val c2 = Card(1, Minus)
      val hand = Hand(List(c1, c2))

      hand.playCard(0) should be(Some((c1, Hand(List(c2)))))
    }

    "return None when playing a card with an out-of-range index" in {
      val hand = Hand(List(Card(3, Plus)))

      hand.playCard(-1) should be(None)
      hand.playCard(1) should be(None)
    }
  }
}