package crownfall.aview.tui

import com.google.inject.Inject
import crownfall.aview.BoardRenderer
import crownfall.controller.controllerComponent.{ControllerInterface, Event, Input}
import crownfall.util.Observer
import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface

import scala.annotation.tailrec
import scala.io.StdIn

class Tui @Inject() (controller: ControllerInterface, renderer: Renderer) extends Observer[Event]:
  // $COVERAGE-OFF$
  def update(event: Event): Unit =
    event match
      case Event.BoardChanged =>
        println()
        println(renderer.render(controller.board))
        println()
        println(BoardRenderer.legend)
        println(BoardRenderer.stateInfo(controller.state))
        println()
      case Event.Quit =>
        println()
        println("Thank you for playing the demo!")
        println()
  // $COVERAGE-ON$

  def processInput(input: String): Boolean =
    InputParser.parseCommand(input) match
      case Some(Input.Quit) =>
        controller.quit()
        false

      case Some(Input.Move(from, to)) =>
        handleResult(controller.move(from, to))

      case Some(Input.Attack(from, to)) =>
        val before = controller.board
        val result = controller.attack(from, to)
        result match
          case Ok(after) => println(BoardRenderer.attackReport(before, after, from, to))
          case Err(_)    => ()
        handleResult(result)

      case Some(Input.Undo) =>
        handleResult(controller.undo())

      case Some(Input.Redo) =>
        handleResult(controller.redo())

      case Some(Input.Info(pos)) =>
        println()
        controller.board.troopAt(pos) match
          case Some(troop) => println(BoardRenderer.troopInfo(troop))
          case None => println(BoardRenderer.errorMessage(GameError.NoTroopThere))
        println()
        true

      case Some(Input.Help) =>
        println()
        println("Commands:")
        println("> move <from> <to>")
        println("> attack <from> <to>")
        println("> undo")
        println("> redo")
        println("> info <field>")
        println("> history")
        println("> help")
        println("> quit")
        println()
        true

      case Some(Input.History) =>
        println()
        controller.history match
          case Nil => println("No actions yet.")
          case actions =>
            for (action, number) <- actions.zipWithIndex do
              println(s"${number + 1}. ${action}")
        println()
        true

      case None =>
        println()
        println("Unknown command. Type 'help' for a list of commands.")
        println()
        true
        
  private def handleResult(result: Result[BoardInterface]): Boolean =
    result match
      case Err(error) =>
        println()
        println(BoardRenderer.errorMessage(error))
        println()
      case Ok(_) =>
        ()
    true

  // $COVERAGE-OFF$
  @tailrec
  final def run(): Unit =
    Option(StdIn.readLine("> ")) match
      case Some(input) => if processInput(input) then run()
      case None        => println("Input ended, game is terminated.")
  // $COVERAGE-ON$