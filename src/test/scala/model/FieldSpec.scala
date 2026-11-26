package model

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class FieldSpec extends AnyWordSpec with Matchers {

  "A Field" should {
    "render both players with sets won and score" in {
      val p1 = Player(name = "Alice", setsWon = 1, score = 18)
      val p2 = Player(name = "Bob", setsWon = 2, score = 20)
      val field = Field(p1, p2)

      field.render.shouldEqual("Alice (1/3, Score: 18) VS Bob (2/3, Score: 20)")
    }

    "default setsWon and score to 0 when creating players with only names" in {
      val p1 = Player("Player 1")
      val p2 = Player("Player 2")
      val field = Field(p1, p2)

      field.render.shouldEqual("Player 1 (0/3, Score: 0) VS Player 2 (0/3, Score: 0)")
    }
  }
}