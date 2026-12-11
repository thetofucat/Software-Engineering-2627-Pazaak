package model

// FP vs Java: *default parameters* replace constructor overloads.
// In Java you'd write several constructors to cover "name only", "name + setsWon",
// "name + setsWon + score", etc. Here a single constructor with defaults covers all of
// them — `Player("Alice")` and `Player("Alice", setsWon = 2)` use the same definition.
case class Player(
                   name: String,
                   setsWon: Int = 0,
                   score: Int = 0,
                   playedCards: List[Card] = List.empty,
                   hand: Hand = Hand(),
                   stood: Boolean = false
                 ):
  // FP vs Java: a value *derived* from data, not a field you must keep in sync.
  // In Java you'd store `score` and call setScore() everywhere after changing cards —
  // a classic source of bugs when someone forgets to update it.
  // Here `score` is recomputed on demand from `playedCards`, so it can never drift.
  def recalculateScore: Int =
    playedCards.map(_.scoreValue).sum   // map + sum: no loop, no mutable accumulator

  // FP vs Java: `copy(...)` is the immutable alternative to a setter.
  // Java:  player.setScore(x)  — mutates the object.
  // Scala: player.copy(score = x) — returns a NEW object, original untouched.
  def withUpdatedScore: Player =
    copy(score = recalculateScore)

  override def toString: String =
    s"Spieler: $name | Gewonnene Sätze: $setsWon | Punkte: $score\n Handkarten: ${hand.toString}"
