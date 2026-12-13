package crownfall.aview.gui

import crownfall.model.*
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class IsoProjectionSpec extends AnyWordSpec with Matchers:
  
  private val projection = IsoProjection(8, 8, 1)
  private val projectionX2 = IsoProjection(8, 8, 2)
  
  "A projection" should {
    
    "place the back corner field at the top" in {
      val a8 = Position(0, 7)
      projection.toScreen(a8) should be(ScreenPoint(224, 0))
    }

    "place the left corner field at the left edge" in {
      val a1 = Position(0, 0)
      projection.toScreen(a1) should be(ScreenPoint(0, 112))
    }

    "place the front corner field at the bottom" in {
      val h1 = Position(7, 0)
      projection.toScreen(h1) should be(ScreenPoint(224, 224))
    }

    "place the right corner field at the right edge" in {
      val h8 = Position(7, 7)
      projection.toScreen(h8) should be(ScreenPoint(448, 112))
    }

    "double all coordinates with scale 2" in {
      val h1 = Position(7, 0)
      projectionX2.toScreen(h1) should be(ScreenPoint(448, 448))
    }

    "place a troop with its feet on the center of its tile" in {
      val a1 = Position(0, 0)
      projection.troopToScreen(a1) should be(ScreenPoint(0, 80))
    }

    "place a troop with its feet on the center of its tile with scale 2" in {
      val a1 = Position(0, 0)
      projectionX2.troopToScreen(a1) should be(ScreenPoint(0, 160))
    }
  }