package model

import org.scalatest.matchers.should.Matchers.*
import org.scalatest.wordspec.AnyWordSpec
import scala.util.Random

class SideDeckPresetSpec extends AnyWordSpec:
  "A SideDeckPreset" should {
    "expose readable labels for each preset" in {
      SideDeckPreset.Balanced.label should include("Balanced")
      SideDeckPreset.Aggressive.label should include("Aggressive")
      SideDeckPreset.Defensive.label should include("Defensive")
      SideDeckPreset.RandomPreset.label shouldEqual "Random"
    }

    "create 4-card decks for the fixed presets" in {
      val balanced = SideDeckPreset.createDeck(SideDeckPreset.Balanced)
      val aggressive = SideDeckPreset.createDeck(SideDeckPreset.Aggressive)
      val defensive = SideDeckPreset.createDeck(SideDeckPreset.Defensive)

      balanced.size shouldEqual 4
      balanced.cards.forall(_.isHandCard) shouldBe true

      aggressive.size shouldEqual 4
      aggressive.cards.forall(_.isHandCard) shouldBe true

      defensive.size shouldEqual 4
      defensive.cards.forall(_.isHandCard) shouldBe true
    }

    "create a 4-card deck deterministically for RandomPreset with a seeded Random" in {
      val deck1 = SideDeckPreset.createDeck(SideDeckPreset.RandomPreset, new Random(123))
      val deck2 = SideDeckPreset.createDeck(SideDeckPreset.RandomPreset, new Random(123))

      deck1.size shouldEqual 4
      deck1 shouldEqual deck2
      deck1.cards.forall(_.isHandCard) shouldBe true
    }
  }