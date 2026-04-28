package com.asi.api.asi_language_api.dto;

import com.asi.api.asi_language_api.model.Word;

public record WordDTO(
        Long id,
        String asiWord,
        String translation,
        String category,
        String audioUrl,
        String exampleSentence,
        String exampleTranslation,
        String notes
) {
    public static WordDTO from(Word word) {
        return new WordDTO(
                word.getId(),
                word.getAsiWord(),
                word.getTranslation(),
                word.getCategory(),
                word.getAudioUrl(),
                word.getExampleSentence(),
                word.getExampleTranslation(),
                word.getNotes()
        );
    }
}
