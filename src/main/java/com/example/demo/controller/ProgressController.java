package com.example.demo.controller;

import com.example.demo.service.UserVocabProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final UserVocabProgressService progressService;

    // API test update đúng/sai
    @PostMapping("/update")
    public String updateProgress(
            @RequestParam Long userId,
            @RequestParam Long vocabId,
            @RequestParam boolean isCorrect
    ) {
        progressService.updateProgress(userId, vocabId, isCorrect);
        return "Update thành công!";
    }
}