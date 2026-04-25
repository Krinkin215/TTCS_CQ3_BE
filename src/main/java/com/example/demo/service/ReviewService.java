package com.example.demo.service;

import java.util.List;
import java.util.Map;

import com.example.demo.dto.response.VocabularyResponseDTO;

public interface ReviewService {
    List<VocabularyResponseDTO> getSmartReview(Long userId, int limit);
    List<Map<String, Object>> getSmartReviewDebug(Long userId, int limit);
}
