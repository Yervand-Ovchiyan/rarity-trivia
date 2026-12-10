# Design patterns

Version 2 uses seven counted patterns, plus Facade as a backup. Every class that plays a role starts with a Javadoc header whose first line is `Pattern: <name> (<role>).`, so a reader can search the code for "Pattern:" and find them all.

All paths below are under `src/main/java/com/ovchiyan/raritytrivia/`.

## The patterns

| # | Pattern | Role | Main files | Why it fits |
|---|---|---|---|---|
| 1 | Strategy | Strategy and concrete strategy | [rarity/RarityStrategy.java](../src/main/java/com/ovchiyan/raritytrivia/rarity/RarityStrategy.java), [rarity/ShareOfAnswersRarity.java](../src/main/java/com/ovchiyan/raritytrivia/rarity/ShareOfAnswersRarity.java), [rarity/TierStrategy.java](../src/main/java/com/ovchiyan/raritytrivia/rarity/TierStrategy.java), [rarity/FixedCutoffTiers.java](../src/main/java/com/ovchiyan/raritytrivia/rarity/FixedCutoffTiers.java) | The rarity math and the tier cutoffs can change without touching the game flow. `GameService` only knows the two interfaces. |
| 2 | Chain of Responsibility | Handler, concrete handlers, and client | [matching/AnswerHandler.java](../src/main/java/com/ovchiyan/raritytrivia/matching/AnswerHandler.java), [matching/TrimSpacesHandler.java](../src/main/java/com/ovchiyan/raritytrivia/matching/TrimSpacesHandler.java), [matching/LowercaseHandler.java](../src/main/java/com/ovchiyan/raritytrivia/matching/LowercaseHandler.java), [matching/AccentsAndPunctuationHandler.java](../src/main/java/com/ovchiyan/raritytrivia/matching/AccentsAndPunctuationHandler.java), [matching/NameMatchHandler.java](../src/main/java/com/ovchiyan/raritytrivia/matching/NameMatchHandler.java), [matching/AliasMatchHandler.java](../src/main/java/com/ovchiyan/raritytrivia/matching/AliasMatchHandler.java), [matching/AnswerMatcher.java](../src/main/java/com/ovchiyan/raritytrivia/matching/AnswerMatcher.java) | Each cleanup step has one job. A link either handles the answer and stops the chain, or passes it on. A new step is one new class added to the chain in `AnswerMatcher`. |
| 3 | Observer | Subject, observer, event, and concrete observers | [events/AnswerPublisher.java](../src/main/java/com/ovchiyan/raritytrivia/events/AnswerPublisher.java), [events/AnswerListener.java](../src/main/java/com/ovchiyan/raritytrivia/events/AnswerListener.java), [events/AnswerSubmittedEvent.java](../src/main/java/com/ovchiyan/raritytrivia/events/AnswerSubmittedEvent.java), [events/CountUpdater.java](../src/main/java/com/ovchiyan/raritytrivia/events/CountUpdater.java), [events/ScoreTracker.java](../src/main/java/com/ovchiyan/raritytrivia/events/ScoreTracker.java), [events/StreakTracker.java](../src/main/java/com/ovchiyan/raritytrivia/events/StreakTracker.java) | The game does not need to know who reacts to an answer. A new reaction is a new listener class, and the game code does not change. |
| 4 | State | Context, state, and concrete states | [game/GameSession.java](../src/main/java/com/ovchiyan/raritytrivia/game/GameSession.java), [game/state/GameState.java](../src/main/java/com/ovchiyan/raritytrivia/game/state/GameState.java), [game/state/NotStartedState.java](../src/main/java/com/ovchiyan/raritytrivia/game/state/NotStartedState.java), [game/state/InProgressState.java](../src/main/java/com/ovchiyan/raritytrivia/game/state/InProgressState.java), [game/state/FinishedState.java](../src/main/java/com/ovchiyan/raritytrivia/game/state/FinishedState.java) | Each state decides which actions it allows. This replaces the if statements on a status field from version 1. |
| 5 | Builder | Builder | [game/GameSessionBuilder.java](../src/main/java/com/ovchiyan/raritytrivia/game/GameSessionBuilder.java) | A session has six settings and must be valid when it is created. `build()` checks them all, so a half set up session never exists. |
| 6 | Decorator | Component, concrete component, decorator, and concrete decorators | [scoring/ScoreRule.java](../src/main/java/com/ovchiyan/raritytrivia/scoring/ScoreRule.java), [scoring/BaseScore.java](../src/main/java/com/ovchiyan/raritytrivia/scoring/BaseScore.java), [scoring/ScoreDecorator.java](../src/main/java/com/ovchiyan/raritytrivia/scoring/ScoreDecorator.java), [scoring/StreakBonus.java](../src/main/java/com/ovchiyan/raritytrivia/scoring/StreakBonus.java), [scoring/SpeedBonus.java](../src/main/java/com/ovchiyan/raritytrivia/scoring/SpeedBonus.java) | Bonuses stack on top of the base score without changing the base score code. Combo is just two decorators around the base. |
| 7 | Factory (simple factory) | Factory | [scoring/ScoringFactory.java](../src/main/java/com/ovchiyan/raritytrivia/scoring/ScoringFactory.java) | It turns a mode name into the right stack of score rules. It is the one place that knows which bonuses each mode has. It is a simple factory: one class with one method that picks which objects to build, not the Factory Method or Abstract Factory pattern from the Gang of Four book. |

The unit tests for each pattern are in `src/test/java/com/ovchiyan/raritytrivia/unit/`, in folders with the same names as the packages: `rarity`, `matching`, `events`, `state`, `game`, and `scoring`.

## How the patterns were chosen

We did not start from a list of patterns and look for places to put them. We looked for the parts of the game that change or come in more than one kind, and picked the pattern that fits each one.

* Cleanup steps: an answer goes through several small steps before the lookup, and we added and reordered steps while building. That is a chain.
* Tier rules: the way a percent becomes a tier is a rule that could be swapped, for example for different cutoffs. That is a strategy.
* Bonuses: the streak bonus and the speed bonus can be on or off, alone or together. Wrapping the base score with decorators covers every mix.
* Modes: four modes each need a different mix of bonuses. One factory maps a mode to its mix.
* Lifecycle: a game is not started, in progress, or finished, and each stage allows different actions. That is the State pattern.
* Setup options: a session needs a category, a mode, a question count, questions, a score rule, and a clock, and all of them must be valid. That is a builder.
* Reactions to an answer: after an answer, the count, the total, and the streak all update. Each is a listener on one event, so the scoring code does not list them.

## Backup: Facade

[game/GameService.java](../src/main/java/com/ovchiyan/raritytrivia/game/GameService.java) is a facade. The controller calls five short methods on it and never sees the matcher, the strategies, the score rules, the session states, or the listeners behind it. If one of the seven patterns above is not accepted, this is the eighth.

## Also present, not counted

* Repository: [persistence/QuestionRepository.java](../src/main/java/com/ovchiyan/raritytrivia/persistence/QuestionRepository.java), [persistence/AnswerOptionRepository.java](../src/main/java/com/ovchiyan/raritytrivia/persistence/AnswerOptionRepository.java), and [persistence/AliasRepository.java](../src/main/java/com/ovchiyan/raritytrivia/persistence/AliasRepository.java) are Spring Data JPA repositories. Spring writes the code for them, so we do not count them.
* Singleton: every Spring bean, such as `GameService`, `AnswerMatcher`, and `ScoringFactory`, is a singleton by default. That comes from Spring, not from our code, so we do not count it.
