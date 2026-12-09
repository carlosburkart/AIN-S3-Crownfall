package crownfall.controller.controllerComponent

import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface
import crownfall.controller.controllerComponent.controllerBaseImpl.Controller
import crownfall.util.Observable

/** Runs a game for the views: holds the current board and turn, executes actions and keeps the undo history.
 *
 * Views register as observers. They receive `Event.BoardChanged` after every change of the game
 * and `Event.Quit` when the game is quit. A failed action changes nothing and sends no event.
 */
trait ControllerInterface extends Observable[Event]:

  /** The current board. */
  def board: BoardInterface

  /** The current state of the game: whose turn it is, or who has won. */
  def state: GameState

  /** Descriptions of all actions that can be undone.
   */
  def history: List[String]

  /** Moves a troop of the side on turn.
   *
   * On success, the action is added to the history, the turn passes to the other side
   * (or the game ends) and the observers are notified.
   *
   * @return the new board, or an error: a troop of the other side (`NotYourTroop`),
   *         a game that is already over (`GameIsOver`) or any error of the board's move
   */
  def move(from: Position, to: Position): Result[BoardInterface]

  /** Lets a troop of the side on turn attack an enemy troop.
   *
   * The damage is calculated by the strategy the controller was created with.
   * On success, it behaves like [[move]].
   *
   * @return the new board, or an error: a troop of the other side (`NotYourTroop`),
   *         a game that is already over (`GameIsOver`) or any error of the board's attack
   */
  def attack(from: Position, to: Position): Result[BoardInterface]

  /** Takes back the last action and restores the board and the turn from before it.
   *
   * @return the board after undoing, or `NothingToUndo` if there is no action left
   */
  def undo(): Result[BoardInterface]

  /** Repeats the last undone action.
   *
   * @return the board after redoing, or `NothingToRedo` if nothing was undone
   */
  def redo(): Result[BoardInterface]

  /** Ends the game for all views by sending `Event.Quit` to every observer. */
  def quit(): Unit

/** Port of the controller component: the only way to create a controller from outside the component. */
object ControllerInterface:

  /** Creates a controller that starts with the given board. Side One begins.
   *
   * @param strategy the damage formula used for all attacks
   */
  def apply(board: BoardInterface, strategy: DamageStrategy = RatioDamage): ControllerInterface =
    Controller(board, strategy)