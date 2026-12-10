# How Rare?

[![CI](https://github.com/Yervand-Ovchiyan/rarity-trivia/actions/workflows/ci.yml/badge.svg)](https://github.com/Yervand-Ovchiyan/rarity-trivia/actions/workflows/ci.yml)

A trivia game in the browser where rare answers score more. Each question has many right answers, like "Name a country in Africa." The game counts how many players gave each answer. The fewer players who gave yours, the more points it is worth.

A game is 5 questions from one category (Geography, Science, Sports, or Mixed) in one of four modes:

* Classic: base points only.
* Streak: two Rare or Legendary answers in a row, and the second scores 1.5 times.
* Speed: answer within 10 seconds for 20 extra points.
* Combo: the streak and speed bonuses together.

| Tier | Share of players | Base points |
|---|---|---|
| Common | 15% or more | 10 |
| Uncommon | 5% to under 15% | 25 |
| Rare | 1% to under 5% | 50 |
| Legendary | under 1% | 100 |

The screenshot below shows the result of a Combo answer with both bonuses.

![Result of a Legendary answer in Combo mode](docs/screenshots/result.png)

This is Part 1 of a CS 2026 final: a monolithic Spring Boot app, built first as a plain working version (tag `v1`) and then refactored with seven design patterns (tag `v2`).

## Requirements

* Java 21 or newer. The Maven wrapper downloads Maven for you.
* Or Docker, if you do not want to install Java.

## How to run

Bash:

```bash
./mvnw spring-boot:run
```

PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Then open http://localhost:8080.

The answer counts are saved in an H2 database file in `./data`, so they are kept between runs. Delete that folder to start again from the seed counts.

## How to test

Bash:

```bash
./mvnw verify
```

PowerShell:

```powershell
.\mvnw.cmd verify
```

This runs the unit tests and the acceptance tests. The acceptance tests start the whole app on a random port and play through the HTTP API.

## Docker option

If you have Docker but no Java, build and run the image:

```bash
docker build -t how-rare .
docker run --rm -p 8080:8080 how-rare
```

Then open http://localhost:8080.

## Seed data

The starting answer counts were generated for this game. They are not real survey results. The page says this in its footer. The questions and counts are in `src/main/resources/seed/questions.json`.

## Docs

* [Context and requirements](docs/context-and-requirements.md): the project context and the functional and non functional requirements
* [Use cases](docs/use-cases.md): the use cases, their flows, and the acceptance tests that cover them
* [Architecture](docs/architecture.md): layers, packages, data, and a request to response walkthrough
* [Design patterns](docs/design-patterns.md): the seven patterns with their files and why each fits
* [Refactoring summary](docs/refactoring-summary.md): before, after, and benefit for each change, plus line counts for `v1` and `v2`
* [Design decisions](docs/design-decisions.md): every decision made while planning
* [UML diagrams](docs/uml/): the PlantUML sources and the rendered PNG files
* [Screenshots](docs/screenshots/): each screen of the game
* [Prompts](prompts/): every prompt used to build the app, in order, plus [followups.md](prompts/followups.md)
* [How the prompts were made](prompts/README.md): how the app was built with AI
