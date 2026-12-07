package crownfall.controller.controllerComponent

import crownfall.model.*
import crownfall.model.boardComponent.boardBaseImpl.Board
import crownfall.util.Observable

trait ControllerInterface extends Observable[Event]:

  def board: Board
  def state: GameState
  def history: List[String]
  def move(from: Position, to: Position): Result[Board]
  def attack(from: Position, to: Position): Result[Board]
  def undo(): Result[Board]
  def redo(): Result[Board]
  def quit(): Unit