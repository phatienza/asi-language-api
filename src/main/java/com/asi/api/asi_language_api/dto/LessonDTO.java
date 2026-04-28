package com.asi.api.asi_language_api.dto;

import com.asi.api.asi_language_api.model.Lesson;

import java.util.List;

public record LessonDTO(
        Long id,
        String title,
        String description,
        String difficulty,
        List<WordDTO> words
) {
    public static LessonDTO from(Lesson lesson) {
        return new LessonDTO(
                lesson.getId(),
                lesson.getTitle(),
                lesson.getDescription(),
                lesson.getDifficulty(),
                lesson.getWords().stream().map(WordDTO::from).toList()
        );
    }
}
