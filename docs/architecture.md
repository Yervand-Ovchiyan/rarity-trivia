# Architecture

How Rare? is a layered monolith. One Spring Boot app serves the page, the HTTP API, and the database access, and it builds into one jar. This file describes version 2, the code at tag `v2`.

## Layers

| Layer | Package | What it does |
|---|---|---|
| Page | `src/main/resources/static/` | One HTML page with plain JavaScript. It calls the HTTP API with `fetch` and draws the result. It does no scoring. |
| Web | `web` | `GameController` turns HTTP requests into calls on `GameService` and turns the results into JSON records. `ApiExceptionHandler` turns errors into ProblemDetail JSON with status 400, 404, or 409. |
| Service | `game` and the rule packages | `GameService` is the facade. It runs the game with help from the session, state, matching, rarity, scoring, and events packages. |
| Data | `persistence` | JPA entities, Spring Data repositories, and the seed loader. |

A layer only calls the layer below it. The controller never touches a repository or a rule class. It only calls `GameService`.

## Packages

The diagram below shows the version 2 packages and which package uses which. A label on an arrow names the shared types when the arrow points back up to `game`.

![Version 2 packages](uml/packages.png)

All packages sit under `com.ovchiyan.raritytrivia`.

| Package | Contents |
|---|---|
| `web` | `GameController`, the request and response records, `ApiExceptionHandler` |
| `game` | `GameService` (facade), `GameSession`, `GameSessionBuilder`, the enums `GameMode`, `GameStatus`, and `Tier`, the `AnswerResult` and `Bonus` records, the exceptions |
| `game.state` | `GameState` and the three state classes |
| `matching` | the answer cleanup chain and `AnswerMatcher` |
| `rarity` | the rarity percent strategy and the tier strategy |
| `scoring` | `ScoreRule`, `BaseScore`, the bonus decorators, `ScoringFactory` |
| `events` | the answer submitted event, `AnswerPublisher`, and three listeners |
| `persistence` | `Question`, `AnswerOption`, `Alias`, their repositories, `SeedLoader` |

The class diagrams below show the classes in each package with their pattern roles. The first covers the facade, the session, its states, the builder, and the listeners. The second covers matching, rarity, and scoring.

![Version 2 classes, part 1](uml/class-v2.png)

![Version 2 classes, part 2](uml/class-v2-rules.png)

For comparison, the diagram below shows version 1, where most of the logic sat in `GameService`.

![Version 1 classes](uml/class-v1.png)

## Data

### What is stored

The database is H2. The app uses a file database in `./data`, which git ignores, so counts survive a restart. The tests use an in memory database with the `test` profile.

There are three tables:

* `questions`: id, category, and text.
* `answer_options`: one row per valid answer to a question, with its display name, its cleaned name, and its answer count.
* `aliases`: other spellings of an answer, such as "usa" for "United States", with the cleaned text.

Hibernate creates the tables from the entity classes. Game sessions are not stored. `GameService` keeps them in a map in memory, so a game in progress is gone after a restart. The answer counts are the only data that changes while people play.

### How it is seeded

`SeedLoader` runs when the app starts, after all the beans exist and before the web server takes requests. That way no request can see empty tables. If the `questions` table is empty, it reads `src/main/resources/seed/questions.json` and saves 18 questions with their answers, starting counts, and aliases. If the table already has questions, it does nothing, so the counts players built up are kept.

Names and aliases go through the same cleanup links as typed answers (`AnswerMatcher.clean`) before they are saved. That way the lookup compares both sides in the same form.

The starting counts are generated for this game. They are not real survey results, and the page says so in its footer.

## Game session states

A session moves through three states. Each state is a class in `game.state` that decides which actions it allows. An action that the state does not allow throws `GameStateException`, and the API answers 409.

![Game session states](uml/state-game-session.png)

## Request to response walkthrough: submitting an answer

The sequence diagram below follows one answer from the page to the JSON response. The numbered steps after it match the diagram.

![Submitting one answer](uml/sequence-submit-answer.png)

1. The player types an answer and presses Enter. The page sends `POST /api/games/{id}/answers` with `{"answer": "..."}`.
2. Spring checks the body. A blank answer stops here with 400.
3. `GameController.submitAnswer` calls `GameService.submitAnswer(gameId, typed)`. This method is `@Transactional`, so a database transaction starts.
4. `GameService` finds the session. An unknown id throws `GameNotFoundException`, which becomes 404.
5. `GameService` calls `GameSession.answer(scoring)`. The session hands the call to its current state. `NotStartedState` and `FinishedState` throw, which becomes 409. `InProgressState` goes on.
6. `InProgressState` runs the scoring, which is `GameService.scoreAnswer`.
7. `scoreAnswer` asks the session how long ago the question was sent. The clock is a Spring bean, so tests can move it.
8. `AnswerMatcher.match` runs the chain: trim spaces, lowercase, accents and punctuation, name match, alias match. The chain stops at the first link that finds a match, or when the cleaned text is empty.
9. If there is a match, `AnswerOptionRepository.sumCountsByQuestionId` gives the total count for the question. `RarityStrategy.percent` turns the answer's count and the total into a percent, using the counts from before this answer.
10. `TierStrategy.tierFor` turns the percent into a tier and its base points.
11. The session's `ScoreRule`, which `ScoringFactory` built for the game's mode, scores the answer. Each bonus decorator adds its bonus on top of the inner rule.
12. `AnswerPublisher.publish` sends an `AnswerSubmittedEvent` to the three listeners in order: `CountUpdater` adds 1 to the answer's count if it was valid, `ScoreTracker` adds the points to the total, and `StreakTracker` extends or resets the streak.
13. Back in `InProgressState`, the session saves the result and moves to the next question. If there are questions left, it sends the next one, which starts its 10 second window. After the last question it changes to `FinishedState`.
14. The transaction commits, and the new count is saved.
15. `GameController` builds an `AnswerResultResponse` from the result and the session, and Spring sends it as JSON with status 200.
16. The page moves the meter to the percent, shows the tier, and lists the points and bonuses.
