package com.example.demo.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.response.VocabularyResponseDTO;
import com.example.demo.service.ReviewService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/review")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/smart")
    public List<VocabularyResponseDTO> getSmartReview(@RequestParam Long userId, @RequestParam(defaultValue = "20") int limit) {
        return reviewService.getSmartReview(userId, limit);
    }

    @GetMapping("/smart-debug")
    public List<Map<String, Object>> getSmartReviewDebug(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "20") int limit) {

        return reviewService.getSmartReviewDebug(userId, limit);
}
}
