# Follow up instructions

The numbered files in this folder are the planned prompts, used in order. This file logs every extra instruction given to Claude Code during development: fixes, renames, and answers to its questions. Each entry has the date, the prompt it happened during, the instruction as given, and the result.

## 2026-12-10 during 03-seed-data.md
Instruction: Planner answer after prompt 03. Make these two doc updates only, no code changes. Log this in prompts/followups.md, then commit and push.

1. In docs/design-decisions.md section 5, add this rule: "The starting counts were generated once with a script that applies a Zipf curve with an offset to each answer list in rough popularity order, sets the least popular answers to 0, and keeps every percent at least 0.2 away from a tier cutoff. The script is not part of the app and is not in the repo."

2. In docs/design-decisions.md section 16, add: "Test data reset: valid answers change counts, and the in memory database lives for the whole test run. A test support class in src/test/java/com/ovchiyan/raritytrivia/support/ (outside the acceptance folder) resets the database to the test seed. Every acceptance test and every GameService unit test calls it before each test. Its class name and public method stay the same in version 2, so the frozen acceptance tests keep compiling."

Result: Added the seed count rule to section 5 and the test data reset rule to section 16 of docs/design-decisions.md, with no code changes.
