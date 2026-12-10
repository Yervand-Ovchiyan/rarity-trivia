# Use cases

The diagram below shows the player, the six use cases, and how they connect.

![Use case diagram](uml/use-cases.png)

Requirement IDs (FR and NFR) come from [context-and-requirements.md](context-and-requirements.md). The acceptance tests are in `src/test/java/com/ovchiyan/raritytrivia/acceptance/`.

## Coverage

| Use case | Requirements |
|---|---|
| UC1 Choose category and mode | FR1, FR2, FR22 |
| UC2 Start a game | FR3, FR4, FR21 |
| UC3 Answer a question | FR5, FR6, FR7, FR10, FR11, FR12, FR13, FR16, FR21, FR22 |
| UC4 See the rarity result | FR8, FR9, FR14, FR15 |
| UC5 Finish and see the total | FR17, FR18, FR19 |
| UC6 Try an action the game state does not allow | FR20 |

## UC1 Choose category and mode

**Actor:** Player

**Preconditions:** The app is running and the player has the page open.

**Main flow:**

1. The page asks the server for the categories and modes.
2. The page shows the setup form with the categories Geography, Science, Sports, and Mixed, and the modes Classic, Streak, Speed, and Combo.
3. The player picks one category and one mode and clicks Start.
4. The page sends the category and mode to the server.
5. The server creates a game session in the NOT_STARTED state and returns its game id.

**Alternate flows:**

* 4a. The request has no category or an unknown mode. The server returns HTTP 400 and creates no game.

**Postconditions:** A game session exists in NOT_STARTED with the chosen category and mode.

**Requirements:** FR1, FR2, FR22

**Acceptance tests:**

* `ChooseCategoryAndModeAcceptanceTest.optionsListTheSeedCategoriesPlusMixedAndAllFourModes`
* `ChooseCategoryAndModeAcceptanceTest.creatingAGameReturns201WithAGameIdInNotStarted`
* `ChooseCategoryAndModeAcceptanceTest.creatingAMixedGameWorks`
* `ChooseCategoryAndModeAcceptanceTest.unknownModeReturns400`
* `ChooseCategoryAndModeAcceptanceTest.missingCategoryReturns400`
* `ChooseCategoryAndModeAcceptanceTest.unknownCategoryReturns400`

## UC2 Start a game

**Actor:** Player

**Preconditions:** A game session exists in NOT_STARTED (UC1).

**Main flow:**

1. The page asks the server to start the game.
2. The server picks 5 questions. A category game picks 5 of that category's 6 questions. A Mixed game picks 5 of all 18.
3. The server moves the game to IN_PROGRESS and records the time it sends question 1.
4. The server returns question 1 of 5.
5. The page shows the question text, "Question 1 of 5", and the answer box. In Speed and Combo modes it also starts a 10 second countdown.

**Alternate flows:**

* 1a. The game id is unknown. The server returns HTTP 404.
* 1b. The game is already IN_PROGRESS or FINISHED. See UC6.

**Postconditions:** The game is IN_PROGRESS and question 1 is showing.

**Requirements:** FR3, FR4, FR21

**Acceptance tests:**

* `StartGameAcceptanceTest.startingAGameMovesItToInProgressAndSendsQuestionOneOfFive`
* `StartGameAcceptanceTest.aGameUsesFiveDifferentQuestionsFromItsCategory`
* `StartGameAcceptanceTest.startingAnUnknownGameIdReturns404`
* `StartGameAcceptanceTest.readingAnUnknownGameIdReturns404`

## UC3 Answer a question

**Actor:** Player

**Preconditions:** The game is IN_PROGRESS and a question is showing (UC2).

**Main flow:**

1. The player types an answer and clicks Submit.
2. The server cleans the answer: trim, collapse spaces, lowercase, remove accent marks, replace punctuation with spaces.
3. The server finds the valid answer whose cleaned name or cleaned alias equals the cleaned text.
4. The server works out the rarity percent and tier (UC4) and the base points.
5. The server adds the bonuses the mode allows, in this order: streak bonus (Streak and Combo), then speed bonus (Speed and Combo). The speed bonus uses the server clock.
6. The server adds 1 to the matched answer's count, adds the points to the total, and updates the streak.
7. The server returns the answer result with the next question.

**Alternate flows:**

* 1a. The answer is blank. The server returns HTTP 400 and the game does not change.
* 1b. The game id is unknown. The server returns HTTP 404.
* 1c. The game is NOT_STARTED or FINISHED. See UC6.
* 3a. No valid answer matches. The result is "Not a valid answer" with 0 points and no tier. No count changes, and the streak breaks. The flow continues at step 7.
* 5a. The answer arrives more than 10 seconds after the question was sent. It is still accepted, with no speed bonus.
* 5b. This answer is Rare or Legendary but the previous answer was not, or this is the first answer. No streak bonus.
* 7a. This was the fifth answer. See UC5.

**Postconditions:** The answer is recorded in the game, the total and streak are updated, and for a valid answer the count in the database is 1 higher.

**Requirements:** FR5, FR6, FR7, FR10, FR11, FR12, FR13, FR16, FR21, FR22

**Acceptance tests:**

* `AnswerQuestionAcceptanceTest.usaMatchesUnitedStates`
* `AnswerQuestionAcceptanceTest.anAnswerTypedWithoutTheAccentMatchesTheAccentedName`
* `AnswerQuestionAcceptanceTest.anAccentedAnswerWithCapitalsExtraSpacesAndACurlyApostropheMatches`
* `AnswerQuestionAcceptanceTest.franceForAnAfricaQuestionScoresZeroAndTheCountsDoNotChange`
* `AnswerQuestionAcceptanceTest.aValidAnswerRaisesItsCountByOne`
* `AnswerQuestionAcceptanceTest.blankAnswerReturns400AndTheQuestionStaysTheSame`
* `AnswerQuestionAcceptanceTest.answerToAnUnknownGameIdReturns404`
* `ModeBonusAcceptanceTest.streakModeGivesTheBonusOnTheSecondRareOrLegendaryInARowNotTheFirst`
* `ModeBonusAcceptanceTest.streakModeGivesNoBonusAfterACommonAnswer`
* `ModeBonusAcceptanceTest.speedModeGivesTheBonusAtNineSecondsAndNotAtElevenSeconds`
* `ModeBonusAcceptanceTest.comboStacksStreakAndSpeedBonusesForA170PointLegendary`
* `ModeBonusAcceptanceTest.classicModeGivesNoBonusesEvenForAFastRareStreak`

## UC4 See the rarity result

**Actor:** Player

**Preconditions:** The server has scored an answer (UC3).

**Main flow:**

1. The server works out the rarity percent: the matched answer's count divided by the total count for the question, times 100. It uses the counts before this answer and rounds to 1 decimal place.
2. The server picks the tier: Common at 15 or more, Uncommon from 5 to under 15, Rare from 1 to under 5, Legendary under 1.
3. The page receives the answer result: typed text, valid flag, matched answer, rarity percent, tier, base points, each bonus, points, running total, state, and next question.
4. The page fills a bar to 100 minus the rarity percent over about 1.2 seconds.
5. The page shows the tier label in its color: Common gray, Uncommon green, Rare blue, Legendary gold.
6. The page lists the base points and each bonus.
7. The player clicks Next and the page shows the next question.

**Alternate flows:**

* 3a. The answer was not valid. The page shows "Not a valid answer" and 0 points, with no bar and no tier.
* 7a. The game is FINISHED. The Next button goes to the end screen (UC5).

**Postconditions:** The player has seen the rarity, tier, and points for the answer.

**Requirements:** FR8, FR9, FR14, FR15

**Acceptance tests:**

* `RarityResultAcceptanceTest.everyTierCanBeReachedWithTheRightPercentAndBasePoints`
* `RarityResultAcceptanceTest.theAnswerResultHasEveryFieldThePageNeeds`

## UC5 Finish and see the total

**Actor:** Player

**Preconditions:** The player has submitted the fifth answer (UC3).

**Main flow:**

1. The server moves the game to FINISHED and returns the result with no next question.
2. The page asks the server for the game.
3. The server returns the state FINISHED, the total score, and each answer with its tier and points.
4. The page shows the end screen: the total score and a table of all 5 answers.
5. The player clicks Play again and the page goes back to the setup form (UC1).

**Alternate flows:**

* 2a. The game id is unknown, for example after an app restart. The server returns HTTP 404.

**Postconditions:** The game is FINISHED and cannot take more answers.

**Requirements:** FR17, FR18, FR19

**Acceptance tests:**

* `FinishGameAcceptanceTest.aFullClassicGameReturnsTheRightTotal`
* `FinishGameAcceptanceTest.theFifthAnswerFinishesTheGameWithNoNextQuestion`
* `FinishGameAcceptanceTest.theSummaryListsEveryAnswerWithItsTierAndPoints`

## UC6 Try an action the game state does not allow

**Actor:** Player (or any client that calls the API)

**Preconditions:** A game session exists.

**Main flow:**

1. The player or client sends an action the current state does not allow: an answer to a NOT_STARTED game, a start to an IN_PROGRESS game, or a start or an answer to a FINISHED game.
2. The server refuses the action and returns HTTP 409 with a message that names the problem.
3. The game state does not change.

**Alternate flows:**

* 1a. The game id is unknown. The server returns HTTP 404 instead.

**Postconditions:** The game is in the same state as before the request.

**Requirements:** FR20

**Acceptance tests:**

* `NotAllowedActionAcceptanceTest.answerBeforeStartReturns409AndTheGameStaysNotStarted`
* `NotAllowedActionAcceptanceTest.startingAGameTwiceReturns409`
* `NotAllowedActionAcceptanceTest.answerAfterTheGameIsFinishedReturns409AndAddsNoAnswer`
* `NotAllowedActionAcceptanceTest.startingAFinishedGameReturns409`
