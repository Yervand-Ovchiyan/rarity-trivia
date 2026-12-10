# Context and requirements

## Context

How Rare? is a trivia game that runs in the browser. The game shows an open question like "Name a country in Africa." and the player types any answer they want. The server checks the answer against a complete list of valid answers and looks up how many past players gave the same one. A rare answer scores more points than a common one.

The game is for one player at a time on one computer. There are no accounts, no online multiplayer, and no leaderboard.

This project is Part 1 of my CS 2026 final. Part 1 is the monolith: one Spring Boot app, built into one jar, started with one command. The app makes no calls to outside APIs. All questions and answer counts live in its own H2 database.

The starting answer counts come from a seed file made for this game. They are not real survey results.

## Functional requirements

| ID | Requirement |
|---|---|
| FR1 | The setup form lists the categories Geography, Science, Sports, and Mixed, and the modes Classic, Streak, Speed, and Combo. |
| FR2 | Creating a game with a category and a mode returns a new game id with the state NOT_STARTED. |
| FR3 | Starting a NOT_STARTED game moves it to IN_PROGRESS and returns question 1 of 5. |
| FR4 | A category game uses 5 of that category's 6 questions, and a Mixed game uses 5 of all 18 questions. |
| FR5 | Before matching, the server trims the answer, collapses repeated spaces, lowercases it, removes accent marks, and replaces punctuation with spaces. |
| FR6 | A cleaned answer is valid when it equals the cleaned name or a cleaned alias of one of the question's valid answers. |
| FR7 | An answer with no match is "Not a valid answer": it scores 0 points, has no tier, and changes no counts. |
| FR8 | A valid answer gets a rarity percent equal to its count divided by the total count for the question, times 100, using the counts before this answer, shown with 1 decimal place. |
| FR9 | The tier comes from the rarity percent: Common at 15 or more (10 points), Uncommon from 5 to under 15 (25 points), Rare from 1 to under 5 (50 points), Legendary under 1 (100 points). |
| FR10 | After a valid answer is scored, the count of the matched answer goes up by 1 in the database. |
| FR11 | In Streak and Combo modes, a Rare or Legendary answer right after a Rare or Legendary answer in the same game has its points multiplied by 1.5, rounded down. |
| FR12 | In Speed and Combo modes, an answer that reaches the server within 10 seconds of the server sending the question gets 20 extra points, timed by the server clock. |
| FR13 | Points are built in this order: base points, then the streak bonus, then the speed bonus, and Classic mode uses base points only. |
| FR14 | The answer result returns the typed text, whether it was valid, the matched answer, the rarity percent, the tier, the base points, each bonus, the points, the running total, the game state, and the next question. |
| FR15 | The page shows the result with a bar that fills to 100 minus the rarity percent over about 1.2 seconds, then shows the tier label in its color. |
| FR16 | Speed and Combo modes show a 10 second countdown, and an answer after the countdown is still accepted with no speed bonus. |
| FR17 | After the fifth answer the game state is FINISHED and the result has no next question. |
| FR18 | The end screen shows the total score and a table of all 5 answers with each tier and points. |
| FR19 | Reading a game by id returns its current state and a summary of the answers so far. |
| FR20 | An action the current game state does not allow (answer before start, start twice, answer after the end) returns HTTP 409 with a clear message. |
| FR21 | A request with an unknown game id returns HTTP 404. |
| FR22 | A bad request body (missing category, unknown mode, blank answer) returns HTTP 400. |

## Non functional requirements

| ID | Requirement |
|---|---|
| NFR1 | The app starts with one command: `./mvnw spring-boot:run`, or `docker run` for the Docker option. |
| NFR2 | The build makes one deployable jar that holds the server, the page, and the seed data. |
| NFR3 | The app runs on Java 21 or newer. |
| NFR4 | Answer counts are kept in an H2 file between runs. The seed file loads only when the database is empty. |
| NFR5 | The seed counts are labeled as not real survey results, in the seed file and in the page footer, and no doc calls them real data. |
| NFR6 | The project has unit tests and acceptance tests, and `./mvnw verify` runs them all locally and in CI. |
| NFR7 | The app makes no calls to outside APIs. |
