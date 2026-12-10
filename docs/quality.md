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
- Code that only starts the application or performs console input and output is excluded from coverage (`Main`, `Gui`, `Tui.run`, `Tui.update`).
- Tests of a component's implementation live in the same package as the implementation. Tests outside a component use only its interface and factory.
- Every board implementation must pass the same contract tests (see below).

**Architecture**
- The layer rules and the component boundaries are checked by ArchUnit (see [architecture.md](architecture.md#verification)).

**Static analysis**
- The SonarQube quality gate must pass before a pull request is merged.

**Mutation testing**
- The total mutation score must be at least **80 %**. The build fails below this threshold.
- Mutants that only change the wording of messages, such as console output or exception messages, do not have to be killed. Tests verify the behavior, not the exact text.

## Test Doubles

A test double replaces a real dependency in a test, so that only one unit is tested at a time.

| Kind | What it does | Example in Crownfall |
|---|---|---|
| **Stub** | Returns fixed answers | `FixedDamage` in `ControllerAttackSpec`: a damage strategy with a fixed amount |
| **Spy** | Records how it was called | `CountingObserver` (counts and stores the events), `RecordingCommand` in `UndoManagerSpec` (logs which steps were called) |
| **Mock** | Checks expected calls automatically | ScalaMock mocks in `TuiMockSpec` and `ControllerMockSpec` |

The mock tests rely on the component interfaces:

- **`TuiMockSpec`** gives the `Tui` a mocked `ControllerInterface`. It checks that a typed move is forwarded with the right positions, that `quit` reaches the controller exactly once, and that an unknown command does not touch the controller at all.
- **`ControllerMockSpec`** gives the `Controller` a mocked `BoardInterface` that rejects a move. It checks that the controller passes the error on, keeps its history empty and keeps the very same board.

If such a test fails, the error is in the tested class, because all its dependencies are replaced.

## Contract Tests

The board component has two implementations, `Board` and `VectorBoard`. To test both without writing every test twice, the tests are written once as a contract:

- **`BoardContractSpec`** is an abstract spec. It gets a name and a function `(cols, rows, troops) => BoardInterface` and only uses the methods of the interface.
- **`BoardContractTest`** and **`VectorBoardContractTest`** are one-line subclasses that pass in their implementation. ScalaTest runs all contract tests once per implementation.
- **`BoardInterfaceSpec`** tests the factory and the classic starting setup, independent of the implementation chosen in `apply`.
- **`VectorBoardSpec`** covers the only check that cannot be reached through the factory: a grid whose rows have different lengths.

Results of different implementations are never compared with each other, because a `Board` is never equal to a `VectorBoard`. Each test only compares boards created by the same function.

## Running the Checks Locally

```
sbt clean coverage test coverageReport
sbt stryker
```