# Asi Language API

An open-source REST API serving vocabulary and lessons for **Asi** (Bantoanon), a Philippine regional language spoken in Romblon province. Built to help preserve and teach the language for future generations.

---

## Quick Start

**Prerequisites:** Java 21+, Maven (or use the included `./mvnw` wrapper)

```bash
git clone https://github.com/phatienza/asi-language-api.git
cd asi-language-api
./mvnw spring-boot:run
```

The API is live at `http://localhost:8080`  
Swagger UI is at `http://localhost:8080/swagger-ui.html`

---

## API Endpoints

| Method | Endpoint                    | Description                        |
|--------|-----------------------------|------------------------------------|
| GET    | `/api/v1/words`             | List all words (paginated)         |
| GET    | `/api/v1/words/{id}`        | Get a single word                  |
| GET    | `/api/v1/words?q=`          | Search by Asi word or translation  |
| GET    | `/api/v1/words?category=`   | Filter words by category           |
| GET    | `/api/v1/categories`        | List all categories                |
| GET    | `/api/v1/lessons`           | List all lessons                   |
| GET    | `/api/v1/lessons/{id}`      | Get a lesson with its words        |
| GET    | `/api/v1/health`            | Health check                       |

### Example requests

```bash
# Get all words (page 0, 20 per page)
curl "http://localhost:8080/api/v1/words"

# Search
curl "http://localhost:8080/api/v1/words?q=nanay"

# Filter by category
curl "http://localhost:8080/api/v1/words?category=greetings"

# Get a single word
curl "http://localhost:8080/api/v1/words/1"
```

### Example response — single word

```json
{
  "id": 1,
  "asiWord": "akó",
  "translation": "I/me",
  "category": "pronouns",
  "audioUrl": null,
  "exampleSentence": "Akò ingtaw-an sidá it regalo.",
  "exampleTranslation": "I gave her a gift.",
  "notes": "Nominative case. Source: Bantoanon Grammar Essentials 1985-1989 p.1"
}
```

---

## Word Categories

| Category       | Description                     |
|----------------|---------------------------------|
| `greetings`    | Hello, goodbye, thank you       |
| `family`       | Mother, father, siblings        |
| `pronouns`     | I, you, we, they                |
| `numbers`      | 1–20 and counting words         |
| `food`         | Common dishes and ingredients   |
| `nature`       | Trees, water, land, animals     |
| `body`         | Head, hand, eyes                |
| `time`         | Today, yesterday, morning       |
| `verbs`        | Eat, go, come, speak, love      |

---

## Data Sources
Vocabulary data compiled from:
- Bantoanon Grammar Essentials (1985-1989)
  Gail Hendrickson and Heather J. Kilgour
  SIL International
- Native speaker knowledge (Odionganon dialect)
- Community contributors

---

## Running Tests

```bash
./mvnw test
```

---

## Tech Stack

- Java 21 / Spring Boot 4
- Spring Data JPA + H2 (dev) / PostgreSQL (prod)
- SpringDoc OpenAPI (Swagger UI)
- Deployed on Railway.app

---

## Contributing

See [CONTRIBUTING.MD](CONTRIBUTING.MD) — vocabulary contributions from native Asi speakers are especially welcome.

---

## License

MIT — see [LICENSE](LICENSE)
