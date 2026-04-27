package com.example.demo.service.impl;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;

import com.example.demo.dto.request.PredictRequestDTO;
import com.example.demo.dto.response.PredictResponseDTO;
import com.example.demo.entity.UserEntity;
import com.example.demo.entity.UserVocabProgressEntity;
import com.example.demo.entity.VocabularyEntity;
import com.example.demo.enums.VocabStatus;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.UserVocabProgressRepository;
import com.example.demo.repository.VocabularyRepository;
import com.example.demo.service.MLService;
import com.example.demo.service.UserVocabProgressService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserVocabProgressServiceImpl implements UserVocabProgressService {
    private final UserVocabProgressRepository progressRepository;
    private final UserRepository userRepository;
    private final VocabularyRepository vocabRepository;
    private final MLService mlService;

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

        float responseTime = 1000f; // TODO: lấy từ frontend hoặc GameLog

        PredictRequestDTO request = PredictRequestDTO.builder()
            .responseTime(responseTime)
            .correctCount(correctCount)
            .incorrectCount(incorrectCount)
            .rememberRate(rememberRate)
            .daysSinceLastLearn(daysSinceLastLearn)
            .build();

        PredictResponseDTO response = mlService.predict(request);
        double pForget = response.getP_forget();
        VocabStatus status;
        if (total == 0) {
            status = VocabStatus.NEW;
        } else if (pForget < 0.2f && total >= 1) {
            status = VocabStatus.MASTERED;
        } else {
            status = VocabStatus.LEARNING;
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

