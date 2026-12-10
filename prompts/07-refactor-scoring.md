# Prompt 07: refactor scoring and modes

## Goal

Move scoring into Decorator classes and move mode handling into a Factory. Behavior does not change.

## Read first

* `CLAUDE.md`
* `docs/design-decisions.md` sections 7, 13, 14, 15
* Skill `pattern-refactor`

## Tasks

1. Decorator in the `scoring` package: a score rule interface, a base score class (tier points, 0 for invalid), and two decorators: streak bonus (times 1.5, round down, only when this and the previous answer are Rare or Legendary) and speed bonus (plus 20 within 10 seconds). Decorators record their bonus so the API can still list each bonus by name.
2. Factory: one class that takes a mode and returns the right scoring stack. Classic is base only, Streak wraps base in streak, Speed wraps base in speed, Combo wraps base in streak and then speed.
3. `GameService` asks the factory for the stack once per game and uses it for each answer. Remove the old mode switch and bonus code.
4. Pattern header Javadoc on every class in these two patterns.
5. Unit tests: each decorator alone, the stacking order (100 × 1.5 + 20 = 170), 0 stays 0, and each mode from the factory.

## Done when

* `git diff --stat v1 -- 'src/test/java/*acceptance*'` prints nothing.
* `./mvnw verify` passes.
* `GameService` has no switch on mode and no bonus math left.

## Stop

Print the step report and follow the commit protocol in `CLAUDE.md`.
