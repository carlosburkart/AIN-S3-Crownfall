package crownfall.model.boardComponent.boardVectorImpl

import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class VectorBoardSpec extends AnyWordSpec with Matchers:

  "A VectorBoard" should {

    "not be created with rows of different length" in {
      an[IllegalArgumentException] should be thrownBy {
        VectorBoard(Vector(
          Vector(None, None),
          Vector(None)
        ))
      }
    }
  }