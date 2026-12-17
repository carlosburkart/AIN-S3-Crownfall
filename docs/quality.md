# Code Quality

## Tools

| Tool | Purpose |
|---|---|
| **ScalaTest** | Unit tests, written test-first |
| **ScalaMock** | Mocks for testing a component in isolation |
| **scoverage** / **Coveralls** | Code coverage |
| **SonarQube Cloud** | Static analysis and quality gate |
| **Stryker4s** | Mutation testing |
| **ArchUnit** | Architecture rules (see [architecture.md](architecture.md)) |
| **GitHub Actions** | Runs all checks automatically |

## Continuous Integration

Every push and pull request to `main` and `develop` runs the tests with coverage and uploads the results to Coveralls. Pull requests and `main` are additionally analyzed by SonarQube.

- Third-party actions are pinned to a commit hash.
- The workflow token only has read permission.
- The build only requires sbt and a JDK. All versions are defined in the project.

## Quality Rules

**Tests**
- All logic is covered by tests.
- Code that only starts the application, draws the window or performs console input and output is excluded from coverage (`Main`, `Gui`, `Tui.run`, `Tui.update`). The DI module and the start options are covered by tests.
- Tests of a component's implementation live in the same package as the implementation. Tests outside a component use only its interface and factory.
- Every board implementation must pass the same contract tests (see below).

**Architecture**
- The layer rules, the component boundaries and the composition root are checked by ArchUnit (see [architecture.md](architecture.md#verification)).

**Static analysis**
- The SonarQube quality gate must pass before a pull request is merged.

**Mutation testing**
- The total mutation score must be at least **80 %**. The build fails below this threshold.
- Mutants that only change the wording of messages, such as console output or exception messages, do not have to be killed. Tests verify the behavior, not the exact text.

## Test Doubles

A test double replaces a real dependency in a test, so that only one unit is tested at a time.

| Kind | What it does | Example in Crownfall |
|---|---|---|
| **Stub** | Returns fixed answers | `FixedDamage` in `ControllerAttackSpec` and `CrownfallModuleSpec`: a damage strategy with a fixed amount |
| **Spy** | Records how it was called | `CountingObserver` (counts and stores the events), `RecordingCommand` in `UndoManagerSpec` (logs which steps were called) |
| **Mock** | Checks expected calls automatically | ScalaMock mocks in `TuiMockSpec` and `ControllerMockSpec` |

The mock tests rely on the component interfaces:

- **`TuiMockSpec`** gives the `Tui` a mocked `ControllerInterface`. It checks that a typed move is forwarded with the right positions, that `quit` reaches the controller exactly once, and that an unknown command does not touch the controller at all.
- **`ControllerMockSpec`** gives the `Controller` a mocked `BoardInterface` that rejects a move. It checks that the controller passes the error on, keeps its history empty and keeps the very same board.

If such a test fails, the error is in the tested class, because all its dependencies are replaced.

## Testing the Dependency Injection

Guice reports a missing or wrong binding only when the program starts. The tests catch this already during `sbt test`:

- **`CrownfallModuleSpec`** builds an injector from the module and checks that it provides a controller, that it is always the **same** controller (singleton), that the controller starts with the classic board and that the TUI gets a `ColorRenderer`. With `Settings(plain = true)` it gets a `PlainRenderer`, with `trueDamage = true` the `TrueDamage` strategy.
- **Override test:** `Modules.override(CrownfallModule()).with(testModule)` replaces the board and the damage strategy with a small test board and a `FixedDamage` of 5. After an attack the enemy has exactly 5 hit points left. The fixed value is chosen so that the real strategy would give a different result, so the test only passes if the replacement really reaches the controller.
- **`SettingsSpec`** checks that the command line switches are read correctly and that unknown arguments are ignored.

## Contract Tests

The board component has two implementations, `Board` and `VectorBoard`. To test both without writing every test twice, the tests are written once as a contract:

- **`BoardContractSpec`** is an abstract spec. It gets a name and a function `(cols, rows, troops) => BoardInterface` and only uses the methods of the interface.
- **`BoardContractTest`** and **`VectorBoardContractTest`** are one-line subclasses that pass in their implementation. ScalaTest runs all contract tests once per implementation.
- **`BoardInterfaceSpec`** tests the factory and the classic starting setup, independent of the implementation chosen in `apply`.
- **`VectorBoardSpec`** covers the only check that cannot be reached through the factory: a grid whose rows have different lengths.

Results of different implementations are never compared with each other, because a `Board` is never equal to a `VectorBoard`. Each test only compares boards created by the same function.

## Architecture Rules in Action

To see what a violation looks like, a rule was broken on purpose: the `Tui` called `Guice.createInjector()` itself. ArchUnit reported exactly this one violation:

```text
Architecture Violation [Priority: MEDIUM] - Rule 'no classes that reside outside of package
'crownfall' should depend on classes that belong to any of [com.google.inject.Guice,
com.google.inject.Injector]' was violated:
Method <crownfall.aview.tui.Tui.update(crownfall.controller.controllerComponent.Event)> calls
method <com.google.inject.Guice.createInjector([Lcom.google.inject.Module;)> in (Tui.scala:17)
```

The report names the rule, the class and method, the kind of dependency and the line. After removing the call, all rules pass again. Using a hidden implementation such as `Controller` from outside its component is already stopped by the compiler, before ArchUnit runs.

## Running the Checks Locally

```
sbt clean coverage test coverageReport
sbt stryker
```