package crownfall.controller.controllerComponent.controllerBaseImpl

import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface

case class Snapshot(board: BoardInterface, state: GameState)