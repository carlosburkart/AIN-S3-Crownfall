package crownfall.aview.gui

import crownfall.controller.{Controller, Event}
import crownfall.util.Observer
import scalafx.application.{JFXApp3, Platform}
import scalafx.scene.Scene
import scalafx.scene.control.Label

// $COVERAGE-OFF$
class Gui(controller: Controller) extends JFXApp3 with Observer[Event]:

  override def start(): Unit =
    stage = new JFXApp3.PrimaryStage:
      title = "Crownfall"
      scene = new Scene(640, 480):
        root = new Label("Crownfall: the board will be here soon")
      onCloseRequest = _ => controller.quit()
      
  def update(event: Event): Unit =
    event match
      case Event.BoardChanged => ()
      case Event.Quit         => Platform.runLater(Platform.exit())
// $COVERAGE-ON$