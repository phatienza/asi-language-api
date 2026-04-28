# Skill: Language Data Management
> Load this skill when working with vocabulary, word lists, seed data, or CSV imports.

## Overview
This skill covers how to add, update, and manage Asi language word data in this project.
All vocabulary lives in `src/main/resources/data/words.csv` and is loaded at startup.

---

## Word Data Format (CSV)
```
asi_word,translation,category,example_sentence,notes
Mbote,Hello,greetings,Mbote na yo (Hello to you),Common greeting
Matondo,Thank you,greetings,Matondo mingi (Thank you very much),
Mama,Mother,family,Mama na ngai (My mother),
```

**Required fields:** `asi_word`, `translation`, `category`
**Optional fields:** `example_sentence`, `notes`, `audio_url`

---

## Adding New Words
1. Open `src/main/resources/data/words.csv`
2. Add rows in the correct CSV format — do not change column headers
3. Assign to an existing category (see category list in MVP.md) or create a new one
4. Run `./mvnw spring-boot:run` and verify via `GET /api/v1/words`

## Adding a New Category
1. Add words with the new `category` value in CSV
2. Update the category enum in `Word.java` if categories are enumerated
3. Document the new category in `docs/MVP.md` under Word Categories

---

## CSV Loader Implementation
The CSV is loaded via a `DataLoader` component bean:
```java
@Component
public class DataLoader implements ApplicationRunner {
    // Reads words.csv and persists via WordRepository on startup
    // Only runs if the words table is empty (idempotent)
}
```
> See @src/main/java/com/asi/api/config/DataLoader.java

---

## Tips for Recording Audio
- Record each word in a quiet room
- File format: MP3 or OGG, 64kbps minimum
- Filename convention: `asi_{word_id}_{asi_word}.mp3` e.g. `asi_001_mbote.mp3`
- Upload to Supabase Storage or Cloudinary and paste the public URL into `audio_url` column
- Test audio URL is publicly accessible before committing

---

## Language Notes for Asi
- Asi is a tonal language — document tone marks where possible in the `notes` column
- Example sentences should be short (under 10 words)
- When in doubt about spelling, prefer the phonetic spelling used by elder speakers
- DO NOT auto-translate using machine translation — Asi must be human-verified

## Part of Speech tags used in Asi dictionary
- noun (ngaran)
- verb (polong)
- adjective (panhulag)
- adverb (panulin)
- interjection (pabatyag)
- conjunction (panugkay)

## Definition writing rules
- Write definitions in plain English
- One concept per definition
- If a word has multiple meanings, create multiple
  Definition records — do NOT combine with "or"
- Always note which dialect a usage belongs to

## Dialect tagging
Always tag examples and pronunciations with dialect:
- bantoanon   ← original Banton dialect
- odionganon  ← your dialect ✅
- sibalenhon
- simaranhon
- calatravanhon
