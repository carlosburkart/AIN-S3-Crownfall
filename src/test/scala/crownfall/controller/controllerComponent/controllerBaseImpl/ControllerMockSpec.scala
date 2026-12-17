package crownfall.controller.controllerComponent.controllerBaseImpl

import crownfall.model.boardComponent.BoardInterface
import crownfall.model.*
import org.scalamock.scalatest.MockFactory
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class ControllerMockSpec extends AnyWordSpec with Matchers with MockFactory:

  "A controller with a mocked board" should {

    "not remember a move that the board rejects" in {
      val from = Position(1, 1)
      val to = Position(1, 2)
      val troop = Troop.create(1, Side.One, TroopKind.Knight)
      val board = mock[BoardInterface]
      board.troopAt.expects(from).returns(Some(troop)).anyNumberOfTimes()
      board.move.expects(from, to).returns(Err(GameError.OutOfBounds)).once()
      val controller = Controller(board, RatioDamage)

      val moveResult = controller.move(from, to)
      moveResult should be(Err(GameError.OutOfBounds))

      controller.history should be(Nil)

      controller.board should be theSameInstanceAs board    }
  }