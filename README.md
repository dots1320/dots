# Lab: Testing and Debugging 2048

Seminar in Software Engineering

## Overview

This repository contains a Java implementation of the game [2048](https://en.wikipedia.org/wiki/2048_(video_game)).
Some of it is missing, and the rest was written in a hurry: **the code you are given contains several bugs**,
injected on purpose. We do not tell you how many there are or where they are.

You will:

1. complete the missing parts of the implementation,
2. write unit tests from the specification,
3. measure how good your tests are, with code coverage and mutation analysis,
4. use your tests to find the bugs, then locate and fix them with a debugger.

## Learning objectives

- Implement methods from a precise specification (the Javadoc contracts).
- Design unit tests with JUnit 5 from the specification: input partitions, boundary values, and oracles
  that check everything the specification promises.
- Measure test adequacy with JaCoCo (statement and branch coverage) and PIT (mutation score), and use
  the measurements to improve a test suite.
- Find bugs systematically, and locate their causes with a debugger, distinguishing the **fault** (the wrong
  code), the **error** (the wrong state it produces) and the **failure** (the wrong observable behavior).
- Report bugs clearly and fix them with minimal, regression-tested changes.

## Getting started

You need **JDK 21 or newer**, **Maven 3.6 or newer**, and an IDE with a debugger (IntelliJ IDEA, VS Code with the
Java extensions, or Eclipse).

```bash
mvn compile            # build
mvn compile exec:java  # play the game in the terminal (after Phase 1)
mvn test               # run the tests
```

Commit early and often. Use the tags requested below so we can see how your work evolved.

## The game

The board is a square grid of cells (4 x 4 by default). A cell is either empty or holds a tile whose value is a
power of two (2, 4, 8, ...). The full rules are in the Javadoc of `Board`; in short:

- A **move** (left, right, up or down) slides every tile as far as possible in that direction. When two tiles
  with the same value collide, they merge into one tile with twice the value, and the **score** increases by
  the value of the new tile.
- A tile produced by a merge does not merge again in the same move: moving `[2, 2, 4, _]` left gives
  `[4, 4, _, _]`.
- When three or more equal tiles are in line, the tiles closest to the edge they move towards merge first:
  moving `[2, 2, 2, _]` left gives `[4, 2, _, _]`; moving it right gives `[_, _, 2, 4]`.
- A move returns `true` if and only if it changed the board. Moves never add tiles: after each move that
  changed the board, the game calls `addRandomTile()`, which puts a 2 (probability 0.9) or a 4
  (probability 0.1) in a random empty cell.
- You **win** when a tile reaches 2048. You **lose** when the board is full and no two adjacent cells
  (horizontally or vertically) can merge.

### The code

All classes are in `src/main/java/cn/edu/gtiit/game2048`.

| Class | Responsibility |
|---|---|
| `Cell` | An immutable cell: empty (value 0) or a tile whose value is a power of two ≥ 2. |
| `Board` | The grid, the score, the moves, random tiles, and the winning and losing conditions. `Board.Position` and `Board.Direction` are nested types. |
| `MainCLI` | Text interface: reads W, A, S, D, Q from the keyboard. Not unit tested. |

Two features of `Board` exist to make testing easier:

- `Board.of(int[][] values)` creates a board with exactly the given cells, score 0 and **no random tiles**.
  Use it to set up the situation each test needs.
- `new Board(size, new Random(seed))` and `Board.of(values, new Random(seed))` make every random choice
  reproducible.

## Phase 1: Complete the implementation

Eight methods are marked `TODO (Phase 1)` and currently throw `UnsupportedOperationException`:

- `Cell`: `canMergeWith`, `mergeWith`
- `Board`: `getEmptyPositions`, `hasEmptyCells`, `isFull`, `getMaxValue`, `isWinningBoard`, `move`

Implement each one exactly as its Javadoc specifies. Do not change their signatures or their documentation.

**Done when** `mvn test` passes the four sample tests and you can play a game with `mvn compile exec:java`.
Commit and tag your work as `phase-1`.

## Phase 2: Unit testing

Write your tests in `src/test/java/cn/edu/gtiit/game2048/`, extending the sample classes `CellTest` and
`BoardTest`.

Requirements:

- At least one test for every public method of `Cell` and `Board`, and as many as needed for methods with
  rich behavior (the moves, above all).
- **Design the tests from the specification**, not from the code. For each method, list the characteristics
  of its inputs, split them into blocks, and choose values for each block and for the boundaries between
  blocks. Think, for instance, of the direction of a move, how many tiles a line holds, gaps between tiles,
  equal and different neighbours, the size of the board, positions at the edges and just outside the board,
  and valid and invalid cell values.
- **Check everything the specification promises**: the resulting cells, the score, the value returned, the
  exceptions thrown, and what must stay unchanged. A test without a precise check cannot reveal a bug.
- **Keep tests deterministic**: build boards with `Board.of(...)` and use seeded `Random`s. For random
  behavior, check properties (for example: exactly one new tile, worth 2 or 4, in a cell that was empty) and,
  over many repetitions, frequencies.
- Give each test a name that says what it checks.

Some of your tests **will fail**: that is the point. When a test fails, first re-read the specification to make
sure the test is right. Never change a correct test to make it pass.

Commit and tag your work as `tests-v1`.

## Phase 3: Coverage

Measure the coverage of your test suite. Tests are expected to fail at this stage, so tell Maven not to stop:

```bash
mvn clean test -Dmaven.test.failure.ignore=true jacoco:report
```

Open `target/site/jacoco/index.html`. Red lines were never executed; yellow lines have branches that were
never taken.

1. Record the **instruction (statement)** and **branch** coverage of `Cell` and `Board` in `REPORT.md` (baseline).
2. Add tests for what is not covered, guided by the specification. Aim for at least **90% branch coverage**
   of `Cell` and `Board`.
3. Record the new figures.

Remember that coverage tells you what your tests executed, not what they checked.

Commit and tag your work as `tests-v2`.

## Phase 4: Bug finding and debugging

For **each** bug that your failing tests reveal:

1. **Reproduce** it with the smallest failing test you can write.
2. **Open an issue** in your repository using the *Bug report* template (`.github/ISSUE_TEMPLATE`).
3. **Locate the fault with the debugger.** Set a breakpoint, step through the code, and watch the variables
   until you find the first point where the program state is wrong. Work like a scientist: state a
   hypothesis about the cause, predict what you will observe, check it, and refine. Do not change code at
   random.
4. **Explain** in the issue how the fault produces a wrong state and how that state becomes the failure you
   observed.
5. **Fix** the fault with the smallest change that makes the code meet its specification. Commit the fix on
   its own, with a message that references the issue (`Fix #3: ...`), and close the issue.
6. **Rerun the whole suite** to make sure the fix broke nothing else. Keep the test as a regression test.

The bugs are in the code you were given, not in the specifications. Do not change any Javadoc, and do not
change the signatures of public methods. You may add private helper methods.

Some bugs only show up with very specific inputs. If all your tests pass, it does not mean that no bugs are
left: Phase 5 will help you judge that.

Commit and tag your work as `fixed`.

## Phase 5: Mutation analysis and final metrics

PIT only runs when **all tests pass**, so do this after fixing the bugs you found.

```bash
mvn clean test-compile pitest:mutationCoverage
```

Open `target/pit-reports/index.html`.

1. Record the **mutation score** of `Cell` and `Board` in `REPORT.md`.
2. Study the surviving mutants. For each one, either add a test that kills it, or explain why it is
   **equivalent** to the original code (no test can kill it).
3. Aim for at least **85% mutation score** on `Cell` and `Board`. If a new test fails, you have probably
   found another bug: go back to Phase 4.
4. Record the final coverage and mutation figures.

Commit and tag your work as `final`.

## Deliverables

- Your repository with the complete implementation, the tests and the fixes, with the tags `phase-1`,
  `tests-v1`, `tests-v2`, `fixed` and `final`.
- One issue per bug, closed by the commit that fixes it.
- `REPORT.md` completed: the metrics at each stage, the bugs found, the analysis of surviving mutants, and a
  short reflection.

## Command summary

| Goal | Command | Output |
|---|---|---|
| Compile | `mvn compile` | `target/classes` |
| Play | `mvn compile exec:java` | terminal |
| Run tests | `mvn test` | console, `target/surefire-reports` |
| Coverage | `mvn clean test -Dmaven.test.failure.ignore=true jacoco:report` | `target/site/jacoco/index.html` |
| Mutation analysis | `mvn clean test-compile pitest:mutationCoverage` | `target/pit-reports/index.html` |
