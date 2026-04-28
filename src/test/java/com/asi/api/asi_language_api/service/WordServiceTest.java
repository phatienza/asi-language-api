package com.asi.api.asi_language_api.service;

import com.asi.api.asi_language_api.dto.WordDTO;
import com.asi.api.asi_language_api.model.Word;
import com.asi.api.asi_language_api.repository.WordRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WordServiceTest {

    @Mock
    private WordRepository wordRepository;

    @InjectMocks
    private WordService wordService;

    private Word sampleWord;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        sampleWord = new Word(
                "akó", "I/me", "pronouns", null,
                "Akò ingtaw-an sidá it regalo.",
                "I gave her a gift.",
                "Nominative case. Source: Bantoanon Grammar Essentials 1985-1989 p.1");
        pageable = PageRequest.of(0, 20);
    }

    // --- getAll ---

    @Test
    void getAll_returnsMappedPage() {
        when(wordRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(sampleWord)));

        Page<WordDTO> result = wordService.getAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).asiWord()).isEqualTo("akó");
        assertThat(result.getContent().get(0).translation()).isEqualTo("I/me");
    }

    @Test
    void getAll_emptyRepository_returnsEmptyPage() {
        when(wordRepository.findAll(pageable)).thenReturn(Page.empty());

        Page<WordDTO> result = wordService.getAll(pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    // --- getById ---

    @Test
    void getById_found_returnsMappedDTO() {
        when(wordRepository.findById(1L)).thenReturn(Optional.of(sampleWord));

        WordDTO result = wordService.getById(1L);

        assertThat(result.asiWord()).isEqualTo("akó");
        assertThat(result.category()).isEqualTo("pronouns");
        assertThat(result.exampleSentence()).isEqualTo("Akò ingtaw-an sidá it regalo.");
        assertThat(result.exampleTranslation()).isEqualTo("I gave her a gift.");
    }

    @Test
    void getById_notFound_throwsEntityNotFoundException() {
        when(wordRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> wordService.getById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }

    // --- search ---

    @Test
    void search_matchingQuery_returnsMappedPage() {
        when(wordRepository.findByAsiWordContainingIgnoreCaseOrTranslationContainingIgnoreCase(
                "akó", "akó", pageable))
                .thenReturn(new PageImpl<>(List.of(sampleWord)));

        Page<WordDTO> result = wordService.search("akó", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).asiWord()).isEqualTo("akó");
    }

    @Test
    void search_noMatches_returnsEmptyPage() {
        when(wordRepository.findByAsiWordContainingIgnoreCaseOrTranslationContainingIgnoreCase(
                "xyz", "xyz", pageable))
                .thenReturn(Page.empty());

        Page<WordDTO> result = wordService.search("xyz", pageable);

        assertThat(result.getContent()).isEmpty();
    }

    // --- getByCategory ---

    @Test
    void getByCategory_matchingCategory_returnsMappedPage() {
        when(wordRepository.findByCategory("pronouns", pageable))
                .thenReturn(new PageImpl<>(List.of(sampleWord)));

        Page<WordDTO> result = wordService.getByCategory("pronouns", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).category()).isEqualTo("pronouns");
    }

    @Test
    void getByCategory_noMatches_returnsEmptyPage() {
        when(wordRepository.findByCategory("unknown", pageable)).thenReturn(Page.empty());

        Page<WordDTO> result = wordService.getByCategory("unknown", pageable);

        assertThat(result.getContent()).isEmpty();
    }

    // --- getCategories ---

    @Test
    void getCategories_returnsSortedList() {
        when(wordRepository.findAllCategories())
                .thenReturn(List.of("family", "greetings", "pronouns", "time", "verbs"));

        List<String> result = wordService.getCategories();

        assertThat(result).containsExactly("family", "greetings", "pronouns", "time", "verbs");
    }

    @Test
    void getCategories_emptyRepository_returnsEmptyList() {
        when(wordRepository.findAllCategories()).thenReturn(Collections.emptyList());

        List<String> result = wordService.getCategories();

        assertThat(result).isEmpty();
    }
}
