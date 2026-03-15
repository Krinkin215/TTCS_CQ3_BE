package com.example.demo.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.request.LessonRequestDTO;
import com.example.demo.dto.response.LessonResponseDTO;
import com.example.demo.service.LessonService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {
    private final LessonService lessonService;

    @PostMapping
    public LessonResponseDTO createLesson(@RequestBody LessonRequestDTO request){
        return lessonService.createLesson(request);
    }

    @GetMapping
    public List<LessonResponseDTO> getAllLessons(){
        return lessonService.getAllLessons();
    }

    @GetMapping("/{id}")
    public LessonResponseDTO getLessonById(@PathVariable Long id){
        return lessonService.getLessonById(id);
    }

    @PutMapping("/{id}")
    public LessonResponseDTO updateLesson(@PathVariable Long id, @RequestBody LessonRequestDTO request){
        return lessonService.updateLesson(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteLesson(@PathVariable Long id){
        lessonService.deleteLesson(id);
    }
}
