package crownfall.aview.gui

import crownfall.controller.Controller
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control.Label

// $COVERAGE-OFF$
class Gui(controller: Controller) extends JFXApp3:

  override def start(): Unit =
    stage = new JFXApp3.PrimaryStage:
      title = "Crownfall"
      scene = new Scene(640, 480):
        root = new Label("Crownfall: the board will be here soon")
// $COVERAGE-ON$