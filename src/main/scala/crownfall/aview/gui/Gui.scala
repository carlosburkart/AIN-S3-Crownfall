package crownfall.aview.gui

import crownfall.aview.BoardRenderer
import crownfall.controller.controllerComponent.{ControllerInterface, Event, Input}
import crownfall.util.Observer
import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface
import scala.collection.mutable
import scalafx.application.{JFXApp3, Platform}
import scalafx.scene.Scene
import scalafx.scene.layout.{BorderPane, Pane, HBox}
import scalafx.scene.control.{Button, Label}
import scalafx.scene.input.MouseEvent
import scalafx.scene.image.{Image, ImageView}
import scalafx.scene.shape.Polygon
import scalafx.scene.paint.Color
import scalafx.geometry.{Insets, Pos}
import scalafx.Includes.*

// $COVERAGE-OFF$
class Gui(controller: ControllerInterface) extends JFXApp3 with Observer[Event]:

  private lazy val projection = IsoProjection(controller.board.cols, controller.board.rows, 2)
  private lazy val boardPane = new Pane()
  private lazy val sidebar = new Label()
  private lazy val status = new Label()
  private lazy val landDark = loadImage("/tiles/land_dark.png")
  private lazy val landLight = loadImage("/tiles/land_light.png")
  private lazy val attackableOverlay = loadImage("/overlays/highlight_attackable.png")
  private lazy val reachableOverlay = loadImage("/overlays/highlight_reachable.png")
  private lazy val selectedOverlay = loadImage("/overlays/highlight_selected.png")
  private lazy val shadowTroop = loadImage("/overlays/troop_shadow.png")
  private val troopImages = mutable.Map[String, Image]()
  private var selection = Selection()

  override def start(): Unit =
    stage = new JFXApp3.PrimaryStage:
      title = "Crownfall"
      scene = new Scene:
        root = new BorderPane:
          center = boardPane
          right = sidebar
          bottom = status
          top = new HBox:
            spacing = 8
            padding = Insets(8)
            children = Seq(
              new Button("Undo"):
                onAction.value = _ => execute(Input.Undo),
              new Button("Redo"):
                onAction.value = _ => execute(Input.Redo),
              new Button("Quit"):
                onAction.value = _ => controller.quit()
            )
        stylesheets += getClass.getResource("/crownfall.css").toExternalForm
      onCloseRequest = _ => controller.quit()
      BorderPane.setMargin(boardPane, Insets(projection.halfTile, projection.tileSize, 0, projection.tileSize))
      boardPane.onMouseClicked = (event: MouseEvent) =>
        projection.toBoard(event.x, event.y).foreach(handleClick)
    redraw()

  def update(event: Event): Unit =
    event match
      case Event.BoardChanged => Platform.runLater(redraw())
      case Event.Quit         => Platform.runLater(Platform.exit())

  private def redraw(): Unit = {
    sidebar.text = BoardRenderer.stateInfo(controller.state)
    drawBoard()
  }

  private def drawBoard(): Unit =
    val board = controller.board
    val reachable  = selection.selected.map(board.reachableFields).getOrElse(Set.empty)
    val attackable = selection.selected.map(board.attackableFields).getOrElse(Set.empty)
    boardPane.children.clear()
    val positions =
      for
        row <- 0 until board.rows
        col <- 0 until board.cols
      yield Position(col, row)

    val sortedPositions = positions.sortBy(pos => projection.toScreen(pos).y)

    for
      pos <- sortedPositions
    do
      val imgTile = if (pos.col + pos.row) % 2 == 0 then landDark else landLight
      val screenPointTile = projection.toScreen(pos)
      place(imgTile, screenPointTile)
      val highlight = highlightClass(pos, reachable, attackable)
      highlight.foreach(h => placeHighlight(projection.diamond(pos), h))
      board.troopAt(pos).foreach(troop =>
        val imgTroop = troopImage(troop)
        val screenPointTroop = projection.spriteToScreen(pos)
        place(imgTroop, screenPointTroop)
      )

  private def handleClick(pos: Position): Unit =
    val (newSelection, action) = selection.click(controller.board, pos)
    selection = newSelection
    action.foreach(execute)
    redraw()

  private def execute(input: Input): Unit = {
    val before = controller.board
    input match
      case Input.Move(from, to) =>
        showResult(controller.move(from, to), _ => s"Moved ${from.notation} to ${to.notation}")
      case Input.Attack(from, to) =>
        showResult(controller.attack(from, to), after => BoardRenderer.attackReport(before, after, from, to))
      case Input.Undo =>
        showResult(controller.undo(), _ => "Undone last action")
      case Input.Redo =>
        showResult(controller.redo(), _ => "Redone last action")
      case _                      => ()
  }

  private def showResult(result: Result[BoardInterface], onSuccess: BoardInterface => String): Unit =
    status.text = result match
      case Ok(board)  => onSuccess(board)
      case Err(error) => BoardRenderer.errorMessage(error)

  private def loadImage(path: String): Image = new Image(
    getClass.getResource(path).toExternalForm,
    projection.tileSize, projection.tileSize, // width, height
    true, // keep aspect ratios
    false // smooth edges -> false = sharp pixels
  )

  private def troopImage(troop: Troop): Image =
    val path = TroopSprite.path(troop, TeamColors())
    troopImages.getOrElseUpdate(path, loadImage(path))

  private def place(image: Image, point: ScreenPoint): Unit =
    val view = new ImageView(image):
      layoutX = point.x
      layoutY = point.y
    boardPane.children += view

  private def highlightClass(pos: Position, reachable: Set[Position], attackable: Set[Position]): Option[String] =
    if reachable(pos) then Some("reachable")
    else if attackable(pos) then Some("attackable")
    else if selection.selected.contains(pos) then Some("selected")
    else None

  private def placeHighlight(corners: Seq[ScreenPoint], cssClass: String): Unit =
    val cornersFlat = corners.flatMap(corner => Seq(corner.x, corner.y))
    val shape = new Polygon:
      points ++= cornersFlat.map(d => java.lang.Double.valueOf(d))
      styleClass += "highlight"
      styleClass += cssClass
    boardPane.children += shape
// $COVERAGE-ON$