package com.example.demo.service.impl;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;

import com.example.demo.entity.UserEntity;
import com.example.demo.entity.UserVocabProgressEntity;
import com.example.demo.entity.VocabularyEntity;
import com.example.demo.enums.VocabStatus;
import com.example.demo.respository.UserRepository;
import com.example.demo.respository.UserVocabProgressRepository;
import com.example.demo.respository.VocabularyRepository;
import com.example.demo.service.UserVocabProgressService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserVocabProgressServiceImpl implements UserVocabProgressService {
    private final UserVocabProgressRepository progressRepository;
    private final UserRepository userRepository;
    private final VocabularyRepository vocabRepository;

    @Override
    @Transactional
    public void updateProgress(Long userId, Long vocabId, boolean isCorrect){
        UserEntity user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        VocabularyEntity vocab = vocabRepository.findById(vocabId)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy vocab"));

        UserVocabProgressEntity last = progressRepository.findTopByUserAndVocabOrderByCreatedAtDesc(user, vocab);

        int correctCount = 0;
        int incorrectCount = 0;
        int daysSinceLastLearn = 0;


        if (last != null){
            correctCount = last.getCorrectCount();
            incorrectCount = last.getIncorrectCount();
            daysSinceLastLearn = (int)ChronoUnit.DAYS.between(last.getCreatedAt(), LocalDateTime.now());
        }
        
        //Update correctCount/incorrectCount
        if(isCorrect) correctCount++;
        else incorrectCount++;

        //Update rememberRate (dùng Smoothing)
        int total = correctCount + incorrectCount;
        float alpha = Math.max(1f, 6f - total); //alpha giảm dần khi total tăng
        float prior = 0.45f; //prior = 0.45 (giả định ban đầu
        float rememberRate = (correctCount + alpha * prior) / (total + alpha); //công thức dynamic smoothing
        if (!isCorrect) {
            rememberRate *= 0.85f; //user đoán mò được đáp án đúng
        }

        //update status
        VocabStatus status;
        if (total < 4) {
            status = VocabStatus.NEW;
        } else if (rememberRate >= 0.85 && total >= 5) {
            status = VocabStatus.MASTERED;
        } else if (rememberRate >= 0.5) {
            status = VocabStatus.LEARNING;
        } else {
            status = VocabStatus.REVIEW;
        }



        //tạo bản ghi mới
        UserVocabProgressEntity newProgress = UserVocabProgressEntity.builder()
            .user(user)
            .vocab(vocab)
            .correctCount(correctCount)
            .incorrectCount(incorrectCount)
            .rememberRate(rememberRate)
            .status(status)
            .createdAt(LocalDateTime.now())
            .build();

        progressRepository.save(newProgress);
    }
}

