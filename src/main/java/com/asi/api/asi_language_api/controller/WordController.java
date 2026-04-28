package com.asi.api.asi_language_api.controller;

import com.asi.api.asi_language_api.dto.WordDTO;
import com.asi.api.asi_language_api.service.WordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Words", description = "Asi vocabulary endpoints")
public class WordController {

    private final WordService wordService;

    public WordController(WordService wordService) {
        this.wordService = wordService;
    }

    @GetMapping("/words")
    @Operation(summary = "List all words, or filter by ?category= or search with ?q=")
    public Page<WordDTO> getWords(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @PageableDefault(size = 20) Pageable pageable) {
        if (q != null && !q.isBlank()) return wordService.search(q, pageable);
        if (category != null && !category.isBlank()) return wordService.getByCategory(category, pageable);
        return wordService.getAll(pageable);
    }

    @GetMapping("/words/{id}")
    @Operation(summary = "Get a single word by ID")
    public WordDTO getWord(@PathVariable Long id) {
        return wordService.getById(id);
    }

    @GetMapping("/categories")
    @Operation(summary = "List all word categories")
    public List<String> getCategories() {
        return wordService.getCategories();
    }
}
