package com.asi.api.asi_language_api.repository;

import com.asi.api.asi_language_api.model.Word;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface WordRepository extends JpaRepository<Word, Long> {

    Page<Word> findByCategory(String category, Pageable pageable);

    Page<Word> findByAsiWordContainingIgnoreCaseOrTranslationContainingIgnoreCase(
            String asiWord, String translation, Pageable pageable);

    @Query("SELECT DISTINCT w.category FROM Word w WHERE w.category IS NOT NULL ORDER BY w.category")
    List<String> findAllCategories();
}
