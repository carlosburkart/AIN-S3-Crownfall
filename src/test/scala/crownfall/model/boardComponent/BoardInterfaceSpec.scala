package crownfall.model.boardComponent

import crownfall.model.*
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

/** Tests the factory of the board component, independent of the implementation it picks. */
class BoardInterfaceSpec extends AnyWordSpec with Matchers:

  def troopsOn(board: BoardInterface): Seq[(Position, Troop)] =
    for
      col <- 0 until board.cols
      row <- 0 until board.rows
      pos = Position(col, row)
      troop <- board.troopAt(pos)
    yield (pos, troop)

  "The board factory" should {

    "create a board with the given size and troops" in {
      val pos = Position(2, 1)
      val troop = Troop.create(1, Side.One, TroopKind.Knight)
      val board = BoardInterface(4, 3, Map(pos -> troop))
      board.cols should be(4)
      board.rows should be(3)
      board.troopAt(pos) should be(Some(troop))
    }
  }

  "The initial board" should {

    "use the classic 8 x 8 setup" in {
      val board = BoardInterface.initial
      board.cols should be(8)
      board.rows should be(8)
      troopsOn(board).size should be(BoardVariations.classic.troops.size)
    }

    "have troops on both sides" in {
      val board = BoardInterface.initial
      board.hasTroops(Side.One) should be(true)
      board.hasTroops(Side.Two) should be(true)
    }

    "be mirrored between both sides" in {
      val board = BoardInterface.initial
      for (pos, troop) <- troopsOn(board) do
        val mirroredRow = board.rows - (1 + pos.row)
        val mirroredPos = Position(pos.col, mirroredRow)
        val mirrored = board.troopAt(mirroredPos)
        mirrored.map(other => other.kind) should be(Some(troop.kind))
        mirrored.map(other => other.owner) should be(Some(troop.owner.opponent))
    }

    "give every troop a unique id" in {
      val board = BoardInterface.initial
      val ids = troopsOn(board).map((_, troop) => troop.id)
      ids.size should be(ids.toSet.size)
    }
  }