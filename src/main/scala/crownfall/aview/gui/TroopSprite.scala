package crownfall.aview.gui

import crownfall.model.*

enum TeamColor:
  case White
  case Red

case class TeamColors(colorSideOne: TeamColor = TeamColor.White, colorSideTwo: TeamColor = TeamColor.Red):

  def of(side: Side): TeamColor =
    if side == Side.One then colorSideOne else colorSideTwo

object TroopSprite:

  def path(troop: Troop, colors: TeamColors): String =
    val troopKind = troop.kind.toString.toLowerCase
    val color = colors.of(troop.owner).toString.toLowerCase
    val addon = if troop.owner == Side.One then "_reversed" else ""
    s"/troops/${troopKind}_${color}${addon}.png"