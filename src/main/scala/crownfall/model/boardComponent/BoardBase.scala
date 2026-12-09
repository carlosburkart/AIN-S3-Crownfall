package crownfall.model.boardComponent

import crownfall.model.*

trait BoardBase extends BoardInterface:

  def isInside(pos: Position): Boolean = Rule.isInside(this, pos)

  def positions: Seq[Position] =
    for
      col <- 0 until cols
      row <- 0 until rows
    yield Position(col, row)

  def reachableFields(from: Position): Set[Position] =
    allowedTargets(from, Rule.moveRules)

  def attackableFields(from: Position): Set[Position] =
    allowedTargets(from, Rule.attackRules)

  private def allowedTargets(from: Position, rules: List[Rule]): Set[Position] =
    positions.filter(to => Rule.firstError(rules, this, from, to).isEmpty).toSet
