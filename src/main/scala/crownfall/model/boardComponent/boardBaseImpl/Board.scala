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