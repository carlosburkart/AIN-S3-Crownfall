package crownfall.aview.gui

import crownfall.model.*

case class ScreenPoint(x: Double, y: Double)

case class IsoProjection(cols: Int, rows: Int, scale: Int):

  val tileSize: Int = IsoProjection.BaseTileSize * scale
  val halfTile: Int = tileSize / 2
  private val quarterTile: Int = tileSize / 4

  def toScreen(pos: Position): ScreenPoint =
    val col = pos.col
    val row = pos.row
    val x = row * halfTile + col * halfTile
    val y = ((rows - 1) * quarterTile) - row * quarterTile + col * quarterTile
    ScreenPoint(x, y)
    
  def toBoard(x: Double, y: Double): Option[Position] =
    val positions =
      for
        row <- 0 until rows
        col <- 0 until cols
      yield Position(col, row)
      
    positions.find(pos => isInDiamond(pos, x, y))

  private def isInDiamond(pos: Position, x: Double, y: Double): Boolean =
    val upperLeftCorner = toScreen(pos)
    val middle = ScreenPoint(upperLeftCorner.x + halfTile, upperLeftCorner.y + quarterTile)
    Math.abs(x - middle.x) / halfTile + Math.abs(y - middle.y) / quarterTile <= 1

  def diamond(pos: Position): Seq[ScreenPoint] =
    val upperLeftCorner = toScreen(pos)
    val top = ScreenPoint(upperLeftCorner.x + halfTile, upperLeftCorner.y)
    val right = ScreenPoint(upperLeftCorner.x + tileSize, upperLeftCorner.y + quarterTile)
    val bottom = ScreenPoint(upperLeftCorner.x + halfTile, upperLeftCorner.y + halfTile)
    val left = ScreenPoint(upperLeftCorner.x, upperLeftCorner.y + quarterTile)
    Seq(top, right, bottom, left)

  def spriteToScreen(pos: Position): ScreenPoint =
    val tile = toScreen(pos)
    ScreenPoint(tile.x, tile.y - halfTile)

object IsoProjection:
  private val BaseTileSize: Int = 64