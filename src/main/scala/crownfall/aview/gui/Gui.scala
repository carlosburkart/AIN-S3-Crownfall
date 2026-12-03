package crownfall.aview.gui

import crownfall.controller.{Controller, Event}
import crownfall.util.Observer
import crownfall.aview.tui.BoardRenderer
import crownfall.model.{Board, Position, Side}
import scalafx.application.{JFXApp3, Platform}
import scalafx.scene.Scene
import scalafx.scene.layout.{BorderPane, GridPane}
import scalafx.scene.control.Label
import scalafx.geometry.Pos
import scalafx.Includes.*

// $COVERAGE-OFF$
class Gui(controller: Controller) extends JFXApp3 with Observer[Event]:

  private lazy val boardGrid = new GridPane()
  private lazy val sidebar = new Label()

  override def start(): Unit =
    stage = new JFXApp3.PrimaryStage:
      title = "Crownfall"
      scene = new Scene(640, 480):
        root = new BorderPane:
          center = boardGrid
          right = sidebar
        stylesheets += getClass.getResource("/crownfall.css").toExternalForm
      onCloseRequest = _ => controller.quit()
    redraw()

  def update(event: Event): Unit =
    event match
      case Event.BoardChanged => Platform.runLater(redraw())
      case Event.Quit         => Platform.runLater(Platform.exit())

  private def redraw(): Unit = {
    sidebar.text = BoardRenderer.stateInfo(controller.state)
    drawBoard()
  }

  private def cell(board: Board, pos: Position): Label =
    new Label:
      text = board.troopAt(pos).map(BoardRenderer.symbol).getOrElse("")
      prefWidth = 60
      prefHeight = 60
      alignment = Pos.Center
      styleClass += "cell"
      styleClass += (if (pos.col + pos.row) % 2 == 0 then "dark" else "light")
      board.troopAt(pos).foreach(troop =>
        styleClass += (if troop.owner == Side.One then "side-one" else "side-two"))

  private def flipRow(board: Board, row: Int): Int =
    (board.rows - 1) - row

  private def drawBoard(): Unit =
    val board = controller.board
    boardGrid.children.clear()
    for
      row <- 0 until board.rows
      col <- 0 until board.cols
    do
      boardGrid.add(cell(board, Position(col, row)), col, flipRow(board, row))
// $COVERAGE-ON$