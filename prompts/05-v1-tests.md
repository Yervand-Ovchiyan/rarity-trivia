# Prompt 05: version 1 tests and the v1 tag

## Goal

Write the acceptance tests and the version 1 unit tests, record the version 1 line counts, and tag `v1`. After this prompt, the acceptance tests are frozen.

## Read first

* `CLAUDE.md`
* `docs/design-decisions.md` sections 15 and 16
* `docs/use-cases.md`
* Skills `pattern-refactor` and `spring-boot-4-notes`

## Tasks

1. Test support: a `test` profile setup with the test seed file, a clock the test can move forward, and a fixed random source. Put shared test setup in one place.
2. Acceptance tests in `src/test/java/com/ovchiyan/raritytrivia/acceptance/`. They start the app on a random port and use only HTTP calls. Cover every required case in section 16. Use the test seed tier map from prompt 03. Name tests by behavior.
3. Unit tests in `src/test/java/com/ovchiyan/raritytrivia/unit/` that call only public methods of `GameService`: cleanup and matching, rarity and tier, each mode's scoring, lifecycle rules. Get `GameService` from a Spring test context with no web server and the `test` profile. Do not build it with `new` and do not mock its collaborators. Its constructor will change in version 2, and these tests must keep passing without edits.
4. Update `docs/use-cases.md`: replace "added in prompt 05" with the real acceptance test names for each use case.
5. Create `docs/refactoring-summary.md` with a heading "Version 1 line counts" and a table of every main source file and its line count, using the command in the `pattern-refactor` skill. Add one line saying the numbers were taken at tag `v1`.
6. Commit with the commit protocol. Then create the tag with `git tag v1` and push it with `git push origin v1`.

## Done when

* `./mvnw verify` passes with every acceptance and unit test.
* Every use case lists at least one acceptance test.
* The tag `v1` exists locally and on GitHub.

## Stop

Print the step report (before the commit, as usual) and follow the commit protocol in `CLAUDE.md`, then the tag step above.
