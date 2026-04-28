package com.asi.api.asi_language_api.service;

import com.asi.api.asi_language_api.dto.LessonDTO;
import com.asi.api.asi_language_api.model.Lesson;
import com.asi.api.asi_language_api.repository.LessonRepository;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LessonServiceTest {

    @Mock
    private LessonRepository lessonRepository;

    @InjectMocks
    private LessonService lessonService;

    private Lesson sampleLesson;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        sampleLesson = new Lesson("Greetings", "Basic Asi greetings", "BEGINNER");
        pageable = PageRequest.of(0, 20);
    }

    // --- getAll ---

    @Test
    void getAll_returnsMappedPage() {
        when(lessonRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(sampleLesson)));

        Page<LessonDTO> result = lessonService.getAll(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).title()).isEqualTo("Greetings");
        assertThat(result.getContent().get(0).difficulty()).isEqualTo("BEGINNER");
        assertThat(result.getContent().get(0).words()).isEmpty();
    }

    @Test
    void getAll_emptyRepository_returnsEmptyPage() {
        when(lessonRepository.findAll(pageable)).thenReturn(Page.empty());

        Page<LessonDTO> result = lessonService.getAll(pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    // --- getById ---

    @Test
    void getById_found_returnsMappedDTO() {
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(sampleLesson));

        LessonDTO result = lessonService.getById(1L);

        assertThat(result.title()).isEqualTo("Greetings");
        assertThat(result.description()).isEqualTo("Basic Asi greetings");
        assertThat(result.difficulty()).isEqualTo("BEGINNER");
        assertThat(result.words()).isEmpty();
    }

    @Test
    void getById_notFound_throwsEntityNotFoundException() {
        when(lessonRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> lessonService.getById(99L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }
}
