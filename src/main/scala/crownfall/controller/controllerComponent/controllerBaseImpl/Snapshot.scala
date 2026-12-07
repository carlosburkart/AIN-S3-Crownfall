package crownfall.controller.controllerComponent.controllerBaseImpl

import crownfall.model.*
import crownfall.model.boardComponent.boardBaseImpl.Board

case class Snapshot(board: Board, state: GameState)