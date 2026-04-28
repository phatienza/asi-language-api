package com.asi.api.asi_language_api.model;

import jakarta.persistence.*;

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
    private String exampleTranslation;
    private String notes;

    public Word() {}

    public Word(String asiWord, String translation, String category,
                String audioUrl, String exampleSentence,
                String exampleTranslation, String notes) {
        this.asiWord = asiWord;
        this.translation = translation;
        this.category = category;
        this.audioUrl = audioUrl;
        this.exampleSentence = exampleSentence;
        this.exampleTranslation = exampleTranslation;
        this.notes = notes;
    }

    public Long getId() { return id; }

    public String getAsiWord() { return asiWord; }
    public void setAsiWord(String asiWord) { this.asiWord = asiWord; }

    public String getTranslation() { return translation; }
    public void setTranslation(String translation) { this.translation = translation; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }

    public String getExampleSentence() { return exampleSentence; }
    public void setExampleSentence(String exampleSentence) { this.exampleSentence = exampleSentence; }

    public String getExampleTranslation() { return exampleTranslation; }
    public void setExampleTranslation(String exampleTranslation) { this.exampleTranslation = exampleTranslation; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
