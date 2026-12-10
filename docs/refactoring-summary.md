# Refactoring summary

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

These numbers were taken at tag `v2` with `git ls-files 'src/main/java/*.java' | xargs wc -l`. They count main source files only, not tests.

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
| `persistence/SeedLoader.java` | 82 |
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
| Total | 1829 |

File paths are relative to `src/main/java/com/ovchiyan/raritytrivia/`.
