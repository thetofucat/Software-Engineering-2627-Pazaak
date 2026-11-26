package model
import model.{drawEmptyPazaakBoard, runGame}
import org.scalatest.wordspec.AnyWordSpec
import org.scalatest.matchers.should.Matchers.*


class MainSpec extends AnyWordSpec {
  "Main" should {
    "draw an empty Pazaak board with both players" in {
      val board = drawEmptyPazaakBoard()
      board should include("PLAYER 1")
      board should include("PLAYER 2")
    }

    "run runGame without crashing" in {
      noException should be thrownBy runGame()
    }
  }
}