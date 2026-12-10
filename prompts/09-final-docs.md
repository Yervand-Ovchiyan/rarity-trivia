# Prompt 09: final docs and UML

## Goal

Write the remaining submission docs and diagrams from the code that is really in the repo at `v2`.

## Read first

* `CLAUDE.md`
* `docs/design-decisions.md` sections 13, 14, 15, 17
* `docs/refactoring-summary.md` (the line count tables)
* Skills `ero-writing-style` and `plantuml-diagrams`

## Tasks

1. UML in `docs/uml/`, rendered to PNG:
   * `class-v1.puml`: the version 1 classes (check out tag `v1` in a temporary worktree to read them, then remove the worktree)
   * `class-v2.puml`: the version 2 classes with pattern stereotypes. Split into two diagrams if one is too crowded.
   * `sequence-submit-answer.puml`: one answer from the HTTP request to the JSON response
   * `state-game-session.puml`: the three game states and the actions between them
   * `packages.puml`: the version 2 packages and their dependencies
2. `docs/architecture.md`: the layers, the packages, how data is stored and seeded, and a numbered request to response walkthrough for submitting an answer that matches the sequence diagram. Embed the diagrams.
3. `docs/design-patterns.md`: a table with pattern, role, main file paths (real links), and why it fits. Then a short section on how the patterns were chosen (they come from parts of the game that change or vary: cleanup steps, tier rules, bonuses, modes, lifecycle, setup options, reactions to an answer). Then Facade as the backup, then "Also present, not counted" with Repository and Singleton.
4. `docs/refactoring-summary.md`: keep the two line count tables. Add a "Before, after, benefit" entry for each refactor change (cleanup, rarity, scoring, modes, lifecycle, setup, after answer updates, facade). Add a total line count comparison and the fact that the acceptance tests did not change between `v1` and `v2`.
5. Finish `README.md`: what the game is, requirements (Java 21 or newer, or Docker), run, test, Docker option, the seed data notice, the CI badge, and a "Docs" list that links to every doc and to `prompts/`.

## Done when

* Every diagram renders and its class names match the code.
* Every file path in `docs/design-patterns.md` exists.
* All links in the README and docs work.
* The dash check from `ero-writing-style` finds nothing in any `.md` file.

## Stop

Print the step report and follow the commit protocol in `CLAUDE.md`.
