# Refactoring summary

Version 1 (tag `v1`) is the first working build. Version 2 (tag `v2`) is the same game after the refactor: same behavior, same HTTP API, same JSON. This file lists each change, then the line counts.

## Proof that behavior did not change

The acceptance tests in `src/test/java/com/ovchiyan/raritytrivia/acceptance/` were written before the `v1` tag and were not edited after it. This command prints nothing:

```
git diff --stat v1 v2 -- 'src/test/java/*acceptance*'
```

All 31 acceptance tests pass on both tags. They start the full app and call the HTTP API, so they test the game from the outside, the same way the page uses it. The version 1 unit tests also still pass, because they only call public methods of `GameService` that kept their signatures.

## Before, after, benefit

### Answer cleanup

* Before: `GameService` had a static `cleanText` method that did all the cleanup in one go, and `submitAnswer` did the name and alias lookups inline. `SeedLoader` called `GameService.cleanText`.
* After: a Chain of Responsibility in the `matching` package. Five links (trim spaces, lowercase, accents and punctuation, name match, alias match) each do one step. The chain stops at a match or at empty text. `AnswerMatcher` builds the chain, and `SeedLoader` uses the same links.
* Benefit: each step can be tested and changed on its own. A new cleanup step is one new class.

### Rarity and tiers

* Before: `submitAnswer` worked out the percent inline, picked the tier with if statements, and picked the base points with a switch on the tier.
* After: `RarityStrategy` (with `ShareOfAnswersRarity`) computes the percent. `TierStrategy` (with `FixedCutoffTiers`) maps the percent to a tier and its base points.
* Benefit: the cutoffs live in one small table in one class. Changing them, or the way the percent is computed, does not touch the game flow.

### Scoring bonuses

* Before: `submitAnswer` computed the streak multiplier and the speed bonus with if statements and built the bonus list by hand.
* After: `BaseScore` gives the base points. `StreakBonus` and `SpeedBonus` are decorators that each wrap another `ScoreRule` and add one bonus.
* Benefit: each bonus is one class with its own tests. The order the bonuses apply in is set by how they are wrapped, not by the order of if statements.

### Modes

* Before: a switch on the mode inside `submitAnswer` turned the streak and speed bonuses on or off.
* After: `ScoringFactory.forMode` builds the score rule for a mode once, when the game is created, and the session keeps it.
* Benefit: one place knows which bonuses each mode has. Adding a mode means adding one case to the factory.

### Session lifecycle

* Before: `GameSession` had a `status` field. `startGame` and `submitAnswer` checked it with if statements and changed it with `setStatus`.
* After: the State pattern in `game.state`. `GameSession` holds a `GameState`, and `NotStartedState`, `InProgressState`, and `FinishedState` each decide what `start` and `answer` do.
* Benefit: the rules for each stage of a game are in one class each. No method checks the status any more.

### Session setup

* Before: `createGame` called the `GameSession` constructor with four values and did no checks of its own.
* After: `GameSessionBuilder` takes the category, mode, question count, questions, score rule, and clock, and `build()` checks them all before it creates the session.
* Benefit: a session is always valid from the start, and the error message says which setting is wrong.

### After answer updates

* Before: after scoring, `submitAnswer` added 1 to the count, added the points to the total, and set the streak, all inline.
* After: `AnswerPublisher` sends an `AnswerSubmittedEvent` to three listeners: `CountUpdater`, `ScoreTracker`, and `StreakTracker`, in that order.
* Benefit: scoring does not need to know what happens after it. A new reaction to an answer is a new listener.

### Facade

* Before: `GameService` was 230 lines, and `submitAnswer` alone was about 100 lines.
* After: `GameService` is 146 lines. It is a facade that calls the classes above, and its longest method is under 20 lines.
* Benefit: the controller still calls the same five methods, and a reader can follow one answer through short, named steps.

## Total line counts

| | Version 1 | Version 2 |
|---|---|---|
| Main source files | 29 | 61 |
| Main source lines | 1019 | 1838 |
| `GameService.java` lines | 230 | 146 |
| Test files | 23 | 49 |

Version 2 has 819 more lines of main code. Most of it is the new small classes, their pattern headers, and their interfaces. The code that runs for one answer did not grow much. It is split into more files, and each file does one thing.

## Version 1 line counts

These numbers were taken at tag `v1` with `git ls-files 'src/main/java/*.java' | xargs wc -l`. They count main source files only, not tests.

| File | Lines |
|---|---|
| `RarityTriviaApplication.java` | 12 |
| `game/AnswerResult.java` | 21 |
| `game/Bonus.java` | 5 |
| `game/GameConfig.java` | 25 |
| `game/GameMode.java` | 9 |
| `game/GameNotFoundException.java` | 9 |
| `game/GameService.java` | 230 |
| `game/GameSession.java` | 113 |
| `game/GameStateException.java` | 9 |
| `game/GameStatus.java` | 8 |
| `game/Tier.java` | 9 |
| `game/UnknownCategoryException.java` | 9 |
| `persistence/Alias.java` | 45 |
| `persistence/AliasRepository.java` | 10 |
| `persistence/AnswerOption.java` | 75 |
| `persistence/AnswerOptionRepository.java` | 16 |
| `persistence/Question.java` | 59 |
| `persistence/QuestionRepository.java` | 16 |
| `persistence/SeedLoader.java` | 79 |
| `web/AnswerRequest.java` | 8 |
| `web/AnswerResultResponse.java` | 30 |
| `web/ApiExceptionHandler.java` | 70 |
| `web/CreateGameRequest.java` | 10 |
| `web/GameController.java` | 61 |
| `web/GameCreatedResponse.java` | 7 |
| `web/GameStartedResponse.java` | 7 |
| `web/GameSummaryResponse.java` | 40 |
| `web/OptionsResponse.java` | 9 |
| `web/QuestionResponse.java` | 18 |
| Total | 1019 |

File paths are relative to `src/main/java/com/ovchiyan/raritytrivia/`.

## Version 2 line counts

These numbers were taken at tag `v2` with `git ls-files 'src/main/java/*.java' | xargs wc -l`. They count main source files only, not tests. One fix from the final review came after the tag: `SeedLoader` now loads the seed before the web server starts, and its long method is split in two. That took `persistence/SeedLoader.java` from 82 to 91 lines, and the table shows the number after the fix.

| File | Lines |
|---|---|
| `RarityTriviaApplication.java` | 12 |
| `events/AnswerListener.java` | 11 |
| `events/AnswerPublisher.java` | 31 |
| `events/AnswerSubmittedEvent.java` | 17 |
| `events/CountUpdater.java` | 22 |
| `events/ScoreTracker.java` | 19 |
| `events/StreakTracker.java` | 23 |
| `game/AnswerResult.java` | 21 |
| `game/Bonus.java` | 5 |
| `game/GameConfig.java` | 25 |
| `game/GameMode.java` | 9 |
| `game/GameNotFoundException.java` | 9 |
| `game/GameService.java` | 146 |
| `game/GameSession.java` | 159 |
| `game/GameSessionBuilder.java` | 73 |
| `game/GameStateException.java` | 9 |
| `game/GameStatus.java` | 8 |
| `game/Tier.java` | 14 |
| `game/UnknownCategoryException.java` | 9 |
| `game/state/FinishedState.java` | 36 |
| `game/state/GameState.java` | 30 |
| `game/state/InProgressState.java` | 44 |
| `game/state/NotStartedState.java` | 37 |
| `matching/AccentsAndPunctuationHandler.java` | 19 |
| `matching/AliasMatchHandler.java` | 26 |
| `matching/AnswerCheck.java` | 40 |
| `matching/AnswerHandler.java` | 28 |
| `matching/AnswerMatcher.java` | 43 |
| `matching/LowercaseHandler.java` | 17 |
| `matching/NameMatchHandler.java` | 24 |
| `matching/TrimSpacesHandler.java` | 14 |
| `persistence/Alias.java` | 45 |
| `persistence/AliasRepository.java` | 10 |
| `persistence/AnswerOption.java` | 75 |
| `persistence/AnswerOptionRepository.java` | 16 |
| `persistence/Question.java` | 59 |
| `persistence/QuestionRepository.java` | 16 |
| `persistence/SeedLoader.java` | 91 |
| `rarity/FixedCutoffTiers.java` | 35 |
| `rarity/RarityStrategy.java` | 12 |
| `rarity/ShareOfAnswersRarity.java` | 26 |
| `rarity/TierScore.java` | 11 |
| `rarity/TierStrategy.java` | 11 |
| `scoring/BaseScore.java` | 14 |
| `scoring/Score.java` | 30 |
| `scoring/ScoreDecorator.java` | 27 |
| `scoring/ScoreInput.java` | 23 |
| `scoring/ScoreRule.java` | 11 |
| `scoring/ScoringFactory.java` | 24 |
| `scoring/SpeedBonus.java` | 30 |
| `scoring/StreakBonus.java` | 32 |
| `web/AnswerRequest.java` | 8 |
| `web/AnswerResultResponse.java` | 30 |
| `web/ApiExceptionHandler.java` | 70 |
| `web/CreateGameRequest.java` | 10 |
| `web/GameController.java` | 61 |
| `web/GameCreatedResponse.java` | 7 |
| `web/GameStartedResponse.java` | 7 |
| `web/GameSummaryResponse.java` | 40 |
| `web/OptionsResponse.java` | 9 |
| `web/QuestionResponse.java` | 18 |
| Total | 1838 |

File paths are relative to `src/main/java/com/ovchiyan/raritytrivia/`.
