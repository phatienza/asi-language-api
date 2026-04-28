package com.asi.api.asi_language_api;

import com.asi.api.asi_language_api.model.Word;
import com.asi.api.asi_language_api.repository.WordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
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
class WordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WordRepository wordRepository;

    private Long akoId;

    @BeforeEach
    void setUp() {
        wordRepository.deleteAll();
        Word ako = wordRepository.save(new Word(
                "akó", "I/me", "pronouns", null,
                "Akò ingtaw-an sidá it regalo.",
                "I gave her a gift.",
                "Nominative case. Source: BGE p.1"));
        akoId = ako.getId();
        wordRepository.save(new Word(
                "nanay", "mother", "family", null,
                "Ingtaw-an ni Nanay kag anak it batag.",
                "Mother gave the child a banana.",
                "Source: BGE p.179"));
    }

    @Test
    void getWords_returnsPagedResults() throws Exception {
        mockMvc.perform(get("/api/v1/words")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void getWord_byId_returnsAko() throws Exception {
        mockMvc.perform(get("/api/v1/words/" + akoId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.asiWord").value("akó"))
                .andExpect(jsonPath("$.translation").value("I/me"))
                .andExpect(jsonPath("$.category").value("pronouns"))
                .andExpect(jsonPath("$.exampleSentence").value("Akò ingtaw-an sidá it regalo."))
                .andExpect(jsonPath("$.exampleTranslation").value("I gave her a gift."))
                .andExpect(jsonPath("$.notes").exists());
    }

    @Test
    void getWord_unknownId_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/words/99999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchWords_returnsMatchingWords() throws Exception {
        mockMvc.perform(get("/api/v1/words?q=nanay")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].asiWord").value("nanay"));
    }

    @Test
    void filterByCategory_returnsFilteredWords() throws Exception {
        mockMvc.perform(get("/api/v1/words?category=pronouns")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].category").value("pronouns"));
    }
}
