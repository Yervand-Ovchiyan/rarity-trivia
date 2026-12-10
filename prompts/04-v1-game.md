# Prompt 04: version 1 of the game

## Goal

Build the whole game as the first working version: every rule, the full HTTP API, and the page. This is version 1, so follow the version 1 rules.

## Read first

* `CLAUDE.md`
* `docs/design-decisions.md` sections 3 to 13 and 15
* Skills `pattern-refactor` (the version 1 part) and `spring-boot-4-notes`

## Tasks

1. Persistence: entities for questions, answer options with counts, and aliases. Spring Data JPA repositories. A seed loader that loads `questions.json` only when the question table is empty, and stores cleaned names and aliases for lookup.
2. `GameService` in the `game` package holds the game logic: creating sessions, picking questions, answer cleanup and matching, rarity, tiers, base points, bonuses by mode, the lifecycle checks, and the after answer updates (count, total, streak). Use an injected `Clock` and an injected `Random`.
3. `GameController` in the `web` package with the five endpoints from section 10, request and response records, input validation, and an error handler that returns `ProblemDetail` with 400, 404, and 409 as specified.
4. Sessions in an in memory map in the service.
5. The page from section 11: setup view, question view with countdown in Speed and Combo, result view with the bar and tier animation, end view, footer notice. Plain HTML, CSS, and JavaScript.
6. Version 1 style: keep the logic together in `GameService` as a first draft would. Do not create Strategy, Chain, Decorator, Factory, State, Builder, or Observer classes yet. The code must still be correct, readable, and free of dead code.

## Done when

* `./mvnw verify` passes (smoke test and seed test).
* You play one full game in each mode through the page and the numbers match section 7. Give one example per mode in the step report (answers, tiers, points).
* An invalid answer scores 0 and does not change the counts.
* A second app start does not reload the seed data, and the counts from the first run are still there.
* "Notes for Ero" in the step report explains how one answer flows from the controller to the response in five or six short steps.

## Stop

Print the step report and follow the commit protocol in `CLAUDE.md`.
