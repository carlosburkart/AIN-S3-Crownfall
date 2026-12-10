package crownfall.model.boardComponent.boardVectorImpl

import crownfall.model.*
import crownfall.model.boardComponent.BoardBase

private[boardComponent] case class VectorBoard(grid: Vector[Vector[Option[Troop]]]) extends BoardBase:
  require(rows > 0 && cols > 0, "A board must have a minimum of one row and the first row a minimum of one field")
  require(grid.forall(row => row.length == cols), "All rows must have the same length")
  
  def rows: Int = grid.length
  def cols: Int = grid.head.length
  
  def troopAt(pos: Position): Option[Troop] =
    if isInside(pos) then grid(pos.row)(pos.col) else None
    
  protected def place(pos: Position, troop: Troop): VectorBoard =
    val row = grid(pos.row)
    val newRow = row.updated(pos.col, Some(troop))
    copy(grid = grid.updated(pos.row, newRow))
    

  protected def clear(pos: Position): VectorBoard =
    val row = grid(pos.row)
    val newRow = row.updated(pos.col, None)
    copy(grid = grid.updated(pos.row, newRow))

private[boardComponent] object VectorBoard:
  def fromTroops(cols: Int, rows: Int, troops: Map[Position, Troop]): VectorBoard =
    val grid = Vector.tabulate(rows, cols)((row, col) => troops.get(Position(col, row)))
    val board = VectorBoard(grid)
    require(troops.keys.forall(board.isInside), "Troops must be inside the board grid")
    board