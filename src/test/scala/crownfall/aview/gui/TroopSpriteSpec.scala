package crownfall.aview.gui

import crownfall.model.*
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class TroopSpriteSpec extends AnyWordSpec with Matchers:

  "A Troop sprite" should {

    "use the back view in the first team color for side one" in {
      val troop = Troop.create(1, Side.One, TroopKind.Knight)
      val imgPath = "/troops/knight_white_reversed.png"
      TroopSprite.path(troop, TeamColors()) should be(imgPath)
    }

    "use the front view in the second team color for side two" in {
      val troop = Troop.create(2, Side.Two, TroopKind.Archer)
      val imgPath = "/troops/archer_red.png"
      TroopSprite.path(troop, TeamColors()) should be(imgPath)
    }

    "keep the back view for side one when the colors are changed" in {
      val troop = Troop.create(3, Side.One, TroopKind.Mage)
      val imgPath = "/troops/mage_red_reversed.png"
      TroopSprite.path(troop, TeamColors(TeamColor.Red, TeamColor.White)) should be(imgPath)
    }
  }