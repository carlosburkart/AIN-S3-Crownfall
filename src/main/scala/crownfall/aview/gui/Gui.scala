package crownfall.aview.gui

import crownfall.controller.{Controller, Event}
import crownfall.util.Observer
import crownfall.aview.tui.BoardRenderer
import scalafx.application.{JFXApp3, Platform}
import scalafx.scene.Scene
import scalafx.scene.layout.{BorderPane, GridPane}
import scalafx.scene.control.Label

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
      onCloseRequest = _ => controller.quit()
    redraw()

  def update(event: Event): Unit =
    event match
      case Event.BoardChanged => Platform.runLater(redraw())
      case Event.Quit         => Platform.runLater(Platform.exit())

  private def redraw(): Unit =
    sidebar.text = BoardRenderer.stateInfo(controller.state)
// $COVERAGE-ON$