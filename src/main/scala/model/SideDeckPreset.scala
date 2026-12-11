package model

import model.CardType.{Minus, Plus}
import scala.util.Random


enum SideDeckPreset(val label: String):
  case Balanced extends SideDeckPreset("Balanced (+2, +3, -2, -3)")
  case Aggressive extends SideDeckPreset("Aggressive (+4, +5, -1, -2)")
  case Defensive extends SideDeckPreset("Defensive (+1, +2, -3, -4)")
  case RandomPreset extends SideDeckPreset("Random")

object SideDeckPreset:
  private val pool: List[Card] = List(
    Card(1, Plus), Card(2, Plus), Card(3, Plus), Card(4, Plus), Card(5, Plus),
    Card(1, Minus), Card(2, Minus), Card(3, Minus), Card(4, Minus), Card(5, Minus)
  )
  
  def createDeck(preset: SideDeckPreset, rng: Random = new Random()): Deck =
    preset match
      case Balanced =>
        Deck(List(Card(2, Plus), Card(3, Plus), Card(2, Minus), Card(3, Minus)))
      case Aggressive =>
        Deck(List(Card(4, Plus), Card(5, Plus), Card(1, Minus), Card(2, Minus)))
      case Defensive =>
        Deck(List(Card(1, Plus), Card(2, Plus), Card(3, Minus), Card(4, Minus)))
      case RandomPreset =>
        Deck(rng.shuffle(pool).take(4))
