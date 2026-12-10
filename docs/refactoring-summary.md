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
