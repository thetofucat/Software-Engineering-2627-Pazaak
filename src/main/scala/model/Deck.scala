package model

import scala.util.Random


case class Deck(cards: List[Card]):
  def draw: Option[(Card, Deck)] =
    cards match
      case Nil          => None                          // empty deck → no card to draw
      case topCard :: remainingCards => Some((topCard, Deck(remainingCards)))      // card + the remaining deck

  // `rng` is a parameter with a default — injected for testability (see Main.scala).
  def shuffled(rng: Random = new Random()): Deck =
    Deck(rng.shuffle(cards))

  def isEmpty: Boolean = cards.isEmpty
  def size: Int = cards.length
