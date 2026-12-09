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
  
  def initial: VectorBoard =
    VectorBoard.fromTroops(8, 8, Map(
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