package model

import scala.util.Random

case class Deck(cards: List[Card]):
  def draw: Option[(Card, Deck)] =
    cards match
      case Nil          => None
      case head :: tail => Some((head, Deck(tail)))

  def shuffled(rng: Random = new Random()): Deck =
    Deck(rng.shuffle(cards))

  def isEmpty: Boolean = cards.isEmpty
  def size: Int = cards.length