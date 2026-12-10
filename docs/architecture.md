# Architecture

Crownfall follows a strict **layered MVC architecture**. Each layer only depends on the layers below it. Inside the layers, the board and the controller are **components** that are only used through their interfaces (see [Components](#components)).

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
| `model` | Game data and rules. Completely immutable. Contains the board component (`model.boardComponent`) and the data types shared by all components (`Position`, `Troop`, `Side`, `GameError`, `Result`, `GameState`, `DamageStrategy`). | — |
| `util` | Generic building blocks without game logic | — |
| `controller` | Holds the current game state, executes commands, keeps the undo history, notifies observers. Implemented as the controller component (`controller.controllerComponent`). | `model`, `util` |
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
| **Strategy** | `model.DamageStrategy`, `RatioDamage`, `TrueDamage`; used by `BoardBase.attack` | The damage formula is exchangeable. The strategy is chosen in `Main` and passed to the `Controller`. A new formula does not change the board. |
| **State** | `model.GameState`, `Turn`, `GameOver`; held by `Controller` | Whether a troop may act depends on the phase of the game. Each state answers this itself (`check`) and decides which state follows (`next`). The controller has no `if` for the game phases. |
| **Template Method** | `aview.tui.Renderer`, `PlainRenderer`, `ColorRenderer` | Drawing the board always follows the same steps (`final def render`). Subclasses only decide how a troop is drawn (`troopCell`). Replaces a boolean color flag. |
| **Template Method** | `boardComponent.BoardBase`, `Board`, `VectorBoard` | `move`, `attack`, `hasTroops`, `reachableFields` and `attackableFields` are written once in `BoardBase`. They only use `troopAt` and the two steps `place` and `clear`. Each implementation only decides how troops are stored. |
| **Command** | `controller.Command`, `ActionCommand`, `UndoManager` | Every successful action becomes a command object that knows the game situation before and after (`Snapshot`). The `UndoManager` keeps them on an undo and a redo stack. Because the model is immutable, undo simply restores the earlier snapshot. |
| **Chain of Responsibility** | `boardComponent.Rule` and its rules; chains `Rule.moveRules`, `Rule.attackRules` | Each rule of `move` and `attack` is its own object. The action is passed along the chain until the first rule reports an error. A new rule, e.g. for terrain, is added to the list without changing `move`. The GUI reuses the same chains to highlight reachable fields and attackable enemies (`reachableFields`, `attackableFields`), so it never duplicates a game rule. |
| **Humble Object** | `aview.gui.Gui`, `aview.gui.Selection` | UI code is hard to test automatically. `Gui` is kept "humble": it only draws and forwards clicks. All decisions about a click (select, move, attack, deselect) are made by the pure class `Selection`, which is fully unit-tested. |
| **Factory (Port)** | `BoardInterface.initial`, `BoardInterface.apply`, `ControllerInterface.apply` | Code outside a component must not know which class implements it. The factory in the companion object of the interface is the only place that creates the implementation, so it can be exchanged in one spot. `BoardInterface.initial` builds through `apply`, so a single line in `apply` decides between `Board` and `VectorBoard`. |

Strategy, State and Chain of Responsibility share the same structure (a trait with several implementations) but differ in purpose: a strategy is **chosen from outside**, a state **chooses its successor itself**, and in a chain **all handlers are asked in turn** until one stops the action.

## Monads

| Monad | Where | Why |
|---|---|---|
| `Option` | `Board.troopAt`, `Rule.check`, `GameState.check`, `UndoManager.undoStep`, `Tui.run`, `Selection` | A value may be missing, e.g. no troop on a field, no more input (`StdIn.readLine` returns `null` at the end of the input), no selected field or no action after a click. |
| `Try` | `BoardBase.attack` | The damage strategy is exchangeable code. If it fails or returns negative damage, the attack is cancelled with `InvalidDamage` instead of crashing the game. |
| **`Result`** (own) | `model.Result` with `Ok` and `Err`; returned by all game actions in `Board` and `Controller` | Own monad with a good and a bad state, like `Either`. It has `map`, `flatMap` and `filter`, so `BoardBase.attack` is written as a for-comprehension. `Result.fromOption` and `Result.fromTry` connect it to `Option` and `Try`. The monad laws are covered by tests. |

## Components

The board and the controller are **components**: each one is stable to the outside, flexible on the inside and offers a minimal interface.

```mermaid
flowchart LR
    subgraph aview
        Tui
        Gui
    end
    subgraph controllerComponent
        CI(["ControllerInterface"])
        Controller["controllerBaseImpl.Controller"]
    end
    subgraph boardComponent
        BI(["BoardInterface"])
        Base["BoardBase"]
        Board["boardBaseImpl.Board"]
        VBoard["boardVectorImpl.VectorBoard"]
    end
    Main --> CI
    Main --> BI
    Tui --> CI
    Gui --> CI
    Tui --> BI
    Gui --> BI
    Controller -. implements .-> CI
    Controller --> BI
    Base -. implements .-> BI
    Board --> Base
    VBoard --> Base
```

```text
model/boardComponent/
├── BoardInterface.scala            interface + factory (port)
├── BoardBase.scala                 shared game logic of all boards (hidden)
├── Rule.scala                      move and attack rules (hidden)
├── BoardVariations.scala           starting setups, e.g. classic (hidden)
├── boardBaseImpl/                  Board: troops in a Map (hidden)
└── boardVectorImpl/                VectorBoard: troops in a grid of Vectors (hidden)
controller/controllerComponent/
├── ControllerInterface.scala       interface + factory (port)
├── Event.scala, Input.scala        public types used by the views
└── controllerBaseImpl/             Controller, UndoManager, Command, ActionCommand, Snapshot (hidden)
```

### Principles

- **Dependency Inversion.** Higher layers only depend on abstractions: the views on `ControllerInterface`, the controller and the game state on `BoardInterface`. Only the factories know the implementations.
- **Interface Segregation.** An interface only contains what its users actually call. The members were chosen by collecting every access from outside the component, not by extracting all public methods.
- **Port.** Each component has exactly one public entry point: its interface and the factory in the interface's companion object. Everything else is `private[...]` to the component.
- **Shared data types stay outside.** Small immutable values such as `Position`, `Troop`, `Side`, `GameError` and `Result` are the common language between the components and have no interfaces of their own.

### Board interface

| Member | Used from outside by | Part of the interface |
|---|---|---|
| `troopAt` | `Controller`, `Tui`, `Gui`, `Renderer`, `BoardRenderer`, `Selection` | yes |
| `move`, `attack` | `Controller` | yes |
| `cols`, `rows` | `Gui`, `Renderer` | yes |
| `reachableFields`, `attackableFields` | `Gui` | yes |
| `hasTroops` | `GameState` | yes |
| `troops` | — | no, replaced by `hasTroops` |
| `isInside`, `positions`, `place`, `clear`, `copy` | — | no, internal |
| `Rule.moveRules`, `Rule.attackRules` | — | no, internal |
| `initial`, constructor | `Main`, tests | no, offered by the factory instead |

`GameState` used to search the board's `troops` map to find out whether the opponent has troops left. This exposed how the board stores its troops. The new method `hasTroops(side)` lets the board answer the question itself, so another implementation can store its troops differently.

### Two board implementations

The board component contains two implementations of `BoardInterface`. They show that the interface does not depend on how a board stores its troops.

| | `Board` (`boardBaseImpl`) | `VectorBoard` (`boardVectorImpl`) |
|---|---|---|
| Storage | `Map[Position, Troop]`, only occupied fields | `Vector[Vector[Option[Troop]]]`, one entry per field |
| `troopAt` | looks up the map | reads `grid(row)(col)`, `None` outside the board |
| `place`, `clear` | adds or removes a map entry | replaces one field with `updated` |
| Created by | `Board(cols, rows, troops)` | `VectorBoard.fromTroops(cols, rows, troops)` |

- **Shared logic.** Everything else lives in the trait `BoardBase` (Template Method). The game rules are written against `BoardInterface`, not against a concrete board, so both implementations use exactly the same rules.
- **Switch.** `BoardInterface.apply` is the only place that names an implementation. Changing this one line switches the whole game to the other board. The rest of the application, including all tests outside the component, stays unchanged.
- **Starting setups.** The classic setup is stored once in `BoardVariations.classic` as a `BoardSetup` (size and troops). `BoardInterface.initial` passes it to `apply`, so it works with every implementation.

### Controller interface

`board`, `state`, `history`, `move`, `attack`, `undo`, `redo` and `quit` are used by the views. `snapshot` and `restore` are only used by `ActionCommand` inside the component and stay hidden. The interface extends `Observable[Event]` so that `Main` can register the views.

### Testing the components

- Tests of an implementation live in the same package as the implementation and may use its internals.
- Tests outside a component create boards and controllers only through the factories.
- **Contract tests.** `BoardContractSpec` is an abstract spec with all board tests. It only uses the methods of `BoardInterface` and receives a function that creates a board. `BoardContractTest` and `VectorBoardContractTest` pass in `Board` and `VectorBoard`, so every test runs against both implementations. A new implementation only needs one more line to be tested completely.
- With **ScalaMock**, a component can be tested in isolation: `TuiMockSpec` checks the `Tui` against a mocked `ControllerInterface`, `ControllerMockSpec` checks the `Controller` against a mocked `BoardInterface` (see [quality.md](quality.md)).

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

The component boundaries are guarded twice:

1. **By the compiler.** The implementations are `private[boardComponent]` and `private[controllerComponent]`. Scala code outside a component cannot even compile if it uses them.
2. **By ArchUnit.** Scala's qualified `private[...]` does not exist in the JVM, so in the bytecode these classes are public. ArchUnit checks the bytecode and fails if any class outside a component depends on its implementation.

| ArchUnit rule | What it ensures |
|---|---|
| The board component hides its implementations | No class outside `boardComponent` depends on `boardBaseImpl` or `boardVectorImpl` |
| The controller component hides its implementation | No class outside `controllerComponent` depends on `controllerBaseImpl` |
| The views only know the controller interface | No class in `aview` depends on `controllerBaseImpl` |
| GUI and TUI are independent | `aview.gui` and `aview.tui` do not depend on each other |
| The components are free of cycles | The board component never depends on the controller component |