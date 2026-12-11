package model

import model.CardType.Main
import scala.util.Random

// FP vs Java: `object` = a singleton, the Scala replacement for a Java class that only
// holds static methods (a "utility class"). No `new MainDeck()` — just `MainDeck.standard`.
object MainDeck:
  // FP vs Java: higher-order functions replace loops.
  // `(1 to 10).toList.flatMap(value => List.fill(4)(Card(value, Main)))` reads declaratively:
  // "for each value 1..10, produce four copies of that card, and flatten the result."
  // Java equivalent: a nested for-loop with `list.add(...)` and a mutable result list.
  def standard(rng: Random = new Random()): Deck =
    val baseCards = (1 to 10).toList.flatMap(value => List.fill(4)(Card(value, Main)))
    Deck(baseCards).shuffled(rng)

  // The 40-card main deck is never empty, so `.draw.get` is safe here (unwrapping Option).
  def draw(rng: Random = new Random()): Card =
    standard(rng).draw.get._1
