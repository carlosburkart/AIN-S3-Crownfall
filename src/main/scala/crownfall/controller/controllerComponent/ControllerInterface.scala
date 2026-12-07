package crownfall.controller.controllerComponent

import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface
import crownfall.controller.controllerComponent.controllerBaseImpl.Controller
import crownfall.util.Observable

trait ControllerInterface extends Observable[Event]:

  def board: BoardInterface
  def state: GameState
  def history: List[String]
  def move(from: Position, to: Position): Result[BoardInterface]
  def attack(from: Position, to: Position): Result[BoardInterface]
  def undo(): Result[BoardInterface]
  def redo(): Result[BoardInterface]
  def quit(): Unit

object ControllerInterface:
  def apply(board: BoardInterface, strategy: DamageStrategy = RatioDamage): ControllerInterface =
    Controller(board, strategy)