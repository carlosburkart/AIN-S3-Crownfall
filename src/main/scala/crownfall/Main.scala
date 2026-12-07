package crownfall

import crownfall.aview.tui.{ColorRenderer, Tui}
import crownfall.aview.gui.Gui
import crownfall.controller.controllerComponent.Event
import crownfall.controller.controllerComponent.ControllerInterface
import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface

// $COVERAGE-OFF$
@main def hello(): Unit =
  println()
  println("---------------------")
  println("Welcome to Crownfall!")
  println("---------------------")
  val controller = ControllerInterface(BoardInterface.initial, RatioDamage)
  val tui = Tui(controller, ColorRenderer())
  val gui = Gui(controller)
  controller.add(tui)
  controller.add(gui)
  tui.update(Event.BoardChanged)
  val tuiThread = Thread(() => tui.run())
  tuiThread.setDaemon(true)
  tuiThread.start()
  gui.main(Array())
// $COVERAGE-ON$