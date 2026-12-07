package crownfall.model.boardComponent.boardBaseImpl

import crownfall.model.{GameError, Position}

private[boardComponent] trait Rule:
  def check(board: Board, from: Position, to: Position): Option[GameError]

private[boardComponent] object Rule:
  def firstError(rules: List[Rule], board: Board, from: Position, to: Position): Option[GameError] =
    rules.view.flatMap(rule => rule.check(board, from, to)).headOption

// Rules for move and attack
private[boardComponent] object TroopAtStart extends Rule:
  def check(board: Board, from: Position, to: Position): Option[GameError] =
    if board.troopAt(from).isEmpty then Some(GameError.NoTroopThere) else None

// Rules for move
private[boardComponent] object TargetInside extends Rule:
  def check(board: Board, from: Position, to: Position): Option[GameError] =
    if !board.isInside(to) then Some(GameError.OutOfBounds) else None

private[boardComponent] object TargetFree extends Rule:
  def check(board: Board, from: Position, to: Position): Option[GameError] =
    if board.troopAt(to).isDefined then Some(GameError.FieldOccupied) else None

private[boardComponent] object WithinMovement extends Rule:
  def check(board: Board, from: Position, to: Position): Option[GameError] =
    val tooFar = board.troopAt(from).exists(troop => from.distanceTo(to) > troop.kind.movement)
    if tooFar then Some(GameError.OutOfRange) else None

// Rules for attack
private[boardComponent] object TargetPresent extends Rule:
  def check(board: Board, from: Position, to: Position): Option[GameError] =
    if board.troopAt(to).isEmpty then Some(GameError.NoTarget) else None

private[boardComponent] object TargetIsEnemy extends Rule:
  def check(board: Board, from: Position, to: Position): Option[GameError] =
    (board.troopAt(from), board.troopAt(to)) match
      case (Some(attacker), Some(defender)) if attacker.owner == defender.owner => Some(GameError.OwnTroop)
      case _                                                                    => None

private[boardComponent] object WithinRange extends Rule:
  def check(board: Board, from: Position, to: Position): Option[GameError] =
    val tooFar = board.troopAt(from).exists(troop => from.distanceTo(to) > troop.kind.range)
    if tooFar then Some(GameError.OutOfRange) else None