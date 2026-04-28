## Dictionary-specific patterns

### One-to-Many relationships
Word has many Definitions, Examples, Pronunciations:
- Use @OneToMany(mappedBy="word", cascade=ALL)
- Always fetch lazily — never eagerly load all
  definitions on a word list endpoint

### Dictionary search vs simple search
- Simple search (/words?q=) → matches asiWord only
- Dictionary search (/dictionary/search?q=) → matches
  asiWord + definitionText + exampleSentence

### Browse endpoint pattern
GET /api/v1/dictionary/browse?letter=A&page=0&size=20
- Filter: WHERE UPPER(asiWord) LIKE 'A%'
- Always paginate — never return full dictionary at once