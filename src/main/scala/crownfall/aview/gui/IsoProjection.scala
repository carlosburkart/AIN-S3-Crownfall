package crownfall.aview.gui

import crownfall.model.*

case class ScreenPoint(x: Double, y: Double)

case class IsoProjection(cols: Int, rows: Int, scale: Int):

  val tileSize: Int = IsoProjection.BaseTileSize * scale
  private val halfTile: Int = tileSize / 2
  private val quarterTile: Int = tileSize / 4

  def toScreen(pos: Position): ScreenPoint =
    val col = pos.col
    val row = pos.row
    val x = row * halfTile + col * halfTile
    val y = ((rows - 1) * quarterTile) - row * quarterTile + col * quarterTile
    ScreenPoint(x, y)

object IsoProjection:
  private val BaseTileSize: Int = 64