package crownfall

import com.google.inject.Guice
import crownfall.aview.tui.{ColorRenderer, Renderer}
import crownfall.controller.controllerComponent.ControllerInterface
import crownfall.model.boardComponent.BoardInterface
import net.codingwell.scalaguice.InjectorExtensions.*
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class CrownfallModuleSpec extends AnyWordSpec with Matchers:

  private val injector = Guice.createInjector(CrownfallModule())

  "The Crownfall module" should {

    "provide a controller" in {
      val controller = injector.instance[ControllerInterface]
      controller should not be null
    }

    "always provide the same controller" in {
      val controller1 = injector.instance[ControllerInterface]
      val controller2 = injector.instance[ControllerInterface]
      controller1 should be theSameInstanceAs(controller2)
    }

    "start the controller with the initial board" in {
      val controller = injector.instance[ControllerInterface]
      controller.board should be(BoardInterface.initial)
    }

    "provide a renderer for the text interface" in {
      val renderer = injector.instance[Renderer]
      renderer shouldBe a [ColorRenderer]
    }
  }