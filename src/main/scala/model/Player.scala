package model

import model.CardType.{Main, Minus, Plus}

case class Player(
                   name: String,
                   setsWon: Int = 0,
                   score: Int = 0,
                   playedCards: List[Card] = List.empty,
                   hand: Hand = Hand(),
                   stood: Boolean = false
                 ):
  def recalculateScore: Int =
    playedCards.map { card =>
      card.cardType match
        case Main | Plus => card.value
        case Minus       => -card.value
    }.sum

  def withUpdatedScore: Player =
    copy(score = recalculateScore)

  override def toString: String =
    s"Spieler: $name | Gewonnene Sätze: $setsWon | Punkte: $score\n Handkarten: ${hand.toString}"