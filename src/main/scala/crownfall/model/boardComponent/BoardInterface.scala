package crownfall.model.boardComponent

import crownfall.model.*
import crownfall.model.boardComponent.boardBaseImpl.Board

trait BoardInterface:

  def troopAt(pos: Position): Option[Troop]
  def hasTroops(side: Side):Boolean
  def move(from: Position, to: Position): Result[BoardInterface]
  def attack(from: Position, to: Position, strategy: DamageStrategy): Result[BoardInterface]
  def cols: Int
  def rows: Int
  def reachableFields(from: Position): Set[Position]
  def attackableFields(from: Position): Set[Position]
  
object BoardInterface:
  def initial: BoardInterface = Board.initial
  def apply(cols: Int, rows: Int, troops: Map[Position, Troop]): BoardInterface = 
    Board(cols, rows, troops)