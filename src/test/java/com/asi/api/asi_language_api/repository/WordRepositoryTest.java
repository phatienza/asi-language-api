package com.asi.api.asi_language_api.repository;

import com.asi.api.asi_language_api.model.Word;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class WordRepositoryTest {

    @Autowired
    private WordRepository wordRepository;

    @BeforeEach
    void setUp() {
        wordRepository.save(new Word(
                "akó", "I/me", "pronouns", null,
                "Akò ingtaw-an sidá it regalo.",
                "I gave her a gift.",
                "Nominative case. Source: Bantoanon Grammar Essentials 1985-1989 p.1"));
        wordRepository.save(new Word(
                "kumustá", "how are you", "greetings", null,
                "Kumusta ka imo nanay?",
                "How is your mother?",
                "Standard greeting. Source: BGE p.235"));
        wordRepository.save(new Word(
                "nanay", "mother", "family", null,
                "Ingtaw-an ni Nanay kag anak it batag.",
                "Mother gave the child a banana.",
                "Source: BGE p.179"));
        wordRepository.save(new Word(
                "tatay", "father", "family", null,
                null, null,
                "Source: BGE"));
        wordRepository.save(new Word(
                "usa", "one", "numbers", null,
                "Usa=usa=hon nato it basa kag libro.",
                "We will read the books one at a time.",
                "Source: BGE p.151"));
    }

    // --- findByCategory ---

    @Test
    void findByCategory_returnsOnlyMatchingWords() {
        Page<Word> result = wordRepository.findByCategory("family", PageRequest.of(0, 20));

        assertThat(result.getContent())
                .extracting(Word::getAsiWord)
                .containsExactlyInAnyOrder("nanay", "tatay")
                .doesNotContain("akó");
    }

    @Test
    void findByCategory_noMatchingCategory_returnsEmptyPage() {
        Page<Word> result = wordRepository.findByCategory("nonexistent", PageRequest.of(0, 20));

        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void findByCategory_pagination_limitsResults() {
        Page<Word> result = wordRepository.findByCategory("family", PageRequest.of(0, 1));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    // --- search ---

    @Test
    void search_matchesAsiWordCaseInsensitive() {
        Page<Word> result = wordRepository
                .findByAsiWordContainingIgnoreCaseOrTranslationContainingIgnoreCase(
                        "nanay", "nanay", PageRequest.of(0, 20));

        assertThat(result.getContent())
                .extracting(Word::getAsiWord)
                .contains("nanay");
    }

    @Test
    void search_matchesTranslationCaseInsensitive() {
        Page<Word> result = wordRepository
                .findByAsiWordContainingIgnoreCaseOrTranslationContainingIgnoreCase(
                        "MOTHER", "MOTHER", PageRequest.of(0, 20));

        assertThat(result.getContent())
                .extracting(Word::getAsiWord)
                .contains("nanay");
    }

    @Test
    void search_noMatches_returnsEmptyPage() {
        Page<Word> result = wordRepository
                .findByAsiWordContainingIgnoreCaseOrTranslationContainingIgnoreCase(
                        "zzznomatch", "zzznomatch", PageRequest.of(0, 20));

        assertThat(result.getContent()).isEmpty();
    }

    // --- findAllCategories ---

    @Test
    void findAllCategories_returnsDistinctSortedCategories() {
        List<String> categories = wordRepository.findAllCategories();

        assertThat(categories).doesNotHaveDuplicates();
        assertThat(categories).isSorted();
        assertThat(categories).containsExactly("family", "greetings", "numbers", "pronouns");
    }

    @Test
    void findAllCategories_afterDeleteAll_returnsEmptyList() {
        wordRepository.deleteAll();

        List<String> categories = wordRepository.findAllCategories();

        assertThat(categories).isEmpty();
    }

    // --- save / findById ---

    @Test
    void save_andFindById_roundtrip() {
        Word saved = wordRepository.save(new Word(
                "ragat", "sea/ocean", "nature", null,
                "Nagrarangoy kag mga anak sa ragat.",
                "The children are swimming in the sea.",
                "Source: BGE p.173"));

        assertThat(saved.getId()).isNotNull();
        assertThat(wordRepository.findById(saved.getId()))
                .isPresent()
                .get()
                .extracting(Word::getAsiWord)
                .isEqualTo("ragat");
    }
}
