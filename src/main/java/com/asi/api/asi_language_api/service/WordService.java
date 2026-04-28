package com.asi.api.asi_language_api.service;

import com.asi.api.asi_language_api.dto.WordDTO;
import com.asi.api.asi_language_api.model.Word;
import com.asi.api.asi_language_api.repository.WordRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WordService {

    private final WordRepository wordRepository;

    public WordService(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }

    @Transactional(readOnly = true)
    public Page<WordDTO> getAll(Pageable pageable) {
        return wordRepository.findAll(pageable).map(WordDTO::from);
    }

    @Transactional(readOnly = true)
    public WordDTO getById(Long id) {
        Word word = wordRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Word not found with id: " + id));
        return WordDTO.from(word);
    }

    @Transactional(readOnly = true)
    public Page<WordDTO> search(String q, Pageable pageable) {
        return wordRepository
                .findByAsiWordContainingIgnoreCaseOrTranslationContainingIgnoreCase(q, q, pageable)
                .map(WordDTO::from);
    }

    @Transactional(readOnly = true)
    public Page<WordDTO> getByCategory(String category, Pageable pageable) {
        return wordRepository.findByCategory(category, pageable).map(WordDTO::from);
    }

    @Transactional(readOnly = true)
    public List<String> getCategories() {
        return wordRepository.findAllCategories();
    }
}
