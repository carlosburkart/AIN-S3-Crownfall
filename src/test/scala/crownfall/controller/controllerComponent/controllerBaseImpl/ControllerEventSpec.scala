package crownfall.controller.controllerComponent.controllerBaseImpl

import crownfall.controller.controllerComponent.Event
import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface
import crownfall.util.CountingObserver
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ControllerEventSpec extends AnyWordSpec with Matchers:

  private val knightPos = Position(0, 1)
  private val knight = Troop.create(1, Side.One, TroopKind.Knight)
  private val enemy  = Troop.create(2, Side.Two, TroopKind.Knight)
  private def board = BoardInterface(8, 8, Map(knightPos -> knight, Position(7, 7) -> enemy))

  "A Controller" should {

    "send BoardChanged after a valid move" in {
      val observer = CountingObserver[Event]()
      val controller = Controller(board, RatioDamage)
      controller.add(observer)
      controller.move(knightPos, Position(0, 2))
      observer.events should be(List(Event.BoardChanged))
    }

    "send BoardChanged after undo and redo" in {
      val observer = CountingObserver[Event]()
      val controller = Controller(board, RatioDamage)
      controller.move(knightPos, Position(0, 2))
      controller.add(observer)
      controller.undo()
      controller.redo()
      observer.events should be(List(Event.BoardChanged, Event.BoardChanged))
    }

    "send Quit to all observers when the game is quit" in {
      val first = CountingObserver[Event]()
      val second = CountingObserver[Event]()
      val controller = Controller(board, RatioDamage)
      controller.add(first)
      controller.add(second)
      controller.quit()
      first.events should be(List(Event.Quit))
      second.events should be(List(Event.Quit))
    }
  }