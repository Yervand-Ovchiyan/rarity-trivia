# Prompt 08b: UI polish

## Goal

Make the page look clean, calm, and designed by a person. Fix the gaps found in a review. No Java changes and no API changes, so every test and the refactor proof stay the same.

## Read first

* `CLAUDE.md`
* `docs/design-decisions.md` sections 3, 5, 7, 11
* Skill `ero-writing-style`

## Part A: add the design skill

1. Copy Anthropic's official frontend-design skill from https://github.com/anthropics/skills (folder `skills/frontend-design`) into `.claude/skills/frontend-design/`. Copy `SKILL.md` and its license file exactly as they are. If the license does not allow this, or the download fails, stop and ask.
2. Read the skill and follow it for the rest of this prompt. Where it conflicts with the brief below, the brief wins.

## Design brief

* Subject: a rarity trivia game. The audience is a player on a laptop, and a professor watching a screen recording. The page's main job is to make the rarity reveal satisfying and easy to read.
* Look: clean, calm, restrained. It should not look AI generated. Avoid indigo or violet buttons (the current #4f46e5), identical rounded cards with soft grey shadows, gradients, emoji, ALL CAPS labels, and meta text joined with middle dots.
* One memorable element only: the rarity meter reveal. Everything else stays quiet.
* Tier colors: four colors that are easy to tell apart, readable, and always shown with the tier name, never color alone. Keep a clear order from Common to Legendary. Gray, green, blue, gold is the starting point. Refine it to fit the palette.
* Fonts: no CDN or external font URLs, because the app makes no outside calls (NFR7). Either use a well chosen system font stack, or bundle one open license font file in `static/` with its license file.

## Approved changes

1. Rarity meter instead of the plain bar: four zones left to right (Common, Uncommon, Rare, Legendary). A marker slides from the left into the answer's place over about 1.2 seconds while the percent counts up, then the tier name appears in its color. The marker sits inside its zone based on the percent.
2. A status line on the question and result screens: category, mode, question number of 5, and the running total.
3. Bonuses shown as small chips on the result, for example "+25 Streak" and "+20 Speed".
4. "Counts as <name>" only when the matched name is different from what was typed (ignoring case and spaces). A clear "Not a valid answer" state for invalid answers.
5. In Speed and Combo mode, a countdown bar that shrinks over 10 seconds, plus the seconds left.
6. End screen: large total score, the tier names in their colors in the table, and one line naming the rarest answer of the game.
7. The seed notice from section 5 in a footer on every screen. It is missing now.
8. Center the content. Pressing Enter submits. The answer box gets focus when a question appears. Enter on the result screen goes to the next question.
9. Respect prefers-reduced-motion (no slide, show the result at once). Visible keyboard focus. Works at phone width.

## Rules

* Only change files in `src/main/resources/static/` (plus a font file and its license if you bundle one), the skill folder, and the docs listed below.
* Plain HTML, CSS, and JavaScript. No libraries, no build step.
* Page text follows `ero-writing-style`.

## Steps

1. Do Part A.
2. Write the design plan the skill asks for: 4 to 6 named colors with hex values, fonts and their roles, an ASCII wireframe of the question screen and the result screen, and the one memorable element. Review it against the brief as the skill says. Print the plan and STOP. Ero approves it or sends changes. Do not build before that.
3. After approval, build it. Play one game in each mode in the browser pane. Look at your own screenshots and fix what looks off.
4. Save four screenshots to `docs/screenshots/`: `setup.png`, `question.png`, `result.png` (a Combo answer that shows both bonus chips), and `end.png`.
5. Update `docs/design-decisions.md` section 11 so it describes the new page: the meter, the status line, the tier colors, and the fonts.

## Done when

* `./mvnw verify` passes.
* `git diff --stat v2 -- src/main/java` prints nothing.
* `git diff --stat v1 -- 'src/test/java/*acceptance*'` prints nothing.
* The footer notice shows on every screen.
* The four screenshots exist and look right.
* The dash check finds nothing in the files you changed.

## Stop

Print the step report and follow the commit protocol in `CLAUDE.md`.
