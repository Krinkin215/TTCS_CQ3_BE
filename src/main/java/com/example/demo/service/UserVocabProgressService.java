package com.example.demo.service;

import com.example.demo.dto.response.LearnedVocabStatsResponseDTO;

public interface UserVocabProgressService {
    void updateProgress(Long userId, Long vocabId, boolean is_correct);

    LearnedVocabStatsResponseDTO getLearnedVocabStats(Long userId);
}
