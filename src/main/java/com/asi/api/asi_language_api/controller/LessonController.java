package com.asi.api.asi_language_api.controller;

import com.asi.api.asi_language_api.dto.LessonDTO;
import com.asi.api.asi_language_api.service.LessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Lessons", description = "Asi language lessons")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping("/lessons")
    @Operation(summary = "List all lessons")
    public Page<LessonDTO> getLessons(@PageableDefault(size = 20) Pageable pageable) {
        return lessonService.getAll(pageable);
    }

    @GetMapping("/lessons/{id}")
    @Operation(summary = "Get a lesson with its words")
    public LessonDTO getLesson(@PathVariable Long id) {
        return lessonService.getById(id);
    }
}
