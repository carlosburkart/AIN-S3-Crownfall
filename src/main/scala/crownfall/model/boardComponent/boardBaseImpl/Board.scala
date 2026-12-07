package crownfall.model.boardComponent.boardBaseImpl

import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface

import scala.util.Try

private[boardComponent] case class Board(cols: Int, rows: Int, troops: Map[Position, Troop]) extends BoardInterface:
  require(cols > 0 && rows > 0, "A board must have a minimum of one column and one row")
  require(troops.keys.forall(isInside), "All troops must be placed inside the board")

  def isInside(pos: Position): Boolean =
    pos.col >= 0 && pos.col < cols
      && pos.row >= 0 && pos.row < rows

  def troopAt(pos: Position): Option[Troop] =
    troops.get(pos)
    
  def hasTroops(side: Side): Boolean =
    troops.values.exists(t => t.owner == side)

  def move(from: Position, to: Position): Result[Board] =
    Rule.firstError(Board.moveRules, this, from, to) match
      case Some(error) => Err(error)
      case None        => 
        Result.fromOption(troopAt(from), GameError.NoTroopThere)
          .map(troop => copy(troops = (troops - from) + (to -> troop)))

  def attack(from: Position, to: Position, strategy: DamageStrategy): Result[Board] =
    Rule.firstError(Board.attackRules, this, from, to) match
      case Some(error) => Err(error)
      case None        =>
        for
          attacker     <- Result.fromOption(troopAt(from), GameError.NoTroopThere)
          defender     <- Result.fromOption(troopAt(to), GameError.NoTarget)
          damagedTroop <- Result.fromTry(Try(defender.takeDamage(strategy.damage(attacker, defender))), GameError.InvalidDamage)
        yield
          if damagedTroop.isDefeated then copy(troops = troops - to)
          else copy(troops = troops + (to -> damagedTroop))
          
  def positions: Seq[Position] =
    for 
      col <- 0 until cols
      row <- 0 until rows
    yield Position(col, row)
    
  def reachableFields(from: Position): Set[Position] =
    allowedTargets(from, Board.moveRules)
    
  def attackableFields(from: Position): Set[Position] = 
    allowedTargets(from, Board.attackRules)
    
  private def allowedTargets(from: Position, rules: List[Rule]): Set[Position] =
    positions.filter(to => Rule.firstError(rules, this, from, to).isEmpty).toSet

private[boardComponent] object Board:
  val moveRules: List[Rule]   = List(TroopAtStart, TargetInside, TargetFree, WithinMovement)
  val attackRules: List[Rule] = List(TroopAtStart, TargetPresent, TargetIsEnemy, WithinRange)

  def initial: Board =
    Board(8, 8, Map(
      // player one

      // back row
      Position(1, 0) -> Troop.create(1, Side.One, TroopKind.Mage),
      Position(6, 0) -> Troop.create(2, Side.One, TroopKind.Mage),
      // second row
      Position(0, 1) -> Troop.create(3, Side.One, TroopKind.Knight),
      Position(1, 1) -> Troop.create(4, Side.One, TroopKind.Archer),
      Position(2, 1) -> Troop.create(5, Side.One, TroopKind.Knight),
      Position(5, 1) -> Troop.create(6, Side.One, TroopKind.Knight),
      Position(6, 1) -> Troop.create(7, Side.One, TroopKind.Archer),
      Position(7, 1) -> Troop.create(8, Side.One, TroopKind.Knight),
      // third row
      Position(1, 2) -> Troop.create(9, Side.One, TroopKind.Knight),
      Position(6, 2) -> Troop.create(10, Side.One, TroopKind.Knight),

      // player two

      // back row
      Position(1, 7) -> Troop.create(11, Side.Two, TroopKind.Mage),
      Position(6, 7) -> Troop.create(12, Side.Two, TroopKind.Mage),
      // second row
      Position(0, 6) -> Troop.create(13, Side.Two, TroopKind.Knight),
      Position(1, 6) -> Troop.create(14, Side.Two, TroopKind.Archer),
      Position(2, 6) -> Troop.create(15, Side.Two, TroopKind.Knight),
      Position(5, 6) -> Troop.create(16, Side.Two, TroopKind.Knight),
      Position(6, 6) -> Troop.create(17, Side.Two, TroopKind.Archer),
      Position(7, 6) -> Troop.create(18, Side.Two, TroopKind.Knight),
      // third row
      Position(1, 5) -> Troop.create(19, Side.Two, TroopKind.Knight),
      Position(6, 5) -> Troop.create(20, Side.Two, TroopKind.Knight)
    ))