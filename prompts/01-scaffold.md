# Prompt 01: scaffold the project

## Goal

Create the empty Spring Boot project so it builds, runs, tests, and runs in Docker. No game logic yet.

## Read first

* `CLAUDE.md`
* `docs/design-decisions.md` sections 2, 11, 12, 13, 18
* Skill `spring-boot-4-notes`

## Tasks

1. Look up the latest Spring Boot 4.1.x patch release. Create a Maven project with the Maven wrapper in the repo root. Group `com.ovchiyan`, artifact `rarity-trivia`, package `com.ovchiyan.raritytrivia`. Set `<maven.compiler.release>21</maven.compiler.release>`.
2. Dependencies: Spring MVC, Spring Data JPA, validation, H2, and the matching Boot 4 test starters. Nothing else.
3. Config:
   * `application.yml`: port 8080, H2 file database at `./data/howrare`, H2 console at `/h2-console`, JPA creates the schema.
   * `application-test.yml` for the `test` profile: in memory H2.
4. A placeholder `src/main/resources/static/index.html` that says "How Rare? is under construction." Use the final file names `app.js` and `styles.css` (empty for now).
5. One smoke test that starts the app with the `test` profile on a random port and checks that `GET /` returns 200.
6. `.gitignore` for Java, Maven, IDE files, `data/`, and `tools/`. `.gitattributes` that forces LF line endings for `mvnw` and `*.sh`, so the wrapper works inside Linux containers.
7. A two stage `Dockerfile`: stage one uses `eclipse-temurin:25-jdk` and runs `./mvnw -B package -DskipTests`; stage two uses `eclipse-temurin:25-jre` and runs the jar. Check that both image tags exist. Add a `.dockerignore`.
8. `.github/workflows/ci.yml`: on push and pull request, set up Temurin JDK 25 and run `./mvnw -B verify`.
9. A short `README.md` skeleton: title, one line description, how to run (bash and PowerShell), how to test, Docker option. Leave "Docs" as a heading with "Coming soon." Follow the `ero-writing-style` skill.
10. Make sure `docs/` and `prompts/` are untouched except for anything this prompt says.

## Done when

* `./mvnw verify` passes.
* `./mvnw spring-boot:run` starts and http://localhost:8080 shows the placeholder page. Stop the app after checking.
* `docker build -t how-rare .` works, and `docker run --rm -p 8080:8080 how-rare` serves the page. Stop the container after checking.
* `git status` shows no `data/`, `target/`, or `tools/` files.
* The step report lists the exact Spring Boot version used.

## Stop

Print the step report and follow the commit protocol in `CLAUDE.md`.
