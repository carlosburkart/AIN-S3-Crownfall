package crownfall

import com.google.inject.Guice
import crownfall.aview.tui.Tui
import crownfall.aview.gui.Gui
import crownfall.controller.controllerComponent.Event
import crownfall.controller.controllerComponent.ControllerInterface
import net.codingwell.scalaguice.InjectorExtensions.*

// $COVERAGE-OFF$
@main def hello(args: String*): Unit =
  val injector = Guice.createInjector(new CrownfallModule(Settings.fromArgs(args)))

  println()
  println("---------------------")
  println("Welcome to Crownfall!")
  println("---------------------")

  val controller = injector.instance[ControllerInterface]
  val tui = injector.instance[Tui]
  val gui = injector.instance[Gui]
  controller.add(tui)
  controller.add(gui)
  tui.update(Event.BoardChanged)
  val tuiThread = Thread(() => tui.run())
  tuiThread.setDaemon(true)
  tuiThread.start()
  gui.main(Array())
// $COVERAGE-ON$