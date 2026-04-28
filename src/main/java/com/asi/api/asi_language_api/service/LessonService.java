package com.asi.api.asi_language_api.service;

import com.asi.api.asi_language_api.dto.LessonDTO;
import com.asi.api.asi_language_api.repository.LessonRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;

    public LessonService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    @Transactional(readOnly = true)
    public Page<LessonDTO> getAll(Pageable pageable) {
        return lessonRepository.findAll(pageable).map(LessonDTO::from);
    }

    @Transactional(readOnly = true)
    public LessonDTO getById(Long id) {
        return lessonRepository.findById(id)
                .map(LessonDTO::from)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found with id: " + id));
    }
}
