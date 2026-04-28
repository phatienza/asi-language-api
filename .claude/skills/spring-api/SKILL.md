# Skill: Spring Boot API Development
> Load this skill when adding new endpoints, services, or repositories.

## Layered Architecture Pattern
Always follow this order when building a new feature:
```
Model (Entity) → Repository → Service → DTO → Controller → Test
```

---

## Entity Template
```java
@Entity
@Table(name = "words")
public class Word {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String asiWord;

    @Column(nullable = false)
    private String translation;

    private String category;
    private String audioUrl;
    private String exampleSentence;

    // Constructor injection, getters, setters
}
```

---

## Repository Template
```java
public interface WordRepository extends JpaRepository<Word, Long> {
    Page<Word> findByCategory(String category, Pageable pageable);
    Page<Word> findByAsiWordContainingIgnoreCaseOrTranslationContainingIgnoreCase(
        String asiWord, String translation, Pageable pageable);
}
```

---

## Service Template (constructor injection — NOT @Autowired on fields)
```java
@Service
public class WordService {
    private final WordRepository wordRepository;

    public WordService(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }

    @Transactional(readOnly = true)
    public Page<WordDTO> searchWords(String query, Pageable pageable) {
        return wordRepository
            .findByAsiWordContainingIgnoreCaseOrTranslationContainingIgnoreCase(
                query, query, pageable)
            .map(WordDTO::from);
    }
}
```

---

## Controller Template
```java
@RestController
@RequestMapping("/api/v1/words")
@Tag(name = "Words", description = "Asi vocabulary endpoints")
public class WordController {
    private final WordService wordService;

    public WordController(WordService wordService) {
        this.wordService = wordService;
    }

    @GetMapping
    public Page<WordDTO> getWords(
        @RequestParam(required = false) String q,
        @RequestParam(required = false) String category,
        Pageable pageable) {
        if (q != null) return wordService.searchWords(q, pageable);
        if (category != null) return wordService.getByCategory(category, pageable);
        return wordService.getAll(pageable);
    }
}
```

---

## DTO Template (NEVER return raw entities from controllers)
```java
public record WordDTO(
    Long id,
    String asiWord,
    String translation,
    String category,
    String audioUrl,
    String exampleSentence
) {
    public static WordDTO from(Word word) {
        return new WordDTO(
            word.getId(), word.getAsiWord(), word.getTranslation(),
            word.getCategory(), word.getAudioUrl(), word.getExampleSentence()
        );
    }
}
```

---

## Test Template
```java
@SpringBootTest
@AutoConfigureMockMvc
class WordControllerTest {

    @Autowired MockMvc mockMvc;

    @Test
    void getWords_returnsPagedResults() throws Exception {
        mockMvc.perform(get("/api/v1/words")
            .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray());
    }
}
```

---

## Test Patterns

### Unit Test (Service layer)
Use @ExtendWith(MockitoExtension.class)
Mock the repository with @Mock
Inject into service with @InjectMocks

### Repository Test (Database layer)
Use @DataJpaTest
H2 spins up automatically — no extra config needed
Save test data in @BeforeEach

### Controller Test (API layer)
Use @SpringBootTest + @AutoConfigureMockMvc
Use MockMvc to simulate HTTP requests
Assert status codes AND response body

### Rules
- One test class per production class
- Minimum 3 test cases per method:
  happy path, empty result, invalid input
- Use descriptive test names:
  shouldReturnWordsByCategory() ✅
  test1() ❌

---

## Error Handling
Use a global `@RestControllerAdvice` for consistent errors:
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<?> handleNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(404)
            .body(Map.of("error", ex.getMessage(), "status", 404));
    }
}
```

---

## Checklist Before Completing Any Endpoint
- [ ] DTO created and used (no raw entity in response)
- [ ] Constructor injection used (no `@Autowired` on fields)
- [ ] Pagination applied to list endpoints
- [ ] `@Transactional` on service write methods
- [ ] Unit test written for service layer
- [ ] Integration test written for controller
- [ ] Swagger `@Tag` + `@Operation` added to controller
- [ ] `./mvnw test` passes
