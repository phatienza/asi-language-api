package com.asi.api.asi_language_api.repository;

import com.asi.api.asi_language_api.model.Lesson;
import com.asi.api.asi_language_api.model.Word;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
class LessonRepositoryTest {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private WordRepository wordRepository;

    @Test
    void save_andFindById_roundtrip() {
        Lesson saved = lessonRepository.save(new Lesson(
                "Greetings", "Basic Asi greetings", "BEGINNER"));

        assertThat(saved.getId()).isNotNull();
        assertThat(lessonRepository.findById(saved.getId()))
                .isPresent()
                .get()
                .extracting(Lesson::getTitle)
                .isEqualTo("Greetings");
    }

    @Test
    void findAll_returnsAllLessons() {
        lessonRepository.save(new Lesson("Greetings", "Basic greetings", "BEGINNER"));
        lessonRepository.save(new Lesson("Family", "Family vocabulary", "BEGINNER"));

        List<Lesson> all = lessonRepository.findAll();

        assertThat(all).hasSize(2);
        assertThat(all).extracting(Lesson::getTitle)
                .containsExactlyInAnyOrder("Greetings", "Family");
    }

    @Test
    void lessonWithWords_wordsAreReturned() {
        Word word = wordRepository.save(new Word(
                "kumustá", "how are you", "greetings", null,
                "Kumusta ka?", "How are you?", "Source: BGE p.235"));

        Lesson lesson = new Lesson("Greetings", "Basic Asi greetings", "BEGINNER");
        lesson.addWord(word);
        Lesson saved = lessonRepository.save(lesson);

        Lesson found = lessonRepository.findById(saved.getId()).orElseThrow();
        assertThat(found.getWords()).hasSize(1);
        assertThat(found.getWords().get(0).getAsiWord()).isEqualTo("kumustá");
    }
}
