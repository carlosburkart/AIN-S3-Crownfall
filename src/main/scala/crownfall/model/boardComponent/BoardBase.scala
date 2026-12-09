package crownfall.model.boardComponent

import crownfall.model.*
import scala.util.Try

private trait BoardBase extends BoardInterface:

  protected def place(pos: Position, troop: Troop): BoardBase
  
  protected def clear(pos: Position): BoardBase
  
  def isInside(pos: Position): Boolean = Rule.isInside(this, pos)

  def positions: Seq[Position] =
    for
      col <- 0 until cols
      row <- 0 until rows
    yield Position(col, row)
    
  def hasTroops(side: Side): Boolean =
    positions.exists(pos => troopAt(pos).exists(troop => troop.owner == side))

  def move(from: Position, to: Position): Result[BoardInterface] =
    Rule.firstError(Rule.moveRules, this, from, to) match
      case Some(error) => Err(error)
      case None =>
        Result.fromOption(troopAt(from), GameError.NoTroopThere)
          .map(troop => clear(from).place(to, troop))

  def attack(from: Position, to: Position, strategy: DamageStrategy): Result[BoardInterface] =
    Rule.firstError(Rule.attackRules, this, from, to) match
      case Some(error) => Err(error)
      case None =>
        for
          attacker <- Result.fromOption(troopAt(from), GameError.NoTroopThere)
          defender <- Result.fromOption(troopAt(to), GameError.NoTarget)
          damagedTroop <- Result.fromTry(Try(defender.takeDamage(strategy.damage(attacker, defender))), GameError.InvalidDamage)
        yield
          if damagedTroop.isDefeated then clear(to)
          else place(to, damagedTroop)

  def reachableFields(from: Position): Set[Position] =
    allowedTargets(from, Rule.moveRules)

  def attackableFields(from: Position): Set[Position] =
    allowedTargets(from, Rule.attackRules)

  private def allowedTargets(from: Position, rules: List[Rule]): Set[Position] =
    positions.filter(to => Rule.firstError(rules, this, from, to).isEmpty).toSet
