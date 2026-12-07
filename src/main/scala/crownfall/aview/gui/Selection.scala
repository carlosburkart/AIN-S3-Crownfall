package crownfall.aview.gui

import crownfall.controller.controllerComponent.Input
import crownfall.model.*
import crownfall.model.boardComponent.boardBaseImpl.Board

case class Selection(selected: Option[Position] = None):

  def click(board: Board, pos: Position): (Selection, Option[Input]) =
    selected match
      case None       =>
        board.troopAt(pos) match
          case None    => (Selection(), None)
          case Some(_) => (Selection(Some(pos)), None)
      case Some(from) =>
        val selectedSide = board.troopAt(from).map(_.owner)
        board.troopAt(pos) match
          case _ if pos == from =>
            (Selection(), None)
          case None =>
            (Selection(), Some(Input.Move(from, pos)))
          case Some(target) if selectedSide.contains(target.owner) =>
            (Selection(Some(pos)), None)
          case Some(_) =>
            (Selection(), Some(Input.Attack(from, pos)))