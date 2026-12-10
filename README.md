# How Rare?

A trivia game in the browser where you score more points for rare answers.

## How to run

You need Java 21 or newer. The Maven wrapper downloads Maven for you.

Bash:

```bash
./mvnw spring-boot:run
```

PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Then open http://localhost:8080.

## How to test

Bash:

```bash
./mvnw verify
```

PowerShell:

```powershell
.\mvnw.cmd verify
```

## Docker option

If you have Docker but no Java, build and run the image:

```bash
docker build -t how-rare .
docker run --rm -p 8080:8080 how-rare
```

Then open http://localhost:8080.

## Docs

Coming soon.
