package model

import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec

class PlayerActionSpec extends AnyWordSpec:
  "PlayerAction.parse" should {
    "parse end/pass/e commands into EndTurn" in {
      PlayerAction.parse("end") shouldBe Some(PlayerAction.EndTurn)
      PlayerAction.parse("  PASS ") shouldBe Some(PlayerAction.EndTurn)
      PlayerAction.parse("e") shouldBe Some(PlayerAction.EndTurn)
    }

    "parse stand/s commands into Stand" in {
      PlayerAction.parse("stand") shouldBe Some(PlayerAction.Stand)
      PlayerAction.parse("S") shouldBe Some(PlayerAction.Stand)
    }

    "parse quit/q commands into Quit" in {
      PlayerAction.parse("quit") shouldBe Some(PlayerAction.Quit)
      PlayerAction.parse(" q ") shouldBe Some(PlayerAction.Quit)
    }

    "parse play <1-based index> into 0-based PlayCard" in {
      PlayerAction.parse("play 1") shouldBe Some(PlayerAction.PlayCard(0))
      PlayerAction.parse("PLAY 3") shouldBe Some(PlayerAction.PlayCard(2))
    }

    "return None for invalid or incomplete commands" in {
      PlayerAction.parse("") shouldBe None
      PlayerAction.parse("play") shouldBe None
      PlayerAction.parse("play abc") shouldBe None
      PlayerAction.parse("jump") shouldBe None
    }
  }