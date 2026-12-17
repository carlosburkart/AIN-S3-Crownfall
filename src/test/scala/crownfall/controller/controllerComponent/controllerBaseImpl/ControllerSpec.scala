package crownfall.controller.controllerComponent.controllerBaseImpl

import crownfall.controller.controllerComponent.Event
import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface
import crownfall.util.CountingObserver
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ControllerSpec extends AnyWordSpec with Matchers:

  "A Controller" should {

    "start with the given board" in {
      val board = BoardInterface.initial
      val controller = Controller(board, RatioDamage)
      controller.board should be(board)
    }

    "update the board after a valid move" in {
      val troop = Troop.create(1, Side.One, TroopKind.Knight)
      val start = Position(0, 1)
      val target = Position(0, 2)
      val board = BoardInterface(8, 8, Map(start -> troop))
      val controller = Controller(board, RatioDamage)
      controller.move(start, target)
      controller.board.troopAt(target) should be(Some(troop))
    }

    "keep the board after an invalid move" in {
      val troop = Troop.create(1, Side.One, TroopKind.Knight)
      val start = Position(0, 1)
      val target = Position(-1, 1)
      val board = BoardInterface(8, 8, Map(start -> troop))
      val controller = Controller(board, RatioDamage)
      controller.move(start, target)
      controller.board should be(board)
    }

    "return an error for an invalid move" in {
      val troop = Troop.create(1, Side.One, TroopKind.Knight)
      val start = Position(0, 1)
      val target = Position(-1, 1)
      val board = BoardInterface(8, 8, Map(start -> troop))
      val controller = Controller(board, RatioDamage)
      val result = controller.move(start, target)
      result.isErr should be(true)
    }

    "notify observers after a valid move" in {
      val observer = CountingObserver[Event]()
      val troop = Troop.create(1, Side.One, TroopKind.Knight)
      val start = Position(0, 1)
      val target = Position(0, 2)
      val board = BoardInterface(8, 8, Map(start -> troop))
      val controller = Controller(board, RatioDamage)
      controller.add(observer)
      controller.move(start, target)
      observer.count should be(1)
    }

    "not notify observers after an invalid move" in {
      val observer = CountingObserver[Event]()
      val troop = Troop.create(1, Side.One, TroopKind.Knight)
      val start = Position(0, 1)
      val target = Position(-1, 1)
      val board = BoardInterface(8, 8, Map(start -> troop))
      val controller = Controller(board, RatioDamage)
      controller.add(observer)
      controller.move(start, target)
      observer.count should be(0)
    }
  }