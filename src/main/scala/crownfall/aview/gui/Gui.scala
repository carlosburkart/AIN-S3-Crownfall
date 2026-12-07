package crownfall.aview.gui

import crownfall.aview.BoardRenderer
import crownfall.controller.controllerComponent.{ControllerInterface, Event, Input}
import crownfall.util.Observer
import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface
import scalafx.application.{JFXApp3, Platform}
import scalafx.scene.Scene
import scalafx.scene.layout.{BorderPane, GridPane, HBox}
import scalafx.scene.control.{Button, Label}
import scalafx.scene.input.MouseEvent
import scalafx.geometry.{Insets, Pos}
import scalafx.Includes.*

// $COVERAGE-OFF$
class Gui(controller: ControllerInterface) extends JFXApp3 with Observer[Event]:

  private lazy val boardGrid = new GridPane()
  private lazy val sidebar = new Label()
  private lazy val status = new Label()
  private var selection = Selection()

  override def start(): Unit =
    stage = new JFXApp3.PrimaryStage:
      title = "Crownfall"
      scene = new Scene:
        root = new BorderPane:
          center = boardGrid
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
    redraw()

  def update(event: Event): Unit =
    event match
      case Event.BoardChanged => Platform.runLater(redraw())
      case Event.Quit         => Platform.runLater(Platform.exit())

  private def redraw(): Unit = {
    sidebar.text = BoardRenderer.stateInfo(controller.state)
    drawBoard()
  }

  private def cell(board: BoardInterface, pos: Position, reachable: Set[Position], attackable: Set[Position]): Label =
    new Label:
      text = board.troopAt(pos).map(BoardRenderer.symbol).getOrElse("")
      prefWidth = 60
      prefHeight = 60
      alignment = Pos.Center
      styleClass += "cell"
      styleClass += (if (pos.col + pos.row) % 2 == 0 then "dark" else "light")
      board.troopAt(pos).foreach(troop =>
        styleClass += (if troop.owner == Side.One then "side-one" else "side-two"))
      if selection.selected.contains(pos) then styleClass += "selected"
      if reachable.contains(pos) then styleClass += "reachable"
      if attackable.contains(pos) then styleClass += "attackable"
      onMouseClicked = (_: MouseEvent) => handleClick(pos)

  private def flipRow(board: BoardInterface, row: Int): Int =
    (board.rows - 1) - row

  private def drawBoard(): Unit =
    val board = controller.board
    val reachable  = selection.selected.map(board.reachableFields).getOrElse(Set.empty)
    val attackable = selection.selected.map(board.attackableFields).getOrElse(Set.empty)
    boardGrid.children.clear()
    for
      row <- 0 until board.rows
      col <- 0 until board.cols
    do
      boardGrid.add(cell(board, Position(col, row), reachable, attackable), col, flipRow(board, row))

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
// $COVERAGE-ON$