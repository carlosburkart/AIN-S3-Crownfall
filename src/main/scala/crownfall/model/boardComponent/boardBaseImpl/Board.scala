package crownfall.model.boardComponent.boardBaseImpl

import crownfall.model.*
import crownfall.model.boardComponent.BoardBase

private[boardComponent] case class Board(cols: Int, rows: Int, troops: Map[Position, Troop]) extends BoardBase:
  require(cols > 0 && rows > 0, "A board must have a minimum of one column and one row")
  require(troops.keys.forall(isInside), "All troops must be placed inside the board")

  def troopAt(pos: Position): Option[Troop] =
    troops.get(pos)

  protected def place(pos: Position, troop: Troop): Board =
    copy(troops = troops + (pos -> troop))

  protected def clear(pos: Position): Board =
    copy(troops = troops - pos)

private[boardComponent] object Board:
  def initial: Board =
    Board(8, 8, Map(
      // player one

      // back row
      Position(1, 0) -> Troop.create(1, Side.One, TroopKind.Mage),
      Position(6, 0) -> Troop.create(2, Side.One, TroopKind.Mage),
      // second row
      Position(0, 1) -> Troop.create(3, Side.One, TroopKind.Knight),
      Position(1, 1) -> Troop.create(4, Side.One, TroopKind.Archer),
      Position(2, 1) -> Troop.create(5, Side.One, TroopKind.Knight),
      Position(5, 1) -> Troop.create(6, Side.One, TroopKind.Knight),
      Position(6, 1) -> Troop.create(7, Side.One, TroopKind.Archer),
      Position(7, 1) -> Troop.create(8, Side.One, TroopKind.Knight),
      // third row
      Position(1, 2) -> Troop.create(9, Side.One, TroopKind.Knight),
      Position(6, 2) -> Troop.create(10, Side.One, TroopKind.Knight),

      // player two

      // back row
      Position(1, 7) -> Troop.create(11, Side.Two, TroopKind.Mage),
      Position(6, 7) -> Troop.create(12, Side.Two, TroopKind.Mage),
      // second row
      Position(0, 6) -> Troop.create(13, Side.Two, TroopKind.Knight),
      Position(1, 6) -> Troop.create(14, Side.Two, TroopKind.Archer),
      Position(2, 6) -> Troop.create(15, Side.Two, TroopKind.Knight),
      Position(5, 6) -> Troop.create(16, Side.Two, TroopKind.Knight),
      Position(6, 6) -> Troop.create(17, Side.Two, TroopKind.Archer),
      Position(7, 6) -> Troop.create(18, Side.Two, TroopKind.Knight),
      // third row
      Position(1, 5) -> Troop.create(19, Side.Two, TroopKind.Knight),
      Position(6, 5) -> Troop.create(20, Side.Two, TroopKind.Knight)
    ))