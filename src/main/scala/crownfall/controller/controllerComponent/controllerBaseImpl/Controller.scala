package crownfall.controller.controllerComponent.controllerBaseImpl

import crownfall.controller.controllerComponent.{ControllerInterface, Event}
import crownfall.model.*
import crownfall.model.boardComponent.BoardInterface

private[controllerComponent] class Controller(initialBoard: BoardInterface, strategy: DamageStrategy = RatioDamage) extends ControllerInterface:

  private var current: BoardInterface = initialBoard

  private var currentState: GameState = Turn(Side.One)

  private val undoManager = UndoManager()

  def state: GameState = currentState

  def board: BoardInterface = current

  def move(from: Position, to: Position): Result[BoardInterface] =
    act(from, s"move ${from.notation} -> ${to.notation}", current.move(from, to))


  def attack(from: Position, to: Position): Result[BoardInterface] =
    act(from, s"attack ${from.notation} -> ${to.notation}", current.attack(from, to, strategy))

  def undo(): Result[BoardInterface] =
    undoManager.undoStep() match
      case Some(_) =>
        notifyObservers(Event.BoardChanged)
        Ok(current)
      case None    =>
        Err(GameError.NothingToUndo)

  def redo(): Result[BoardInterface] =
    undoManager.redoStep() match
      case Some(_) =>
        notifyObservers(Event.BoardChanged)
        Ok(current)
      case None    =>
        Err(GameError.NothingToRedo)

  def history: List[String] = undoManager.history.map(command => command.description)
  
  def quit(): Unit = notifyObservers(Event.Quit)

  private[controller] def snapshot: Snapshot = Snapshot(current, currentState)

  private[controller] def restore(snapshot: Snapshot): Unit =
    current = snapshot.board
    currentState = snapshot.state

  private def turnError(from: Position): Option[GameError] =
    current.troopAt(from).flatMap(troop => currentState.check(troop))

  private def act(from: Position, description: String, action: => Result[BoardInterface]): Result[BoardInterface] =
    turnError(from) match
      case Some(error) => Err(error)
      case None        =>
        val side = current.troopAt(from).map(troop => s"Side ${troop.owner}: ").getOrElse("")
        val result = action
        result match
          case Ok(newBoard) =>
            val before = snapshot
            val after = Snapshot(newBoard, currentState.next(newBoard))
            undoManager.doStep(ActionCommand(this, before, after, side + description))
            notifyObservers(Event.BoardChanged)
          case Err(_) =>
            ()
        result