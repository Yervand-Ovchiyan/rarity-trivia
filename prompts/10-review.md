# Prompt 10: final review

## Goal

Check the repo the way the grader will see it: read the code, run it from a fresh clone, and read the docs. Fix what is wrong.

## Read first

* `CLAUDE.md`
* All of `docs/`
* Skills `ero-writing-style` and `pattern-refactor`

## Tasks

1. Fresh clone: clone the GitHub repo into a temporary folder outside this one and follow the README exactly, word for word. Run the tests, run the app, play one game, run the Docker option. Note every step that fails or is unclear. Delete the temporary folder after.
2. Code read: look for long methods, unclear names, unused code, unused imports, missing pattern headers, comments that repeat code, and leftover version 1 paths. Fix them without changing behavior.
3. Docs read: check every doc against the code. Fix wrong class names, paths, or numbers. Run the dash check and the banned word scan on every `.md` file and every comment.
4. Check that the seed data is never called real survey data anywhere.
5. Check that the latest GitHub Actions run passed. If the `gh` command is not available, ask Ero to look at the Actions tab and tell you.
6. If line counts changed because of fixes, update the version 2 table and say so in the summary.

## Done when

* The README works from a fresh clone with no extra steps.
* `./mvnw verify` passes.
* The acceptance tests are still unchanged since `v1`.
* The checks in tasks 3 and 4 find nothing.
* The step report lists every fix made.

## Stop

Print the step report and follow the commit protocol in `CLAUDE.md`. If fixes changed code after `v2`, say so in the report. Do not move the `v2` tag. Ero decides whether to add a `v2.1` tag.
