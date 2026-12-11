package model

import scala.util.Random

// FP vs Java: a generic deck as an immutable list of cards.
// `draw` returns a NEW deck without the top card — it does not remove from `this`.
case class Deck(cards: List[Card]):
  // FP vs Java: pattern matching on lists.
  // `Nil`            = the empty list.
  // `head :: tail`   = "cons" pattern: first element (`head`) and the rest (`tail`).
  // Java equivalent: if (cards.isEmpty()) ... else { cards.get(0); cards.subList(1, n); }
  // The Scala version deconstructs the list in one line, exhaustively and safely.
  def draw: Option[(Card, Deck)] =
    cards match
      case Nil          => None                          // empty deck → no card to draw
      case head :: tail => Some((head, Deck(tail)))      // card + the remaining deck

  // `rng` is a parameter with a default — injected for testability (see Main.scala).
  def shuffled(rng: Random = new Random()): Deck =
    Deck(rng.shuffle(cards))

  def isEmpty: Boolean = cards.isEmpty
  def size: Int = cards.length
