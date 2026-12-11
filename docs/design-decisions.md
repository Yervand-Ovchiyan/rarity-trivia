# How Rare? design decisions

This file is the source of truth for Part 1 of the CS 2026 final. Every prompt in `prompts/` points to sections of this file. If code and this file disagree, this file wins. If this file is unclear or silent on something that matters, ask (see the question protocol in `CLAUDE.md`).

## 1. What the app is

How Rare? is a single player trivia game in the browser. The player sees an open question like "Name a country in Africa." and types any answer. The server cleans up the answer, finds how many past players gave the same answer, and returns a rarity percentage and a tier. The page animates the result. After 5 questions the page shows the total score.

It is the monolith part of the assignment: one Spring Boot app, one jar, one command to run. It makes no calls to outside APIs.

## 2. Stack

| Item | Choice |
|---|---|
| JDK used to build | Java 25 (installed on Ero's machine) |
| Compile target | `<maven.compiler.release>21</maven.compiler.release>` so anyone with Java 21 or newer can run it |
| Framework | Spring Boot 4.1, latest patch release at scaffold time |
| Build | Maven with the Maven wrapper (`mvnw`, `mvnw.cmd`) |
| Database | H2 through Spring Data JPA. File mode for normal runs, in memory for tests |
| Web | Spring MVC JSON endpoints plus one static page (`index.html`, `app.js`, `styles.css`) |
| Tests | JUnit, AssertJ, Mockito, at the versions Spring Boot 4.1 manages |
| Diagrams | PlantUML (`.puml` sources plus rendered `.png`) |
| CI | GitHub Actions, runs `./mvnw -B verify` on every push |
| Java package | `com.ovchiyan.raritytrivia` |
| Port | 8080 |

No other libraries without asking first.

## 3. Gameplay

1. The player picks a category (Geography, Science, Sports, or Mixed) and a mode (Classic, Streak, Speed, Combo).
2. The game starts and shows question 1 of 5.
3. The player types an answer and submits.
4. The server returns: the matched answer name, whether it was valid, the rarity percent, the tier, the points with each bonus listed, the running total, and the next question (or nothing if the game is over).
5. The page animates the result: a bar fills and the tier label appears.
6. After question 5 the page shows the end screen: total score and a table of each answer with its tier and points.

One player at a time on one computer. No accounts, no online multiplayer, no leaderboard.

## 4. Answers and matching

Each question has a complete list of valid answers. Each valid answer has a name, a list of aliases, and a count.

Cleanup runs in this order. Each step has one job.

1. Trim spaces at both ends and collapse repeated inner spaces to one space.
2. Lowercase.
3. Remove accent marks (so "Côte d'Ivoire" becomes "cote d'ivoire") and replace punctuation with spaces, then collapse spaces again.
4. Look up the cleaned text against the cleaned names. If there is no match, look it up against the cleaned aliases.

The chain stops as soon as a link finds a match, or when the cleaned text is empty.

The same cleanup (steps 1 to 3) is applied to every stored name and alias when the seed data loads, so both sides are compared in the same form.

Results:

* Match found: the answer is valid. Its count goes up by 1 after scoring.
* No match: the result is "Not a valid answer", 0 points, no tier, and nothing is saved. An invalid answer also breaks the streak.

There is no fuzzy matching and no AI. Aliases handle "usa" versus "United States", old names, and common short forms.

## 5. Seed data

File: `src/main/resources/seed/questions.json`. Format:

```json
{
  "notice": "Starting counts generated for this game. Not real survey results.",
  "questions": [
    {
      "id": "africa-country",
      "category": "Geography",
      "text": "Name a country in Africa.",
      "answers": [
        { "name": "Nigeria", "aliases": [], "count": 140 },
        { "name": "Democratic Republic of the Congo", "aliases": ["drc", "dr congo", "congo kinshasa"], "count": 35 },
        { "name": "Eswatini", "aliases": ["swaziland"], "count": 0 }
      ]
    }
  ]
}
```

Rules:

* 18 questions: 6 in Geography, 6 in Science, 6 in Sports.
* Every question has a closed, fact checkable answer list with 15 to 120 valid answers. The list must be complete. "Name a fruit" is not allowed because no list can be complete.
* Good examples. Geography: a country in Africa, a US state, a country in Asia, a European capital. Science: a chemical element, an official IAU constellation, an SI unit. Sports: an NFL team, an NBA team, an MLB team, a sport in the 2024 Summer Olympics.
* Counts follow a realistic spread. A few answers are very common, most are small, several are 0. The total count per question is between 500 and 2,000.
* Counts are tuned so every question has at least 2 answers in each tier (see section 6), and at least 2 answers with count 0.
* No two answers in the same question may clean up to the same text, and no alias may clash with another answer's name or alias.
* The notice text appears in the JSON and in the page footer. The counts must never be described as real survey data anywhere (page, README, docs, video notes).
* The starting counts were generated once with a script that applies a Zipf curve with an offset to each answer list in rough popularity order, sets the least popular answers to 0, and keeps every percent at least 0.2 away from a tier cutoff. The script is not part of the app and is not in the repo.

Loading: on startup, if the question table is empty, the app loads the seed file into H2. If it already has data, the app does nothing, so counts keep growing between runs.

Test seed: `src/test/resources/seed/test-questions.json`. One category named "Test" with exactly 5 small questions. Counts are chosen so tests can hit every tier on purpose. It includes at least one alias case ("usa" for "United States") and at least one accent case.

## 6. Rarity and tiers

Rarity percent = (count of the matched answer ÷ total count of all answers to that question) × 100, using the counts before this answer is added. Shown with 1 decimal place.

| Tier | Rarity percent | Base points |
|---|---|---|
| Common | 15 or more | 10 |
| Uncommon | 5 to under 15 | 25 |
| Rare | 1 to under 5 | 50 |
| Legendary | under 1 | 100 |
| (no tier) | invalid answer | 0 |

The tier cutoffs live in one place so they can change without touching game flow.

The tier is decided from the rarity percent after it is rounded to 1 decimal place (HALF_UP), so the percent shown and the tier always agree.

## 7. Scoring, bonuses, modes

Bonuses only apply to valid answers. A score of 0 stays 0.

* Streak bonus: if this answer is Rare or Legendary and the previous answer in this game was also Rare or Legendary, this answer's points are multiplied by 1.5 (integer math, round down). A Common, Uncommon, or invalid answer breaks the streak. The first answer of a game never gets the streak bonus.
* Speed bonus: if the answer arrives within 10 seconds of the moment the server sent the question, add 20 points. The server records the time. The browser time is never trusted. The clock is an injected `java.time.Clock` so tests control time.

Order: base points, then streak bonus, then speed bonus. Example: a fast Legendary on a streak scores 100 × 1.5 + 20 = 170.

| Mode | Scoring stack |
|---|---|
| Classic | base only |
| Streak | base + streak bonus |
| Speed | base + speed bonus |
| Combo | base + streak bonus + speed bonus |

The streak bonus reads the previous answer's tier, not a running streak counter. Scoring runs first, and only after that do the listeners update the count, the score total, and the streak (section 9). This avoids an ordering bug between scoring and the listeners.

Speed and Combo modes show a visible 10 second countdown on the page. The answer is still accepted after 10 seconds, it just gets no speed bonus.

## 8. Game sessions

A game session holds: id, category, mode, the 5 selected questions, the current question index, the time the current question was sent, the answers given so far with their results, the total score, the current streak, and the lifecycle state.

Lifecycle:

| State | Allowed | Not allowed |
|---|---|---|
| NOT_STARTED | start | answer |
| IN_PROGRESS | answer | start |
| FINISHED | read summary | start, answer |

A not allowed action returns HTTP 409 with a clear message.

Question selection: a category game picks 5 of that category's 6 questions at random. Mixed picks 5 from all 18. The random source is injectable so tests can make it fixed.

Sessions live in memory (a map keyed by game id). They are not saved in the database. Only answer counts are saved. Restarting the app ends any game in progress, and that is fine.

## 9. What happens after an answer

After a valid or invalid answer is scored, the game publishes one "answer submitted" event inside the app. Three separate listeners react:

1. Count updater: adds 1 to the matched answer's count in the database (valid answers only).
2. Score tracker: adds the points to the session total.
3. Streak tracker: updates the session streak (Rare or Legendary continues it, anything else resets it to 0).

Listeners are plain Java classes that implement one listener interface. Spring injects the list of listeners. Do not use Spring's `@EventListener` for this. The pattern must be visible in our own code.

## 10. HTTP API

All JSON. Errors use Spring's `ProblemDetail` format.

| Method and path | Purpose | Success |
|---|---|---|
| `GET /api/options` | categories and modes for the setup form | 200 |
| `POST /api/games` body `{ "category": "Geography", "mode": "COMBO" }` | create a session in NOT_STARTED | 201, `{ gameId, state }` |
| `POST /api/games/{gameId}/start` | move to IN_PROGRESS, send question 1 | 200, `{ gameId, state, question }` |
| `POST /api/games/{gameId}/answers` body `{ "answer": "kenya" }` | score the answer, send next question | 200, answer result (below) |
| `GET /api/games/{gameId}` | current state and summary | 200 |

`question` is `{ "number": 1, "total": 5, "questionId": "africa-country", "text": "Name a country in Africa." }`.

Answer result:

```json
{
  "typed": "kenya",
  "valid": true,
  "matchedAnswer": "Kenya",
  "rarityPercent": 3.0,
  "tier": "RARE",
  "basePoints": 50,
  "bonuses": [ { "name": "STREAK", "points": 25 }, { "name": "SPEED", "points": 20 } ],
  "points": 95,
  "totalScore": 210,
  "state": "IN_PROGRESS",
  "nextQuestion": { "number": 3, "total": 5, "questionId": "...", "text": "..." }
}
```

When the game ends, `state` is `FINISHED` and `nextQuestion` is null. Unknown game id returns 404. Bad body (missing category, unknown mode, blank answer) returns 400.

## 11. Page

One static page at `/`. Plain HTML, CSS, and JavaScript with `fetch`. No frontend framework, no build step, and no images. The two fonts are files in `static/fonts/`, so the page makes no outside calls.

* Masthead on every view: "How Rare?" in large heavy type, with a small mark of four bars in the tier colors, stepping down from Common to Legendary.
* Setup view: a short intro line, then the categories and the modes as tiles. Each mode tile shows the mode's rule under its name. The chosen tile is filled with ink. The real radio buttons stay inside the tiles, so the arrow keys and screen readers still work. Then a Start game button.
* Status line: during a game, one line under the title shows "Geography, Combo mode", "Question 2 of 5", and "Score 240". On a phone the game name gets its own line.
* Question view: the question in large type, the answer box, and Submit. In Speed and Combo, a thick tomato bar and "8 s left" count down from 10 seconds. At zero it says "No speed bonus now". The countdown is only a display. The server clock decides the bonus.
* Result view: "You said ..." and, when the matched answer differs from what was typed, "Counts as ...". Then the rarity meter: four equal zones, Common on the left to Legendary on the right. Each zone has 8 bars, and the bar heights fall from left to right like the long tail of answers. The bars start as pale tints. A marker slides to the answer's spot over 1.2 seconds while the percent counts up from 0. The spot inside a zone follows the percent, so 1.1% sits near the right edge of Rare. When the marker stops, the zone's bars fill with the tier color, its label turns bold, and the tier name appears as a badge in the tier color. Then the points: base points, one filled chip per bonus ("+50 Streak", "+20 Speed"), and the answer total. The status line score also updates then and does a short bump, so it does not give the tier away early.
* The reward grows with the tier. Common and Uncommon only fill. Rare bars also rise once in a wave. Legendary gets the gold wave, a bigger badge pop, and short gold rays that burst out from behind the badge.
* An answer that is not on the list shows no meter, an outlined "Not a valid answer" badge, a short note, and "0 points".
* Screen readers: a hidden live region reads out the tier, the percent, and the points once the marker stops.
* End view: the total score in very large type, the category and mode, and a strip of five blocks, one per answer, in its tier color. Then the rarest answer of the game with its percent and a tier pill, and a table of all 5 answers with the tier names in their colors. Play again button.
* Errors from the server show in a box with a tomato border at the top of the page.
* Keyboard: the answer box has focus when a question shows. The Next button has focus on the result, so Enter moves on. Every control shows a tomato focus ring.
* Reduced motion: when the system asks for reduced motion, the marker, the percent, the fill, and the badge show at once. There is no wave, no pop, and no rays.
* Footer on every view: the seed data notice from section 5.

Colors: a light cool gray background (#f5f6f8), near black ink (#15171c) for text, and gray (#555b69) for secondary text. Buttons, the countdown, and focus rings are tomato (#d13b22) with white text. Each tier has a fill color for the meter, badges, pills, and the end strip, with ink text on top: Common gray (#c3c8d1), Uncommon green (#3cc47a), Rare blue (#4c8dff), and Legendary gold (#ffc53d). Each tier also has a darker text color for tier names on the background: Common #5d6371, Uncommon #18794a, Rare #1f5fc9, and Legendary #8c5a00. Every text color has at least 4.5 to 1 contrast. Gold is only used for Legendary, so it stays special.

Fonts: Bricolage Grotesque for the title, the question, the big numbers, and the tier badge. Atkinson Hyperlegible Next for everything else, because it is built to be easy to read. Atkinson draws zero with a slash, so the page takes the digits 0 to 9 from Bricolage. Both are open license (SIL OFL 1.1) and ship in `static/fonts/` next to their license files. The page looks the same on Windows, Mac, and Linux.

Screenshots of each view are in `docs/screenshots/`.

## 12. Persistence

* Normal run: H2 file at `./data/howrare` (the `data/` folder is in `.gitignore`). H2 console enabled at `/h2-console` for the video.
* Tests: in memory H2 and the test seed file, through a `test` profile.
* Tables: questions, answer options (with count), aliases. Spring Data JPA repositories.

## 13. Architecture

Layered monolith: controller, service, repository. One deployable jar.

Version 1 package layout:

```
com.ovchiyan.raritytrivia
  web            controller and request/response records
  game           GameService (most logic lives here in version 1)
  persistence    entities, repositories, seed loader
```

`GameService` stays in the `game` package in both versions, and its public method signatures do not change in version 2. That way the version 1 unit tests keep compiling and passing after the refactor. Exception: the static cleanText helper is a version 1 detail. Version 1 tests must not call it directly. They test cleanup through submitAnswer. In version 2 it moves into the cleanup chain, and SeedLoader uses the chain links instead.

Version 2 package layout:

```
com.ovchiyan.raritytrivia
  web            GameController, request/response records, error handler
  game           GameService (facade), GameSession, GameSessionBuilder
  game.state     GameState and its three state classes
  matching       answer cleanup chain and matcher
  rarity         rarity calculation and tier strategies
  scoring        score rule interface, base score, bonus decorators, mode factory
  events         answer submitted event, listener interface, three listeners
  persistence    entities, repositories, seed loader
```

## 14. Design patterns

These seven are counted. Each must be easy to point at in version 2.

| # | Pattern | Where | Why it fits |
|---|---|---|---|
| 1 | Strategy | `rarity` package: one strategy computes the raw percent, another maps percent to tier | rarity math and tier cutoffs can change without touching game flow |
| 2 | Chain of Responsibility | `matching` package: trim, lowercase, accents and punctuation, name match, alias match | each cleanup step has one job, and steps can be added or reordered |
| 3 | Observer | `events` package: one answer submitted event, three listeners | the game does not need to know who reacts to an answer |
| 4 | State | `game.state` package: NotStarted, InProgress, Finished | each state decides what is allowed, replacing if statements |
| 5 | Builder | `GameSessionBuilder` | a session has many options and must be valid when built |
| 6 | Decorator | `scoring` package: StreakBonus and SpeedBonus wrap BaseScore | bonuses stack without changing the base score code |
| 7 | Factory (simple factory) | `ScoringFactory` | turns a mode name into the right scoring stack |

Backup eighth pattern: Facade. `GameService` fronts the matcher, rarity, scoring, sessions, and listeners. The controller only calls the facade.

Present but not counted: Repository (Spring Data JPA) and Singleton (Spring beans are singletons by default).

## 15. Version 1 and version 2

Version 1 is the first working build. It must be fully correct and pass every test. It is written as a typical first draft: most of the logic sits in `GameService` with long methods, the mode handling is a switch, the session lifecycle is checked with if statements on a status field, and the after answer updates happen inline. Do not create the pattern classes in version 1. Do not write broken, silly, or fake code on purpose. It should look like an honest first pass that works.

Version 2 is the refactor. Same behavior and same HTTP API. Each pattern gets its own small classes. `GameService` becomes a thin facade.

Proof the refactor is safe:

* Acceptance tests are written in prompt 05 and never edited after the `v1` tag.
* Version 1 unit tests only call public methods of `GameService` that still exist in version 2. They get `GameService` from a Spring test context (no web server), so constructor changes in version 2 do not break them.
* Version 2 adds unit tests for each pattern class.
* Line counts for each main source file are recorded at `v1` and at `v2` and shown in `docs/refactoring-summary.md`.
* Git tags `v1` and `v2` mark the two versions.

## 16. Tests

Acceptance tests (`src/test/java/com/ovchiyan/raritytrivia/acceptance/`): start the full app on a random port with the `test` profile and call the HTTP API. One test class per use case where it makes sense. Test method names say the behavior. Required cases:

* full Classic game returns the right total
* "usa" matches "United States"
* an accented answer matches
* "France" for an Africa question scores 0 and the counts do not change
* a valid answer raises the count by 1
* every tier can be reached
* Streak mode gives the bonus on the second Rare or Legendary in a row, not the first
* Speed mode gives the bonus at 9 seconds and not at 11 seconds (fake clock)
* Combo stacks both bonuses (100 × 1.5 + 20 = 170 case)
* answer before start returns 409
* answer after the game is finished returns 409
* unknown game id returns 404
* blank answer returns 400

Unit tests (`src/test/java/com/ovchiyan/raritytrivia/unit/`): version 1 targets `GameService` public methods. Version 2 adds one test class per pattern class. A seed data test checks the rules in section 5.

The clock is a test configuration with a clock the test can move forward. The random source is fixed in tests.

Test data reset: valid answers change counts, and the in memory database lives for the whole test run. A test support class in src/test/java/com/ovchiyan/raritytrivia/support/ (outside the acceptance folder) resets the database to the test seed. Every acceptance test and every GameService unit test calls it before each test. Its class name and public method stay the same in version 2, so the frozen acceptance tests keep compiling.

## 17. Docs in the repo

| File | Content |
|---|---|
| `README.md` | what it is, requirements, run, test, Docker option, links to every doc |
| `docs/context-and-requirements.md` | project context, functional and non functional requirements |
| `docs/use-cases.md` | use cases with IDs, flows, and the acceptance tests that cover them |
| `docs/architecture.md` | layers, packages, request to response walkthrough, data |
| `docs/design-patterns.md` | the pattern table with file paths, how and why each was chosen |
| `docs/refactoring-summary.md` | before, after, benefit for each change, plus line counts |
| `docs/design-decisions.md` | this file |
| `docs/uml/` | `.puml` sources and rendered `.png` files |
| `prompts/` | every prompt used, in order, plus `followups.md` |

UML set: use case diagram, version 1 class diagram, version 2 class diagram, sequence diagram for submitting an answer (request to response), game session state diagram, package diagram.

## 18. Running

* Run: `./mvnw spring-boot:run` (PowerShell: `.\mvnw.cmd spring-boot:run`), then open http://localhost:8080
* Test: `./mvnw verify`
* Docker option: `docker build -t how-rare .` then `docker run -p 8080:8080 how-rare`
