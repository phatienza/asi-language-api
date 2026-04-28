# Asi Language API — MVP Plan

## Goal
Ship a working, open-source REST API that serves Asi language vocabulary and lessons.
This is Phase 1. The app (mobile/web) comes in Phase 2.

---

## Phase 1 — Core API (MVP) ✅ Build This First

### Deliverables
- [ ] Spring Boot project scaffolded and running locally
- [ ] `Word` entity + CRUD endpoints
- [ ] `Lesson` entity + read endpoints
- [ ] Seed data: at least 100 Asi words with translations + categories
- [ ] Word search by keyword (`?q=`)
- [ ] Word filter by category (`?category=greetings`)
- [ ] Swagger UI live at `/swagger-ui.html`
- [ ] README with setup instructions + endpoint table
- [ ] MIT License added
- [ ] Profile-specific properties configured
      (dev / prod / test)
- [ ] Deployed to Railway or Render (public URL)
- [ ] GitHub repo public with CONTRIBUTING.md

### API Endpoints (Phase 1)
| Method | Endpoint                        | Description                  |
|--------|---------------------------------|------------------------------|
| GET    | `/api/v1/words`                 | List all words (paginated)   |
| GET    | `/api/v1/words/{id}`            | Get a single word            |
| GET    | `/api/v1/words/search?q=`       | Search by Asi or translation |
| GET    | `/api/v1/words?category=`       | Filter by category           |
| GET    | `/api/v1/categories`            | List all categories          |
| GET    | `/api/v1/lessons`               | List all lessons             |
| GET    | `/api/v1/lessons/{id}`          | Get lesson with its words    |
| GET    | `/api/v1/health`                | Health check                 |

### Word Categories (starter set)
- `greetings` — Hello, goodbye, thank you
- `family` — Mother, father, sibling, elder
- `numbers` — 1–20
- `food` — Common dishes, ingredients
- `nature` — Trees, water, land, animals
- `body` — Head, hand, eyes
- `time` — Today, yesterday, morning
- `verbs` — Eat, go, come, speak, love

---

## Success Criteria for Phase 1
1. API is publicly accessible via URL
2. At least 100 words queryable via search
3. GitHub repo has stars from community members
4. Another developer can clone + run in under 5 minutes
5. Dev/prod/test profiles all working correctly
6. No credentials committed to git

---

## Phase 1.5 — Dictionary Layer

### Deliverables
- [ ] Definition entity + endpoints
- [ ] Example entity + endpoints  
- [ ] Pronunciation entity + endpoints
- [ ] RelatedWord entity (synonyms/antonyms)
- [ ] Full dictionary search endpoint
- [ ] Browse by letter endpoint (A-Z)
- [ ] Seed data: at least 3 definitions per word
- [ ] Part of speech tagging 
      (noun, verb, adjective, adverb)

### Dictionary Word Response (what /words/{id} returns)
{
  "id": 1,
  "asiWord": "Mbote",
  "translation": "Hello",
  "partOfSpeech": "interjection",
  "pronunciation": {
    "phonetic": "m-bo-te",
    "toneMarks": "Mbóte",
    "audioUrl": "..."
  },
  "definitions": [
    {
      "order": 1,
      "text": "A greeting used when meeting someone",
      "usageNote": "Used any time of day"
    }
  ],
  "examples": [
    {
      "asi": "Mbote na yo",
      "english": "Hello to you",
      "dialect": "Odionganon"
    }
  ],
  "relatedWords": ["Mbote mingi", "Boyei bolamu"]
}

## Phase 1.6 — Production Ready (Before First Deploy)

### Deliverables
- [ ] Add Flyway dependency to pom.xml
- [ ] Write V1__create_words_table.sql
- [ ] Write V2__create_lessons_table.sql
- [ ] Convert words.csv → V3__seed_asi_words.sql
- [ ] Switch application-prod.properties to PostgreSQL
- [ ] Add environment variables to Railway/Render:
      SPRING_PROFILES_ACTIVE=prod
      DATABASE_URL=...
      DB_USERNAME=...
      DB_PASSWORD=...
- [ ] Verify DataLoader is @Profile("dev") only
- [ ] Verify h2-console disabled in prod
- [ ] Verify ddl-auto=none in prod
- [ ] Smoke test all endpoints after deploy

### Flyway Migration File Structure
```
src/main/resources/
└── db/
    └── migration/
        ├── V1__create_words_table.sql
        ├── V2__create_lessons_table.sql
        ├── V3__create_dictionary_tables.sql
        └── V4__seed_asi_words.sql
```
 
### V1__create_words_table.sql
```sql
CREATE TABLE words (
    id               BIGSERIAL PRIMARY KEY,
    asi_word         VARCHAR(100)  NOT NULL,
    translation      VARCHAR(255)  NOT NULL,
    category         VARCHAR(50),
    audio_url        VARCHAR(500),
    example_sentence     TEXT,
    example_translation  TEXT,
    notes                TEXT
);
```
 
### V2__create_lessons_table.sql
```sql
CREATE TABLE lessons (
    id          BIGSERIAL PRIMARY KEY,
    title       VARCHAR(255) NOT NULL,
    description TEXT,
    difficulty  VARCHAR(20)
);
 
CREATE TABLE lesson_words (
    lesson_id BIGINT REFERENCES lessons(id),
    word_id   BIGINT REFERENCES words(id),
    PRIMARY KEY (lesson_id, word_id)
);
```
 
### V3__create_dictionary_tables.sql
```sql
CREATE TABLE definitions (
    id           BIGSERIAL PRIMARY KEY,
    word_id      BIGINT REFERENCES words(id),
    part_of_speech VARCHAR(30),
    definition_text TEXT NOT NULL,
    usage_note   TEXT,
    dialect      VARCHAR(30),
    sort_order   INT DEFAULT 1
);
 
CREATE TABLE examples (
    id                  BIGSERIAL PRIMARY KEY,
    word_id             BIGINT REFERENCES words(id),
    asi_sentence        TEXT NOT NULL,
    english_translation TEXT,
    source              VARCHAR(100),
    dialect             VARCHAR(30)
);
 
CREATE TABLE pronunciations (
    id            BIGSERIAL PRIMARY KEY,
    word_id       BIGINT REFERENCES words(id),
    phonetic      VARCHAR(255),
    tone_marks    VARCHAR(255),
    audio_url     VARCHAR(500),
    dialect       VARCHAR(30)
);
 
CREATE TABLE related_words (
    id                BIGSERIAL PRIMARY KEY,
    word_id           BIGINT REFERENCES words(id),
    related_word_id   BIGINT REFERENCES words(id),
    relationship_type VARCHAR(20)
    -- SYNONYM / ANTONYM / ROOT / DERIVED
);
```
 
### Flyway Naming Rules
```
V{number}__{description}.sql
✅  V1__create_words_table.sql
✅  V4__seed_asi_words.sql
❌  V1_create_words.sql        ← single underscore (won't work)
❌  v1__create_words.sql       ← lowercase v (won't work)
 
CRITICAL:
❌  NEVER edit a migration file after it has been deployed
✅  To fix a mistake → create a NEW migration file
    e.g. V5__fix_word_spelling.sql
```
 
### Pre-deploy Checklist
```
1. Add Flyway dependency to pom.xml
2. Write all migration files
3. Test locally: ./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
4. Verify no credentials in git (git status)
5. Push to GitHub
6. Set env vars in Railway/Render dashboard
7. Deploy → Flyway runs migrations automatically on startup
8. Test all endpoints on public URL
9. Check Swagger UI on public URL
```
 
### Success Criteria for Phase 1.6
1. PostgreSQL running on Railway/Render
2. Flyway migrations completed successfully on first deploy
3. All 177 words seeded via V4 migration
4. App restarts without losing any data
5. Swagger UI accessible on public URL
6. Zero credentials committed to git
7. `SPRING_PROFILES_ACTIVE=prod` set in hosting dashboard

---

## Phase 2 — Quiz & Audio (Post-MVP)
- [ ] `Quiz` entity + question generation endpoint
- [ ] `POST /api/v1/quiz/check` — validate a quiz answer
- [ ] Audio file upload (Cloudinary or Supabase Storage)
- [ ] `audioUrl` field served on Word responses
- [ ] Contributor submission endpoint (POST new word, pending review)

---

## Phase 3 — App Frontend
- [ ] React Native or Flutter mobile app
- [ ] Flashcard screen (uses `/words` API)
- [ ] Lesson screen (uses `/lessons` API)
- [ ] Quiz screen (uses `/quiz` API)
- [ ] Offline mode with local cache

---

## Phase 4 — Community & Preservation
- [ ] Web portal for community contributors to submit words
- [ ] Admin review queue for new submissions
- [ ] Export to standard linguistic formats (JSON-LD, CSV)
- [ ] Submit dataset to Endangered Languages Archive (ELAR)

---

## Out of Scope for MVP
- Authentication / user accounts
- Audio recording or playback
- Mobile app
- Admin dashboard
- Community word submissions
