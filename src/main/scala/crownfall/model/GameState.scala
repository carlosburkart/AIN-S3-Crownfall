package crownfall.model

import crownfall.model.boardComponent.boardBaseImpl.Board

sealed trait GameState:
  def check(troop: Troop): Option[GameError]

  def next(board: Board): GameState

case class Turn(side: Side) extends GameState:
  def check(troop: Troop): Option[GameError] =
    if troop.owner != side then Some(GameError.NotYourTroop) else None

  def next(board: Board): GameState =
    if board.hasTroops(side.opponent) then Turn(side.opponent) else GameOver(side)

case class GameOver(winner: Side) extends GameState:
  def check(troop: Troop): Option[GameError] =
    Some(GameError.GameIsOver)

  def next(board: Board): GameState =
    GameOver(winner)
