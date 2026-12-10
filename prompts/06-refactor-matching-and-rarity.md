# Prompt 06: refactor answer matching and rarity

## Goal

Start version 2. Move answer cleanup into a Chain of Responsibility and move rarity and tier rules into Strategy classes. Behavior does not change.

## Read first

* `CLAUDE.md`
* `docs/design-decisions.md` sections 4, 6, 13, 14, 15
* Skill `pattern-refactor`

## Tasks

1. Chain of Responsibility in the `matching` package: a handler type and one link per cleanup step (trim and collapse spaces, lowercase, accents and punctuation, alias match). The seed loader reuses the cleanup links (not the alias match) for stored names and aliases. `GameService` calls the chain instead of doing the cleanup itself.
2. Strategy in the `rarity` package: one interface and implementation that computes the raw percent, and one interface and implementation that maps a percent to a tier with base points. `GameService` uses them through the interfaces.
3. Remove the old cleanup and rarity code from `GameService`.
4. Add the pattern header Javadoc to every class in these two patterns.
5. Unit tests for each link and for each strategy, including the exact tier boundaries (15, 5, 1 percent).

## Done when

* `git diff --stat v1 -- 'src/test/java/*acceptance*'` prints nothing.
* `./mvnw verify` passes.
* `GameService` has no cleanup or rarity math left in it.

## Stop

Print the step report and follow the commit protocol in `CLAUDE.md`.
