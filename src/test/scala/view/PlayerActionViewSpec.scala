package view

import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec
import controller.PlayerAction

class PlayerActionViewSpec extends AnyWordSpec:
  "PlayerAction.parse" should {
    "parse end/pass/e commands into EndTurn" in {
      PlayerActionView.parse("end") shouldBe Some(PlayerAction.EndTurn)
      PlayerActionView.parse("  PASS ") shouldBe Some(PlayerAction.EndTurn)
      PlayerActionView.parse("e") shouldBe Some(PlayerAction.EndTurn)
    }

    "parse stand/s commands into Stand" in {
      PlayerActionView.parse("stand") shouldBe Some(PlayerAction.Stand)
      PlayerActionView.parse("S") shouldBe Some(PlayerAction.Stand)
    }

    "parse quit/q commands into Quit" in {
      PlayerActionView.parse("quit") shouldBe Some(PlayerAction.Quit)
      PlayerActionView.parse(" q ") shouldBe Some(PlayerAction.Quit)
    }

    "parse play <1-based index> into 0-based PlayCard" in {
      PlayerActionView.parse("play 1") shouldBe Some(PlayerAction.PlayCard(0))
      PlayerActionView.parse("PLAY 3") shouldBe Some(PlayerAction.PlayCard(2))
    }

    "return None for invalid or incomplete commands" in {
      PlayerActionView.parse("") shouldBe None
      PlayerActionView.parse("play") shouldBe None
      PlayerActionView.parse("play abc") shouldBe None
      PlayerActionView.parse("jump") shouldBe None
    }
  }