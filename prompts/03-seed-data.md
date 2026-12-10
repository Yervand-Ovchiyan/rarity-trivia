# Prompt 03: seed data

## Goal

Create the 18 question seed file and the small test seed file, plus a test that checks the seed rules.

## Read first

* `CLAUDE.md`
* `docs/design-decisions.md` sections 4, 5, 6

## Tasks

1. Choose 18 questions, 6 each for Geography, Science, and Sports, that follow every rule in section 5. Each answer list must be complete and correct. If you are not sure a list is complete or current (for example team names), pick a different question. List any list you had doubts about in the step report.
2. Write `src/main/resources/seed/questions.json` in the exact format from section 5, with the notice text.
3. Add aliases for common alternate names, old names, abbreviations, and spellings without accents. Aliases are lowercase.
4. Set the counts so that every question meets the tier rules in section 5. Work out the tiers with real math, not by eye.
5. Write `src/test/resources/seed/test-questions.json`: category "Test", exactly 5 small questions. Design the counts so each tier is easy to hit in tests. Include "United States" with alias "usa", and at least one answer with an accent in its name. In the step report, list which answer hits which tier, so later tests can use them.
6. Write a unit test `SeedDataTest` that reads `questions.json` and fails if any rule in section 5 is broken: question count per category, answer count range, total count range, at least 2 answers per tier, at least 2 zero counts, no clashing names or aliases after cleanup, notice present. Put the cleanup logic the test needs in a small helper inside the test for now. Prompt 04 will add the real one.

## Done when

* `./mvnw verify` passes, including `SeedDataTest`.
* The step report has the list of 18 questions with answer counts, and the test seed tier map.

## Stop

Print the step report and follow the commit protocol in `CLAUDE.md`.
