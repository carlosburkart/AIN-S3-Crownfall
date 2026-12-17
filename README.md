# Crownfall

[![Scala CI](https://github.com/carlosburkart/AIN-S3-Crownfall/actions/workflows/scala.yml/badge.svg)](https://github.com/carlosburkart/AIN-S3-Crownfall/actions/workflows/scala.yml)
[![Quality gate status](https://sonarcloud.io/api/project_badges/measure?project=carlosburkart_AIN-S3-Crownfall&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=carlosburkart_AIN-S3-Crownfall)
[![Coverage Status](https://coveralls.io/repos/github/carlosburkart/AIN-S3-Crownfall/badge.svg)](https://coveralls.io/github/carlosburkart/AIN-S3-Crownfall)
[![Mutation testing badge](https://img.shields.io/endpoint?style=flat&url=https%3A%2F%2Fbadge-api.stryker-mutator.io%2Fgithub.com%2Fcarlosburkart%2FAIN-S3-Crownfall%2Fmain)](https://dashboard.stryker-mutator.io/reports/github.com/carlosburkart/AIN-S3-Crownfall/main)

A turn-based strategy game for two players, written in Scala 3 for the Software Engineering course at HTWG Konstanz.
It can be played in a graphical window and in the console at the same time.

## Game Idea

Two armies of knights, archers and mages face each other on an 8×8 board. Similar to chess, the players move their troops across the board.
Unlike chess, every troop has stats such as hit points, attack, defense, range and movement, and some troops can attack from a distance.
The goal is to defeat the enemy army.

## Getting Started

### Requirements

To build the project from source, you need:

- JDK 21 or newer
- [sbt](https://www.scala-sbt.org/download/)

Scala, all libraries and the exact sbt version are defined in the project and downloaded automatically on the first build.

### Start the Game

Clone the repository and run Crownfall:

```bash
git clone https://github.com/carlosburkart/AIN-S3-Crownfall.git
cd AIN-S3-Crownfall
sbt run
```

This opens the game window and keeps the console active. Both can be used at the same time.

### Start Options

| Option | Effect |
|---|---|
| `--plain` | Shows the board in the console without colors |
| `--true-damage` | Uses the alternative damage formula: the damage equals the attack, defense is ignored |

With sbt, put the options inside the quotes:

```bash
sbt "run --plain --true-damage"
```

### Download and Run

Crownfall can also be started without installing sbt.

Download `crownfall.jar` from the [GitHub Releases](https://github.com/carlosburkart/AIN-S3-Crownfall/releases) page.

**Requirements:**
- Java 21 or newer

Start the game with:

```bash
java -jar crownfall.jar
```

The start options work the same way, e.g. `java -jar crownfall.jar --plain`.

The JAR contains the application and its required Scala dependencies.

> **Note:** The JAR also bundles JavaFX for the GUI, but only for the operating system it was built on.
> The release JAR is built on Linux. On Windows or macOS, start the game with `sbt run` or build the JAR locally (see [Build Executable JAR](#build-executable-jar)).

## How to Play

### The Board

```text
  A B C D E F G H
8 . m . . . . m .
7 k a k . . k a k
6 . k . . . . k .
5 . . . . . . . .
4 . . . . . . . .
3 . K . . . . K .
2 K A K . . K A K
1 . M . . . . M .
```

| Symbol | Troop |
|---|---|
| `K` / `k` | Knight |
| `A` / `a` | Archer |
| `M` / `m` | Mage |
| `.` | Empty field |

In the console, uppercase letters (blue) belong to side One, lowercase letters (red) to side Two.
The game window shows the board as isometric pixel art: side One is white and stands at the bottom, side Two is red.

### Troop Stats

| Troop | HP | Attack | Defense | Range | Movement |
|---|---|---|---|---|---|
| Knight | 10 | 4 | 5 | 1 | 1 |
| Archer | 6 | 6 | 2 | 3 | 1 |
| Mage | 4 | 8 | 1 | 2 | 1 |

### Playing in the Window

| Action | How |
|---|---|
| Select a troop | Click the field it stands on (the field is highlighted in white) |
| See possible actions | After selecting, reachable fields show a white dot and attackable enemies are highlighted in red |
| Move | Select a troop, then click an empty field |
| Attack | Select a troop, then click an enemy troop |
| Switch selection | Click another own troop |
| Deselect | Click the selected troop again |
| Undo / Redo / Quit | Buttons at the top of the window |

The sidebar shows whose turn it is. The status line at the bottom shows errors and the result of every attack.

### Commands in the Console

Fields are given like on a chess board: a letter for the column and a number for the row, e.g. `C2`.

Uppercase and lowercase letters are both accepted.

| Command | Description |
|---|---|
| `move C2 C3` | Moves the troop on C2 to C3 |
| `attack C2 C3` | The troop on C2 attacks the troop on C3 |
| `undo` | Takes back the last action |
| `redo` | Repeats the last undone action |
| `info C2` | Shows the stats of the troop on C2 |
| `history` | Lists all actions that can be undone |
| `help` | Lists all commands |
| `quit` | Ends the game |

Every action in the console is shown in the window immediately, and the other way round.
Quitting in one of them (`quit`, the Quit button or closing the window) ends both.

### Turns

Side One begins. In each turn, the player on turn performs one action: either `move` or `attack`. After that, it is the other player's turn. An action that is not allowed does not cost a turn.

### Movement Rules

A troop can only move if:

- The target field is on the board.
- The target field is empty.
- The target is within its movement range (diagonal steps count as one field).

If a move is not allowed, the game shows the reason and you can try again.

### Attack Rules
A troop can only attack if:

- there is a troop on the target field.
- the target belongs to the opponent.
- the target is within its range (diagonal steps count as one field).

The attacker stays on its field. The damage depends on the attack of the attacker and the defense of the target:

```
damage = attack × 5 / (defense + 5)
```
A defense of 5 halves the damage. A troop whose hit points drop to 0 is removed from the board.
After every attack, the game reports the damage and the hit points left.

If an attack is not allowed, the game shows the reason and you can try again.

### Winning

The game ends as soon as one side has no troops left. The other side wins.
Afterwards, the last action can still be undone with `undo` or the Undo button.

## Current State

| Feature | Status |
|---|---|
| Board, troops and starting setup | Done |
| Movement with rule checks | Done |
| Text user interface | Done |
| Combat (melee and ranged) | Done |
| Turns and win condition | Done |
| Undo, redo and history | Done |
| Graphical user interface (ScalaFX), playable together with the TUI | Done |
| Isometric pixel art graphics | Done |
| Start options (`--plain`, `--true-damage`) | Done |
| Terrain | Planned |
| Buildings to train and upgrade troops | Planned |

## Development

### Architecture

Crownfall uses a layered MVC architecture with the observer pattern.
The model is immutable, and the layer rules are checked automatically by tests.
Besides the observer pattern, the code uses Strategy, State, Template Method,
Chain of Responsibility, Command and Humble Object. Game actions return the own monad `Result`.

The text and the graphical user interface are two independent observers of the same controller.
The controller sends events (`BoardChanged`, `Quit`), and each view reacts on its own.

The board and the controller are components with their own interfaces (`BoardInterface`, `ControllerInterface`).
Code outside a component only uses its interface and creates it through a factory. The implementations are hidden,
which is enforced by the compiler and by ArchUnit rules.

The board component has two implementations (`Board` and `VectorBoard`). One line in the factory decides which one the game uses.

The components are wired with **dependency injection** (Google Guice with scala-guice). A module in the root package binds every interface to an implementation, and `Main` gets all components from the injector. The start options only change this module, not the components.

```text
src/main/scala/crownfall/
├── model/                          Game data and rules (immutable)
│   └── boardComponent/             Board component
│       ├── BoardInterface.scala    Interface and factory
│       ├── BoardBase.scala         Shared game logic, Rule.scala: game rules (hidden)
│       ├── boardBaseImpl/          Implementation with a Map (hidden)
│       └── boardVectorImpl/        Implementation with a grid of Vectors (hidden)
├── controller/
│   └── controllerComponent/        Controller component
│       ├── ControllerInterface.scala  Interface and factory
│       └── controllerBaseImpl/     Implementation: current game state, commands, undo (hidden)
├── aview/                          Texts shared by both views (BoardRenderer)
│   ├── tui/                        Text user interface: rendering, input parsing, game loop
│   └── gui/                        Graphical user interface (ScalaFX): board, click handling
├── util/                           Generic building blocks (observer pattern)
├── Settings.scala                  Start options from the command line
├── CrownfallModule.scala           Dependency injection: which implementation belongs to which interface
└── Main.scala                      Creates the injector and starts both views
```

The images of the game window (tiles, troops and overlays) and its styles are stored in `src/main/resources`.

More information: [Architecture Documentation](docs/architecture.md)

### Tests and Quality

Run the tests locally:

```bash
sbt test
```

GitHub Actions automatically checks the project on pushes and pull requests.

The CI pipeline includes:

- **Cross-platform testing:** Tests run on Ubuntu and Windows.
- **Code coverage:** Coverage is reported to Coveralls.
- **Static analysis:** Code quality is checked using SonarQube Cloud.
- **Mutation testing:** Stryker4s is used on `main`.

The drawing code of the window (`Gui`) is excluded from coverage and mutation testing. The click logic is extracted into `Selection` and fully covered by unit tests.

Thanks to the component interfaces, the `Tui` and the `Controller` are also tested in isolation with ScalaMock mocks. Both board implementations run through the same contract tests. The dependency injection module is tested as well, including a test that replaces single bindings.

SonarQube analysis and Coveralls reporting are executed only on Ubuntu to avoid duplicate reports.

More information: [Quality Documentation](docs/quality.md)

### Build Executable JAR

Crownfall uses `sbt-assembly` to create an executable JAR containing the application and its required dependencies.

Build the JAR locally:

```bash
sbt clean assembly
```

The generated file is located at:

```text
target/scala-3.9.0/crownfall.jar
```

Run it using:

```bash
java -jar target/scala-3.9.0/crownfall.jar
```

A locally built JAR contains JavaFX for your own operating system.

### Continuous Integration

The GitHub Actions workflow is defined in:

```text
.github/workflows/scala.yml
```

The build matrix runs tests on:

- `ubuntu-latest`
- `windows-latest`

Both operating systems are tested independently.

SonarQube and Coveralls run only on Ubuntu.

### Continuous Delivery

The release workflow is defined in:

```text
.github/workflows/release.yml
```

Whenever a version tag matching `v*` is pushed, GitHub Actions automatically:

1. Checks out the repository.
2. Sets up Java 21 and sbt.
3. Runs the automated tests.
4. Builds the executable `crownfall.jar` using `sbt-assembly`.
5. Creates a GitHub Release and uploads the JAR file.

For example, a version tag could be:

```text
v0.3.0
```

Release artifacts are available on the [GitHub Releases](https://github.com/carlosburkart/AIN-S3-Crownfall/releases) page after a successful release workflow.

### Git Workflow

The project follows a branch-based development workflow:

- `main` contains released versions.
- `develop` collects completed features.
- `feature/*` branches are used for development.
- Feature branches are merged into `develop` through pull requests.

Version numbers follow [Semantic Versioning](https://semver.org/).

Versions below `1.0.0` are still in development.

## Team

- Mamoon Akhter
- Carlos Burkart