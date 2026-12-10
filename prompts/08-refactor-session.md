# Prompt 08: refactor the session, finish version 2, tag v2

## Goal

Move the game lifecycle into State classes, session setup into a Builder, and the after answer updates into Observer listeners. `GameService` becomes a thin Facade. Then record line counts and tag `v2`.

## Read first

* `CLAUDE.md`
* `docs/design-decisions.md` sections 8, 9, 13, 14, 15
* Skill `pattern-refactor`

## Tasks

1. State in `game.state`: a state interface with start and answer actions, and three state classes. Each class allows or rejects actions. The session delegates to its current state. Rejected actions still return 409 through the same error handler. Remove the old status if statements.
2. Builder: `GameSessionBuilder` builds a `GameSession` from category, mode, question count, questions, scoring stack, and clock. `build()` checks the session is valid and throws a clear exception if not.
3. Observer in `events`: an answer submitted event record, a listener interface, and three listeners (count updater, score tracker, streak tracker). `GameService` notifies all listeners after scoring. Spring injects the listener list. Do not use `@EventListener`. Remove the old inline updates.
4. `GameService` becomes the Facade. Keep its package and its public method signatures exactly as they were at `v1`. Its methods become short and call the session, the chain, the strategies, the scoring stack, and the listeners. Add the Facade header Javadoc.
5. Move the packages to the version 2 layout in section 13. Delete any leftover version 1 code paths.
6. Pattern header Javadoc on every class in these four patterns.
7. Unit tests for each state class, the builder (valid and invalid), each listener, and the listener order.
8. Add "Version 2 line counts" to `docs/refactoring-summary.md` with the same table shape as version 1. Add one line saying the numbers were taken at tag `v2`.
9. Commit with the commit protocol. Then `git tag v2` and `git push origin v2`.

## Done when

* `git diff --stat v1 -- 'src/test/java/*acceptance*'` prints nothing.
* `./mvnw verify` passes.
* Every class in a counted pattern has its header.
* The tag `v2` exists locally and on GitHub.
* "Notes for Ero" lists each of the seven patterns plus Facade with its main class file path.

## Stop

Print the step report and follow the commit protocol in `CLAUDE.md`, then the tag step above.
