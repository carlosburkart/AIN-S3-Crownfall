package crownfall.model.boardComponent

import crownfall.model.{GameError, Position}

private[boardComponent] trait Rule:
  def check(board: BoardInterface, from: Position, to: Position): Option[GameError]

private[boardComponent] object Rule:
  def firstError(rules: List[Rule], board: BoardInterface, from: Position, to: Position): Option[GameError] =
    rules.view.flatMap(rule => rule.check(board, from, to)).headOption

  def isInside(board: BoardInterface, pos: Position): Boolean =
    pos.col >= 0 && pos.col < board.cols
      && pos.row >= 0 && pos.row < board.rows
    
  val moveRules: List[Rule]   = List(TroopAtStart, TargetInside, TargetFree, WithinMovement)
  val attackRules: List[Rule] = List(TroopAtStart, TargetPresent, TargetIsEnemy, WithinRange)

// Rules for move and attack
private[boardComponent] object TroopAtStart extends Rule:
  def check(board: BoardInterface, from: Position, to: Position): Option[GameError] =
    if board.troopAt(from).isEmpty then Some(GameError.NoTroopThere) else None

// Rules for move
private[boardComponent] object TargetInside extends Rule:
  def check(board: BoardInterface, from: Position, to: Position): Option[GameError] =
    if !Rule.isInside(board, to) then Some(GameError.OutOfBounds) else None

private[boardComponent] object TargetFree extends Rule:
  def check(board: BoardInterface, from: Position, to: Position): Option[GameError] =
    if board.troopAt(to).isDefined then Some(GameError.FieldOccupied) else None

private[boardComponent] object WithinMovement extends Rule:
  def check(board: BoardInterface, from: Position, to: Position): Option[GameError] =
    val tooFar = board.troopAt(from).exists(troop => from.distanceTo(to) > troop.kind.movement)
    if tooFar then Some(GameError.OutOfRange) else None

// Rules for attack
private[boardComponent] object TargetPresent extends Rule:
  def check(board: BoardInterface, from: Position, to: Position): Option[GameError] =
    if board.troopAt(to).isEmpty then Some(GameError.NoTarget) else None

private[boardComponent] object TargetIsEnemy extends Rule:
  def check(board: BoardInterface, from: Position, to: Position): Option[GameError] =
    (board.troopAt(from), board.troopAt(to)) match
      case (Some(attacker), Some(defender)) if attacker.owner == defender.owner => Some(GameError.OwnTroop)
      case _                                                                    => None

private[boardComponent] object WithinRange extends Rule:
  def check(board: BoardInterface, from: Position, to: Position): Option[GameError] =
    val tooFar = board.troopAt(from).exists(troop => from.distanceTo(to) > troop.kind.range)
    if tooFar then Some(GameError.OutOfRange) else None