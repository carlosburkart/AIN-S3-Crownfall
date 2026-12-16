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
      projection.spriteToScreen(a1) should be(ScreenPoint(0, 80))
    }

    "place a troop with its feet on the center of its tile with scale 2" in {
      val a1 = Position(0, 0)
      projectionX2.spriteToScreen(a1) should be(ScreenPoint(0, 160))
    }
  }

  "A projection asked for the field under a click" should {

    "find the field whose tile center was clicked" in {
      val a1 = Position(0, 0)
      val middle = ScreenPoint(32, 128)
      projection.toBoard(middle.x, middle.y) should be(Some(a1))
    }

    "find the field in the far right corner" in {
      val h8 = Position(7, 7)
      val middle = ScreenPoint(480, 128)
      projection.toBoard(middle.x, middle.y) should be(Some(h8))
    }

    "find no field for a click beside the board" in {
      val outside = ScreenPoint(0, 0)
      projection.toBoard(outside.x, outside.y) should be(None)
    }

    "find the same field again for every tile center" in {
      for
        col <- 0 until projection.cols
        row <- 0 until projection.rows
      do
        val pos = Position(col, row)
        val scrP = projection.toScreen(pos)
        val middle = ScreenPoint(scrP.x + 32, scrP.y + 16)
        projection.toBoard(middle.x, middle.y) should be(Some(pos))
    }
  }

  "A projection asked for the outline of a field" should {

    "return the four corners of the tile surface" in {
      val a1 = Position(0, 0)
      val corners = Seq(ScreenPoint(32, 112), ScreenPoint(64, 128), ScreenPoint(32, 144), ScreenPoint(0, 128))
      projection.diamond(a1) should be(corners)
    }

    "return the four corners of the tile surface with scale 2" in {
      val a1 = Position(0, 0)
      val corners = Seq(ScreenPoint(64, 224), ScreenPoint(128, 256), ScreenPoint(64, 288), ScreenPoint(0, 256))
      projectionX2.diamond(a1) should be(corners)
    }
  }