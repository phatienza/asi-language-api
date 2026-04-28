package com.asi.api.asi_language_api.config;

import com.asi.api.asi_language_api.model.Word;
import com.asi.api.asi_language_api.repository.WordRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

@Profile("dev")
@Component
public class DataLoader implements ApplicationRunner {

    private final WordRepository wordRepository;

    public DataLoader(WordRepository wordRepository) {
        this.wordRepository = wordRepository;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (wordRepository.count() > 0) return;

        ClassPathResource resource = new ClassPathResource("data/words.csv");
        List<Word> words = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            reader.readLine(); // skip header: asi_word,translation,category,example_sentence,example_translation,notes
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = parseCsvLine(line);
                if (parts.length >= 3) {
                    words.add(new Word(
                            parts[0].trim(),
                            parts[1].trim(),
                            parts[2].trim(),
                            null,               // audioUrl — set via upload (Phase 2)
                            field(parts, 3),    // exampleSentence
                            field(parts, 4),    // exampleTranslation
                            field(parts, 5)     // notes
                    ));
                }
            }
        }

        wordRepository.saveAll(words);
    }

    private String field(String[] parts, int index) {
        return parts.length > index && !parts[index].isBlank() ? parts[index].trim() : null;
    }

    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields.toArray(new String[0]);
    }
}
