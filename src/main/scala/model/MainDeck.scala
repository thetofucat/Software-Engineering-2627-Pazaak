package model

import model.CardType.Main
import scala.util.Random

object MainDeck:
  def standard(rng: Random = new Random()): Deck =
    val baseCards =
      for
        value <- (1 to 10).toList
        _     <- 1 to 4
      yield Card(value, Main)
    Deck(baseCards).shuffled(rng)

  def draw(rng: Random = new Random()): Card =
    standard(rng).draw.get._1