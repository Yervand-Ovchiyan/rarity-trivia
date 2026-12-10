# Prompt 02: context, requirements, and use cases

## Goal

Write the project context, the requirements, and the use cases before any game code. The acceptance tests in prompt 05 are built from these use cases.

## Read first

* `CLAUDE.md`
* `docs/design-decisions.md` sections 1, 3 to 11, 16
* Skills `ero-writing-style` and `plantuml-diagrams`

## Tasks

1. Write `docs/context-and-requirements.md`:
   * Context: what the game is, who plays it, that it is Part 1 (the monolith) of a class final, and that it makes no outside API calls.
   * Functional requirements, numbered FR1, FR2, and so on. One testable sentence each.
   * Non functional requirements, numbered NFR1 and so on: one command to run, one deployable jar, runs on Java 21 or newer, data kept between runs, seed data clearly labeled as not real survey results, unit and acceptance tests.
2. Write `docs/use-cases.md`. Use IDs UC1 and up. Cover at least: choose category and mode, start a game, answer a question, see the rarity result, finish and see the total, try an action the current game state does not allow. For each use case: actor, preconditions, main flow, alternate flows, postconditions, and the requirement IDs it covers. Add a line "Acceptance tests:" and leave the test names as "added in prompt 05".
3. Draw the use case diagram as `docs/uml/use-cases.puml`, render it to PNG, and embed it at the top of `docs/use-cases.md`.

## Done when

* Both docs exist and every FR is covered by at least one use case.
* The diagram renders and the PNG is readable.
* The dash check from the `ero-writing-style` skill finds nothing in the files you wrote.

## Stop

Print the step report and follow the commit protocol in `CLAUDE.md`.
