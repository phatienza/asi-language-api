# Contributing to the Asi Language API

Thank you for helping preserve the Asi language! 🙏

There are two ways to contribute: **adding vocabulary** (no coding needed) and **improving the code**.

---

## 🗣️ Contributing Vocabulary (No Coding Required)

The most valuable contribution is adding verified Asi words.

### How to add words
1. Open `src/main/resources/data/words.csv`
2. Add your word in this format:
   ```
   asi_word,translation,category,example_sentence,example_translation,notes
   YourWord,English meaning,category,Asi example sentence,English translation,Optional note
   ```
3. Categories: `greetings`, `family`, `pronouns`, `numbers`, `food`, `nature`, `body`, `time`, `verbs`, `animals`, `interrogatives`
4. Submit a Pull Request with the title: `vocab: add [X] words to [category]`

### Rules for vocabulary
- Words must be verified by a native or fluent Asi speaker
- Do NOT use machine translation (Google Translate, etc.)
- Include an example sentence where possible
- If you're unsure of spelling, add a note in the `notes` column

---

## 💻 Contributing Code

### Setup
```bash
# Prerequisites: Java 21+, Maven
git clone https://github.com/phatienza/asi-language-api.git
cd asi-language-api
./mvnw spring-boot:run
# API is live at http://localhost:8080
# Swagger UI at http://localhost:8080/swagger-ui.html
```

### Before submitting a PR
```bash
./mvnw test        # All tests must pass
./mvnw verify      # Full build check
```

### PR Guidelines
- One feature or fix per PR
- Write a test for new endpoints or services
- Update the README if you add new endpoints
- Keep commits small and focused

---

## 🐛 Reporting Issues

Use GitHub Issues. Include:
- What you tried to do
- What happened
- What you expected to happen
- Steps to reproduce

---

## 🌍 Community

This project is dedicated to the Asi-speaking community. 
All contributors agree to treat each other with respect.
Language corrections from native speakers always take priority over technical opinions.