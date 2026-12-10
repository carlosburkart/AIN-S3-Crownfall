package crownfall.model

import crownfall.model.boardComponent.BoardInterface

sealed trait GameState:
  def check(troop: Troop): Option[GameError]

  def next(board: BoardInterface): GameState

case class Turn(side: Side) extends GameState:
  def check(troop: Troop): Option[GameError] =
    if troop.owner != side then Some(GameError.NotYourTroop) else None

  def next(board: BoardInterface): GameState =
    if board.hasTroops(side.opponent) then Turn(side.opponent) else GameOver(side)

case class GameOver(winner: Side) extends GameState:
  def check(troop: Troop): Option[GameError] =
    Some(GameError.GameIsOver)

  def next(board: BoardInterface): GameState =
    GameOver(winner)
