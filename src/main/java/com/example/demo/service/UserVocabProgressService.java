package com.example.demo.service;

public interface UserVocabProgressService {
    void updateProgress(Long userId, Long vocabId, boolean is_correct);
}
