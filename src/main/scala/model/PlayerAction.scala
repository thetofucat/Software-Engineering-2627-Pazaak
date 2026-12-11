package model

// FP vs Java: enum cases can carry data.
// `PlayCard(handIndex)` holds an Int — a Java enum can't do this; you'd need a separate
// class per action type (or a switch over magic strings).
enum PlayerAction:
  case EndTurn
  case PlayCard(handIndex: Int)
  case Stand
  case Quit

object PlayerAction:
  // FP vs Java: a pure function returning Option (no null, no exceptions).
  // Parsing a string into an action returns Some(action) or None — both outcomes are
  // explicit and must be handled by the caller (see the loop in Main.scala).
  def parse(input: String): Option[PlayerAction] =
    // `match` with `|` (alternatives) replaces a Java switch with fall-through cases.
    // Each `case` binds a pattern; the compiler warns if matching isn't exhaustive.
    input.trim.toLowerCase.split("\\s+").toList match
      case List("end") | List("pass") | List("e") => Some(EndTurn)
      case List("stand") | List("s")              => Some(Stand)
      case List("quit") | List("q")               => Some(Quit)
      case List("play", idxStr) =>
        // `toIntOption` returns Option[Int]: Some(n) for a number, None otherwise.
        // `map` only runs when it's Some — so "play abc" safely becomes None.
        // (user types a 1-based index; we convert to 0-based with idx - 1)
        idxStr.toIntOption.map(idx => PlayCard(idx - 1))
      case _ => None
