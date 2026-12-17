package crownfall.aview.tui

import crownfall.controller.controllerComponent.ControllerInterface
import crownfall.model.*
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class TuiMockSpec extends AnyWordSpec with Matchers with MockFactory:

  "A Tui with a mocked controller" should {

    "forward a move to the controller" in {
      val controller = mock[ControllerInterface]
      controller.move.expects(Position(0, 1), Position(0, 2))
        .returns(Err(GameError.OutOfRange)) // result doesn't matter
        .once()

      Tui(controller, ColorRenderer()).processInput("move A2 A3")
    }

    "call quit on the controller" in {
      val controller = mock[ControllerInterface]
      (() => controller.quit()).expects().once()
      val result = Tui(controller, ColorRenderer()).processInput("quit")
      result should be(false)
    }

    "not call the controller for an unknown command" in {
      val controller = mock[ControllerInterface]
      val result = Tui(controller, ColorRenderer()).processInput("invalid")
      result should be(true)
    }
  }