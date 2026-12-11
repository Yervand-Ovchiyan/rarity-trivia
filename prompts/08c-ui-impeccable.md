# Prompt 08c: make the page look polished with Impeccable

## Goal

The page is clean but still looks grey and plain. Make it look like a real, confident game, still clean, using the Impeccable design skill. No Java changes and no API changes.

## Part A: add the skill

1. Clone https://github.com/pbakaus/impeccable into a temporary folder outside this repo. Copy its `.claude/skills/impeccable` folder into `.claude/skills/impeccable/`, unchanged, and copy the repo's license file into that folder too. It is Apache 2.0. If the license is not Apache 2.0 or the copy fails, stop and ask. Delete the temporary folder.
2. Read the skill. For this prompt it replaces the frontend-design skill. Where they differ, follow Impeccable. Where Impeccable conflicts with the brief below, the brief wins.
3. In prompts/README.md, under "Rules Claude Code followed", add one sentence: "The `impeccable` skill by Paul Bakaus is copied with its Apache 2.0 license, and I used it for the final design pass."

## Brief

* It is a game. It should feel fun and confident, with real color and a clear personality, while staying clean and easy to read in a screen recording.
* The rarity meter reveal stays the hero. Make that moment feel like a reward, especially Legendary.
* Keep every feature from section 11 of docs/design-decisions.md.
* No CDN or external font URLs, because the app makes no outside calls (NFR7). You may bundle up to two open license font files in static/ with their license files.
* Still avoid generic AI looks: indigo or violet buttons, identical cards with soft grey shadows, decorative gradients, emoji, ALL CAPS labels.

## Steps

1. Run the app on a throwaway database. Run Impeccable's critique on the current page and print the scores.
2. Write a short plan using Impeccable's bolder, colorize, typeset, and delight guidance: colors with hex values, fonts, and what changes on each screen. Print the critique and the plan, then STOP for approval.
3. After approval, build it. Then run Impeccable's polish pass.
4. Play one Combo game in the browser pane. Check phone width, reduced motion, and keyboard focus.
5. Replace the four screenshots in docs/screenshots/ (setup, question, result with both bonus chips, end).
6. Update section 11 of docs/design-decisions.md to match the new look.

## Done when

* ./mvnw verify passes.
* git diff --stat v2 -- src/main/java prints nothing.
* git diff --stat v1 -- 'src/test/java/*acceptance*' prints nothing.
* The four screenshots are updated and look right.
* The dash check finds nothing in the files you changed.

## Stop

Print the step report and follow the commit protocol in CLAUDE.md.
