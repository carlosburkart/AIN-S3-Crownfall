# Architecture

Crownfall follows a strict **layered MVC architecture**. Each layer only depends on the layers below it.

```mermaid
flowchart TB
    aview["aview (View)"] --> controller
    aview --> model
    controller --> model
    aview --> util
    controller --> util
```

| Package | Responsibility | May depend on |
|---|---|---|
| `model` | Game data and rules. Completely immutable. | — |
| `util` | Generic building blocks without game logic | — |
| `controller` | Holds the current game state, executes commands, keeps the undo history, notifies observers | `model`, `util` |
| `aview` | User interfaces: shared texts (`BoardRenderer`), text UI (`aview.tui`) and graphical UI (`aview.gui`) | `controller`, `model`, `util` |
| `Main` | Creates and wires all components | everything |

Upward dependencies and cycles between packages are not allowed. Inside `aview`, the TUI and the GUI do not depend on each other. Code that both need (e.g. `BoardRenderer`) lives directly in `aview`.

## Design Decisions

- **Immutable model.** Every action returns a new board instead of changing the existing one. The only mutable state is the reference to the current board in the `Controller`.
- **Event-based observer pattern.** The controller notifies registered views without knowing them. It sends an `Event` (`BoardChanged` or `Quit`), so each view can react differently, e.g. redraw or shut down. The observer in `util` is generic (`Observer[E]`), so `util` does not depend on the controller. New views can be added without changing the controller.
- **Two equal views.** The TUI and the GUI run at the same time and both observe the same controller. An action in one view is shown in the other one immediately.
- **Input belongs to the controller.** The parsed user input (`Input`) lives in `controller`, not in the view, to avoid a cycle between both layers.
- **Errors as types.** The model reports errors as `GameError`. Turning them into text for the player is the responsibility of the view.
- **No `null`, no `try`-`catch`.** Missing values are `Option`, failing code is wrapped in `Try`. All game actions return the own monad `Result`.

## Design Patterns

| Pattern | Classes | Problem it solves |
|---|---|---|
| **Observer** | `util.Observable[E]`, `util.Observer[E]`, `controller.Event`; observed by `Tui` and `Gui` | The controller notifies views about changes without knowing them. The event tells each view what happened. |
| **Strategy** | `model.DamageStrategy`, `RatioDamage`, `TrueDamage`; used by `Board.attack` | The damage formula is exchangeable. The strategy is chosen in `Main` and passed to the `Controller`. A new formula does not change `Board`. |
| **State** | `model.GameState`, `Turn`, `GameOver`; held by `Controller` | Whether a troop may act depends on the phase of the game. Each state answers this itself (`check`) and decides which state follows (`next`). The controller has no `if` for the game phases. |
| **Template Method** | `aview.tui.Renderer`, `PlainRenderer`, `ColorRenderer` | Drawing the board always follows the same steps (`final def render`). Subclasses only decide how a troop is drawn (`troopCell`). Replaces a boolean color flag. |
| **Command** | `controller.Command`, `ActionCommand`, `UndoManager` | Every successful action becomes a command object that knows the game situation before and after (`Snapshot`). The `UndoManager` keeps them on an undo and a redo stack. Because the model is immutable, undo simply restores the earlier snapshot. |
| **Chain of Responsibility** | `model.Rule` and its rules; chains `Board.moveRules`, `Board.attackRules` | Each rule of `move` and `attack` is its own object. The action is passed along the chain until the first rule reports an error. A new rule, e.g. for terrain, is added to the list without changing `move`. The GUI reuses the same chains to highlight reachable fields and attackable enemies (`Board.reachableFields`, `Board.attackableFields`), so it never duplicates a game rule. |
| **Humble Object** | `aview.gui.Gui`, `aview.gui.Selection` | UI code is hard to test automatically. `Gui` is kept "humble": it only draws and forwards clicks. All decisions about a click (select, move, attack, deselect) are made by the pure class `Selection`, which is fully unit-tested. |

Strategy, State and Chain of Responsibility share the same structure (a trait with several implementations) but differ in purpose: a strategy is **chosen from outside**, a state **chooses its successor itself**, and in a chain **all handlers are asked in turn** until one stops the action.

## Monads

| Monad | Where | Why |
|---|---|---|
| `Option` | `Board.troopAt`, `Rule.check`, `GameState.check`, `UndoManager.undoStep`, `Tui.run`, `Selection` | A value may be missing, e.g. no troop on a field, no more input (`StdIn.readLine` returns `null` at the end of the input), no selected field or no action after a click. |
| `Try` | `Board.attack` | The damage strategy is exchangeable code. If it fails or returns negative damage, the attack is cancelled with `InvalidDamage` instead of crashing the game. |
| **`Result`** (own) | `model.Result` with `Ok` and `Err`; returned by all game actions in `Board` and `Controller` | Own monad with a good and a bad state, like `Either`. It has `map`, `flatMap` and `filter`, so `Board.attack` is written as a for-comprehension. `Result.fromOption` and `Result.fromTry` connect it to `Option` and `Try`. The monad laws are covered by tests. |

## Views and Threading

```text
aview
├── BoardRenderer   texts shared by both views
├── tui             console view: Tui, Renderer, InputParser
└── gui             ScalaFX view: Gui, Selection (styles in resources/crownfall.css)
```

- **Two threads.** JavaFX takes over the main thread (`gui.main` in `Main`). The TUI reads its input on a separate daemon thread, so it never blocks the window.
- **Thread safety.** An action typed in the console triggers the GUI's `update` on the TUI thread. JavaFX only allows UI changes on its own application thread, so the GUI hands the redraw over with `Platform.runLater`.
- **Quitting.** Every way to quit (`quit` in the console, the Quit button, closing the window) calls `controller.quit()`. The controller sends `Event.Quit` to all observers, so both views end together.
- **Click handling.** The GUI keeps the current `Selection`. A click returns a new `Selection` and maybe an `Input` (`Move` or `Attack`), which the GUI passes to the controller. Whether an action is allowed is still decided by the model, not by the view.
- **Testing.** `Gui.scala` is excluded from coverage and mutation testing because it only contains drawing code. `Selection` is covered by unit tests.

## Verification

The layer rules are checked automatically by the ArchUnit tests in `ArchitectureSpec`.