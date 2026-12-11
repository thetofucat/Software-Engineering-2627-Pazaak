package view

import controller.PlayerAction
import controller.PlayerAction.*

object PlayerActionView:
  def parse(input: String): Option[PlayerAction] =
    input.trim.toLowerCase.split("\\s+").toList match
      case List("end") | List("pass") | List("e") => Some(EndTurn)
      case List("stand") | List("s")              => Some(Stand)
      case List("quit") | List("q")               => Some(Quit)
      case List("play", idxStr) =>
        idxStr.toIntOption.map(idx => PlayCard(idx - 1))
      case _ => None
