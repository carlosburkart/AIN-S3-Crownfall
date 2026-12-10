package crownfall.model.boardComponent.boardBaseImpl

import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface
import org.scalatest.matchers.should.Matchers
import org.scalatest.wordspec.AnyWordSpec

class BoardSpec extends AnyWordSpec with Matchers:

  def troopsOn(board: BoardInterface): Seq[(Position, Troop)] =
    for
      col <- 0 until board.cols
      row <- 0 until board.rows
      pos = Position(col, row)
      troop <- board.troopAt(pos)
    yield (pos, troop)
    
  "A Board" should {

    "recognize positions inside its bounds" in {
      val board = Board(8, 8, Map())
      for pos <- List(Position(0, 0), Position(7, 7), Position(0, 7), Position(7, 0)) do
        board.isInside(pos) should be(true)
    }

    "recognize positions outside its bound" in {
      val board = Board(8, 8, Map())
      for pos <- List(Position(-1, 0), Position(0, -1), Position(8, 0), Position(0, 8)) do
        board.isInside(pos) should be(false)
    }

    "return no troop for an empty field" in {
      val troop = Troop(1, Side.One, TroopKind.Knight, 10)
      val occupied = Position(3, 5)
      val empty = Position(2, 4)
      val board = Board(8, 8, Map(occupied -> troop))
      board.troopAt(empty) should be(None)
    }

    "return the troop standing on a field" in {
      val troop = Troop(1, Side.One, TroopKind.Knight, 10)
      val pos = Position(3, 5)
      val board = Board(8, 8, Map(pos -> troop))
      board.troopAt(pos) should be(Some(troop))
    }

    "not be created without columns or rows" in {
      an[IllegalArgumentException] should be thrownBy {
        Board(0, 8, Map())
      }
      an[IllegalArgumentException] should be thrownBy {
        Board(8, 0, Map())
      }
    }

    "not be created with troops outside its bounds" in {
      val troop = Troop(1, Side.One, TroopKind.Knight, 10)
      val outside = Position(20, 20)
      an[IllegalArgumentException] should be thrownBy {
        Board(8, 8, Map(outside -> troop))
      }
    }

    "move a troop to a free field" in {
      val posStart = Position(3, 5)
      val posEnd = Position(3, 6)
      val troop = Troop.create(1, Side.One, TroopKind.Archer)
      val board = Board(8, 8, Map(posStart -> troop))
      val result = board.move(posStart, posEnd)
      val expectedBoard = Board(8, 8, Map(posEnd -> troop))
      result should be(Ok(expectedBoard))
    }

    "not move a troop from an empty field" in {
      val occupied = Position(3, 5)
      val empty = Position(2, 3)
      val target = Position(3, 3)
      val troop = Troop.create(1, Side.One, TroopKind.Archer)
      val board = Board(8, 8, Map(occupied -> troop))
      val result = board.move(empty, target)
      result should be(Err(GameError.NoTroopThere))
    }

    "not move a troop outside the board" in {
      val start = Position(0, 0)
      val target = Position(-1, 0)
      val troop = Troop.create(1, Side.One, TroopKind.Archer)
      val board = Board(8, 8, Map(start -> troop))
      val result = board.move(start, target)
      result should be(Err(GameError.OutOfBounds))
    }

    "not move a troop on an occupied field" in {
      val posMover = Position(3, 5)
      val posBlocker = Position(4, 5)
      val mover = Troop.create(1, Side.One, TroopKind.Knight)
      val blocker = Troop.create(2, Side.One, TroopKind.Knight)
      val board = Board(8, 8, Map(posMover -> mover, posBlocker -> blocker))
      val result = board.move(posMover, posBlocker)
      result should be(Err(GameError.FieldOccupied))
    }

    "not move a troop further than its movement" in {
      val start = Position(3, 5)
      val target = Position(5, 5)
      val troop = Troop.create(1, Side.One, TroopKind.Mage)
      val board = Board(8, 8, Map(start -> troop))
      val result = board.move(start, target)
      result should be(Err(GameError.OutOfRange))
    }
  }

  "The initial board" should {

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
      val ids = troopsOn(board).map((pos, troop) => troop.id)
      ids.size should be(ids.toSet.size)
    }
  }

  "A Board asked for reachable fields" should {

    "return all neighbors of a knight on an empty board" in {
      val from = Position(3, 3)
      val board = Board(8, 8, Map(from -> Troop.create(1, Side.One, TroopKind.Knight)))
      board.reachableFields(from) should be(from.neighbors.toSet)
    }

    "leave out occupied fields" in {
      val from = Position(3, 3)
      val occupied = Position(3, 4)
      val board = Board(8, 8, Map(
        from -> Troop.create(1, Side.One, TroopKind.Knight),
        occupied -> Troop.create(2, Side.One, TroopKind.Knight)
      ))
      board.reachableFields(from) should not contain occupied
    }

    "be empty when there is no troop" in {
      Board(8, 8, Map()).reachableFields(Position(3, 3)) should be(Set.empty)
    }
  }

  "A Board asked for attackable fields" should {

    "return only enemies within range" in {
      val from = Position(3, 3)
      val nearFoe = Position(3, 4)
      val farFoe = Position(3, 7)
      val friend = Position(2, 3)
      val board = Board(8, 8, Map(
        from -> Troop.create(1, Side.One, TroopKind.Knight),
        nearFoe -> Troop.create(2, Side.Two, TroopKind.Knight),
        farFoe -> Troop.create(3, Side.Two, TroopKind.Knight),
        friend -> Troop.create(4, Side.One, TroopKind.Knight)
      ))
      board.attackableFields(from) should be(Set(nearFoe))
    }
  }

  "A Board asked whether a side has troops" should {

    "answer true if the side has at least one troop" in {
      val board = Board(8, 8, Map(Position(0, 0) -> Troop.create(1, Side.One, TroopKind.Knight)))
      board.hasTroops(Side.One) should be(true)
    }

    "answer false if the side has no troops" in {
      val board = Board(8, 8, Map(Position(0, 0) -> Troop.create(1, Side.One, TroopKind.Knight)))
      board.hasTroops(Side.Two) should be(false)
    }
  }