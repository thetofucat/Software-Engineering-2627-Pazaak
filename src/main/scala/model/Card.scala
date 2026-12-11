package model

import model.CardType.{Main, Minus, Plus}

// FP vs Java: an `enum` here is an *Algebraic Data Type (ADT)*.
// A Java enum is just a fixed set of constants with no data. Scala 3 enums can do the
// same, but they can ALSO carry data (see GameStatus.SetFinished(winner, reason) in
// GameState.scala). Here it's the simple form: three fixed "kinds" of card.
enum CardType:
  case Main, Plus, Minus

// FP vs Java: `case class` = immutable *value* type.
// In Java you'd write a POJO: private fields, a constructor, getters, equals(), hashCode()
// and toString() — dozens of lines of boilerplate. Scala generates all of that for you,
// plus two extras Java can't express:
//   * `copy(...)`        — "return a changed copy" (immutable update, see Player.scala)
//   * pattern matching   — destructure it in a `match` (see scoreValue below)
case class Card(value:Int, cardType:CardType) {
  def isHandCard: Boolean = cardType != Main

  // FP vs Java: pattern matching replaces if/else chains and `instanceof`.
  // Java:  if (cardType == MINUS) return -value; else return value;
  // Scala: a `match` is exhaustive — the compiler *errors* if you forget a case,
  //        which is impossible to guarantee with Java if/else chains.
  def scoreValue: Int = cardType match {
    case Minus => -value
    case _     => value
  }

  // FP vs Java: string interpolation (s"...$value") replaces Java's
  // "..." + value or String.format(...).
  override def toString: String = cardType match {
    case Plus => s"+$value"
    case Minus => s"-$value"
    case Main => s"$value"
  }
}
