# Follow up instructions

The numbered files in this folder are the planned prompts, used in order. This file logs every extra instruction given to Claude Code during development: fixes, renames, and answers to its questions. Each entry has the date, the prompt it happened during, the instruction as given, and the result.

## 2026-12-10 during 03-seed-data.md
Instruction: Planner answer after prompt 03. Make these two doc updates only, no code changes. Log this in prompts/followups.md, then commit and push.

1. In docs/design-decisions.md section 5, add this rule: "The starting counts were generated once with a script that applies a Zipf curve with an offset to each answer list in rough popularity order, sets the least popular answers to 0, and keeps every percent at least 0.2 away from a tier cutoff. The script is not part of the app and is not in the repo."

2. In docs/design-decisions.md section 16, add: "Test data reset: valid answers change counts, and the in memory database lives for the whole test run. A test support class in src/test/java/com/ovchiyan/raritytrivia/support/ (outside the acceptance folder) resets the database to the test seed. Every acceptance test and every GameService unit test calls it before each test. Its class name and public method stay the same in version 2, so the frozen acceptance tests keep compiling."

Result: Added the seed count rule to section 5 and the test data reset rule to section 16 of docs/design-decisions.md, with no code changes.

## 2026-12-10 during 04-v1-game.md
Instruction: Planner answer after prompt 04. Doc updates only, no code changes. Log this in prompts/followups.md, then commit and push.

1. In docs/design-decisions.md section 6, add: "The tier is decided from the rarity percent after it is rounded to 1 decimal place (HALF_UP), so the percent shown and the tier always agree."

2. In docs/design-decisions.md section 13, after the sentence about GameService public method signatures, add: "Exception: the static cleanText helper is a version 1 detail. Version 1 tests must not call it directly. They test cleanup through submitAnswer. In version 2 it moves into the cleanup chain, and SeedLoader uses the chain links instead."

Result: Added the tier rounding rule to section 6 and the cleanText exception to section 13 of docs/design-decisions.md, with no code changes.

## 2026-12-10 during 06-refactor-matching-and-rarity.md
Instruction: Planner answer after prompt 06. Make the chain a true Chain of Responsibility. Behavior must not change. Log this in prompts/followups.md, then commit and push.

1. Split AliasMatchHandler into two links: NameMatchHandler (looks up the cleaned names) and AliasMatchHandler (looks up the cleaned aliases). The match chain becomes Trim, Lowercase, AccentsAndPunctuation, NameMatch, AliasMatch.
2. Change AnswerHandler.handle so the chain stops early: after a link runs, if the check has a match, or its text is empty, return it without calling the next link. Add a short method on AnswerCheck for this, for example isFinished().
3. Update the pattern header Javadoc on the changed classes. The AnswerHandler header should say that a link either handles the request and stops the chain, or passes it on.
4. Unit tests: a name match stops the chain before AliasMatchHandler runs, an alias match works when no name matches, empty text after cleanup stops the chain with no match, and the existing link tests still pass.
5. In docs/design-decisions.md section 4, change the cleanup list so step 4 is "Look up the cleaned text against the cleaned names. If there is no match, look it up against the cleaned aliases." and add: "The chain stops as soon as a link finds a match, or when the cleaned text is empty."

Done when: git diff --stat v1 -- 'src/test/java/*acceptance*' prints nothing, and ./mvnw verify passes.

Result: Split the match link into NameMatchHandler and AliasMatchHandler, made the chain stop at a match or at empty text with AnswerCheck.isFinished(), added the unit tests, and updated section 4, with no change in behavior.

## 2026-12-10 during 08b-ui-polish.md
Instruction: Planner answer: save everything between the two lines below as prompts/08b-ui-polish.md, then do that prompt. Log this in prompts/followups.md. Commit the prompt file with the rest of this step. (The prompt text itself is saved as prompts/08b-ui-polish.md.)

Result: Saved the prompt, copied the frontend-design skill, rebuilt the page with a rarity meter, status line, mode rules, bonus chips, and a rarest answer line, saved four screenshots, and updated section 11, with no change to Java code.

## 2026-12-10 during 09-final-docs.md
Instruction: Planner answer before prompt 09: save everything between the two lines below as prompts/README.md, word for word. Log this in prompts/followups.md. Include it in the prompt 09 commit, and link it from the README "Docs" list. Then do prompts/09-final-docs.md. (The saved text is in prompts/README.md.)

Result: Saved prompts/README.md word for word and linked it from the README "Docs" list.

## 2026-12-10 during 10-review.md
Instruction: Planner answer before prompt 10: in docs/design-patterns.md, change row 7 so the Pattern column reads "Factory (simple factory)", and add one sentence to its "Why it fits" cell: "It is a simple factory: one class with one method that picks which objects to build, not the Factory Method or Abstract Factory pattern from the Gang of Four book." Also change the Javadoc header in ScoringFactory.java to "Pattern: Factory (simple factory)." Log this in prompts/followups.md and include it in the prompt 10 commit. Then do prompts/10-review.md.

Result: Renamed row 7 to "Factory (simple factory)" with the new sentence, changed the ScoringFactory header, and used the same name in section 14 of design-decisions.md.

## 2026-12-10 after 10-review.md
Instruction: Yes, tag v2.1

Result: Tagged commit f93b4ee, the final review with the seed loading fix, as v2.1 and pushed the tag, leaving v1 and v2 where they were.

## 2026-12-11 during 08c-ui-impeccable.md
Instruction: Planner answer: save everything between the two lines below as prompts/08c-ui-impeccable.md, then do that prompt. Log this in prompts/followups.md. Commit the prompt file with the rest of this step. (The prompt text itself is saved as prompts/08c-ui-impeccable.md.)

Result: Saved the prompt, copied the Impeccable skill with its Apache 2.0 license, and rebuilt the page with a long tail rarity meter, tier badges, a reward that grows with the tier, two bundled open license fonts, four new screenshots, and an updated section 11, with no change to Java code.

## 2026-12-11 during 08c-ui-impeccable.md
Instruction: Use v2.1, commit

Result: Checked for Java changes against v2.1 instead of v2, because prompt 10 changed two Java files after the v2 tag. The check printed nothing, so I committed this step.
