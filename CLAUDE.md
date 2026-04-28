# Asi Language API — Claude Code Context

## Project Overview
This is an open-source REST API for the **Asi language**, a local mother tongue being preserved
for future generations. The project includes a Spring Boot Java API, a language data layer,
and eventually a mobile/web language learning app frontend.

> See @docs/MVP.md for the current build plan and phases.
> See @docs/ARCHITECTURE.md for system design decisions.

---

## Tech Stack
- **Language:** Java 21+
- **Framework:** Spring Boot 3.x (Maven)
- **Database:** PostgreSQL (prod) / H2 (dev/test)
- **Config:** Profile-specific properties files (not YAML)
  - `application.properties` — shared defaults
  - `application-dev.properties` — H2, verbose logging
  - `application-prod.properties` — PostgreSQL, env vars
  - `application-test.properties` — isolated test H2
- **ORM:** Spring Data JPA / Hibernate
- **Docs:** SpringDoc OpenAPI (Swagger UI at `/swagger-ui.html`)
- **Testing:** JUnit 5 + Mockito
- **Deploy target:** Railway.app or Render.com

---

## Project Structure
```
asi-language-api/
├── CLAUDE.md
├── docs/
│   ├── MVP.md
│   └── ARCHITECTURE.md
├── src/main/java/com/asi/api/asi_langauge_api
│   ├── controller/       ← REST endpoints
│   ├── service/          ← Business logic
│   ├── repository/       ← JPA repositories
│   ├── model/            ← JPA entities
│   ├── dto/              ← Request/Response DTOs
│   └── AsiLangaugeApiApplication.java
├── src/main/resources/
│   ├── application.properties          ← shared defaults + active profile
│   ├── application-dev.properties      ← H2, debug logging, h2-console
│   ├── application-prod.properties     ← PostgreSQL, env vars, no console
│   ├── application-test.properties     ← isolated test DB
│   └── data/
│       └── words.csv
├── src/test/
└── pom.xml
```

---

## Core Domain Models

### Word
The primary entity. Always include: `asiWord`, `translation`, `category`, `audioUrl`, `exampleSentence`.

### Lesson
Groups words by theme (e.g., greetings, family, numbers). Has `title`, `description`, `difficulty` (BEGINNER/INTERMEDIATE/ADVANCED).

### Quiz
References a `Lesson`. Contains a list of `QuizQuestion` with `correctAnswer` + `options[]`.

### Definition
A word can have multiple definitions.
Fields: id, wordId, partOfSpeech, definitionText, 
        usageNote, order

### Example
Real usage sentences for a word.
Fields: id, wordId, asiSentence, englishTranslation, 
        source (who said it), dialect

### Pronunciation
Fields: id, wordId, phoneticSpelling, toneMarks, 
        audioUrl, dialect

### RelatedWord
Fields: id, wordId, relatedWordId, relationshipType 
        (SYNONYM/ANTONYM/ROOT/DERIVED)
---

## API Conventions
- Base path: `/api/v1/`
- Responses: always JSON
- Errors: use `{ "error": "message", "status": 400 }` format
- Pagination: use `?page=0&size=20` on list endpoints
- Use DTOs (not raw entities) in controller responses — NEVER expose JPA entities directly
- Dictionary search returns full word object including
  definitions, examples and pronunciation in one response
- Browse endpoint supports ?letter=A and ?page=0&size=20
- Definition order matters — order field controls display
---

## Workflow Rules
- Run `./mvnw test` before marking any task complete
- Run `./mvnw spring-boot:run` to verify the server starts
- For new endpoints: controller → service → repository → test (in that order)
- Check Swagger UI at `http://localhost:8080/swagger-ui.html` after adding endpoints
- Use `@Transactional` on service methods that write to DB
- Prefer `Optional<T>` returns from repositories — never return null

---

## Profile Rules
- ALWAYS use `application-dev.properties` for local development
- NEVER hardcode credentials — use `${ENV_VAR}` in prod properties
- NEVER set `spring.jpa.hibernate.ddl-auto=create-drop` in prod
- `spring.h2.console.enabled` must be `false` in prod
- Active profile is set in `application.properties`:
  `spring.profiles.active=dev`
- In tests use `@ActiveProfiles("test")` annotation

---

## DataLoader Rules
- DataLoader is annotated `@Profile("dev")` — runs in dev only
- In prod, data is managed by Flyway migrations
- Never seed data in prod via DataLoader

---

## Testing Rules
- After creating any service, repository or controller
  ALWAYS create a corresponding test file
- Follow this test file naming convention:
  WordService.java → WordServiceTest.java
  WordRepository.java → WordRepositoryTest.java
  WordController.java → WordControllerTest.java
- Test file location mirrors the main source:
  src/main/java/com/asi/api/service/WordService.java
  src/test/java/com/asi/api/service/WordServiceTest.java
- Run ./mvnw test before marking any task complete
- Never skip tests — even for simple methods

---

## Deployment
- Platform: Railway.app
- CI: GitHub Actions (.github/workflows/deploy.yml)
- Every push to main → GitHub Actions runs tests
- Tests pass → Railway auto-deploys
- Never deploy directly — always push to GitHub
- Environment variables set in Railway dashboard

---

## Git Conventions
- Branch naming: `feature/word-search`, `fix/audio-url-null`, `chore/add-openapi`
- Commit per file — do NOT bundle multiple file changes into a single commit
- PR description must include: what changed, how to test it

---

## What Claude Gets Wrong Here (Fix These)
- Do NOT expose JPA `@Entity` classes directly from controllers — always use DTOs
- Do NOT use `@Autowired` on fields — use constructor injection instead
- Do NOT seed data by hardcoding in Java — use `data.sql` or `words.csv` loader
- Do NOT skip pagination on list endpoints — the word list will grow large
- Do NOT flatten definitions into the Word entity —
  keep them as a separate table with a foreign key
- Do NOT return all related words in every word response
  by default — use a dedicated endpoint or ?include=related
  - Do NOT use application.yml — this project uses .properties files
- Do NOT create a single application.properties for everything —
  always split into dev/prod/test profile files
- Do NOT hardcode database URLs or passwords — always use ${ENV_VAR}
- Do NOT enable h2-console in prod properties
- Do NOT set ddl-auto=create-drop in prod — use none
