package com.asi.api.asi_language_api.controller;

import com.asi.api.asi_language_api.model.Lesson;
import com.asi.api.asi_language_api.model.Word;
import com.asi.api.asi_language_api.repository.LessonRepository;
import com.asi.api.asi_language_api.repository.WordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LessonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private WordRepository wordRepository;

    private Long lessonId;

    @BeforeEach
    void setUp() {
        lessonRepository.deleteAll();
        wordRepository.deleteAll();

        Word word = wordRepository.save(new Word(
                "kumustá", "how are you", "greetings", null,
                "Kumusta ka?", "How are you?", "Source: BGE p.235"));

        Lesson lesson = new Lesson("Greetings", "Basic Asi greetings", "BEGINNER");
        lesson.addWord(word);
        lessonId = lessonRepository.save(lesson).getId();
    }

    @Test
    void getLessons_returnsPagedResults() throws Exception {
        mockMvc.perform(get("/api/v1/lessons")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].title").value("Greetings"));
    }

    @Test
    void getLesson_byId_returnsLessonWithWords() throws Exception {
        mockMvc.perform(get("/api/v1/lessons/" + lessonId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Greetings"))
                .andExpect(jsonPath("$.description").value("Basic Asi greetings"))
                .andExpect(jsonPath("$.difficulty").value("BEGINNER"))
                .andExpect(jsonPath("$.words").isArray())
                .andExpect(jsonPath("$.words[0].asiWord").value("kumustá"));
    }

    @Test
    void getLesson_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/lessons/99999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}
