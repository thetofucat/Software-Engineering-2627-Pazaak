package model


enum PlayerAction:
  case EndTurn
  case PlayCard(handIndex: Int)
  case Stand
  case Quit

object PlayerAction:
  def parse(input: String): Option[PlayerAction] =
    input.trim.toLowerCase.split("\\s+").toList match
      case List("end") | List("pass") | List("e") => Some(EndTurn)
      case List("stand") | List("s")              => Some(Stand)
      case List("quit") | List("q")               => Some(Quit)
      case List("play", idxStr) =>
        idxStr.toIntOption.map(idx => PlayCard(idx - 1))
      case _ => None
