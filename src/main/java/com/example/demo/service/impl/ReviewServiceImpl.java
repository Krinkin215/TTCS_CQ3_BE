package com.example.demo.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.demo.dto.internal.FeatureDTO;
import com.example.demo.dto.internal.VocabScore;
import com.example.demo.dto.request.PredictRequestDTO;
import com.example.demo.dto.response.PredictResponseDTO;
import com.example.demo.dto.response.VocabularyResponseDTO;
import com.example.demo.entity.VocabularyEntity;
import com.example.demo.service.FeatureService;
import com.example.demo.service.MLService;
import com.example.demo.service.ReviewService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {
    private final FeatureService featureService;
    private final MLService mlService;

    @Override
    public List<VocabularyResponseDTO> getSmartReview(Long userId, int limit){
        List<FeatureDTO> features = featureService.getFeatures(userId);
        List<VocabScore> scores = new ArrayList<>();

        for(FeatureDTO feature : features){
            //đóng gói dữ liệu thành request rồi gửi sang Python(Flask)
            PredictRequestDTO req = PredictRequestDTO.builder()
                .responseTime(feature.getResponseTime())
                .correctCount(feature.getCorrectCount())
                .incorrectCount(feature.getIncorrectCount())
                .rememberRate(feature.getRememberRate())
                .daysSinceLastLearn(feature.getDaysSinceLastLearn())
                .build();

            //nhận kết quả trả về
            PredictResponseDTO res = mlService.predict(req);

            double pForget = res.getP_forget();
            scores.add(new VocabScore(feature.getVocab(), pForget));
        }

        scores.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        return scores.stream()
            .limit(limit)
            .map((VocabScore scoreObj) -> {
                VocabularyEntity v = scoreObj.getVocab();

                return VocabularyResponseDTO.builder()
                    .lessonId(v.getLesson() != null ? v.getLesson().getLessonId() : null)
                    .lessonName(v.getLesson() != null ? v.getLesson().getLessonName() : null)
                    .vocabId(v.getVocabId())
                    .word(v.getWord())
                    .wordType(v.getWordType())
                    .meaning(v.getMeaning())
                    .pronunciation(v.getPronunciation())
                    .example(v.getExample())
                    //.audio(v.getAudio())
                    .level(v.getLevel())
                    .status(VocabStatusResolver.resolve(1, scoreObj.getScore()))
                    .pForget(scoreObj.getScore())
                    .build();
            })
            .collect(java.util.stream.Collectors.toList());
    }   

    @Override
    public List<Map<String, Object>> getSmartReviewDebug(Long userId, int limit){
        
        List<FeatureDTO> features = featureService.getFeatures(userId);
        List<VocabScore> scores = new ArrayList<>();

        for(FeatureDTO feature : features){
            PredictRequestDTO req = PredictRequestDTO.builder()
                .responseTime(feature.getResponseTime())
                .correctCount(feature.getCorrectCount())
                .incorrectCount(feature.getIncorrectCount())
                .rememberRate(feature.getRememberRate())
                .daysSinceLastLearn(feature.getDaysSinceLastLearn())
                .build();

            System.out.println("Request gửi ML: " + req);

            PredictResponseDTO res = mlService.predict(req);

            System.out.println("Response từ ML: " + res);

            double pForget = (res != null)
                    ? res.getP_forget()
                    : 0.5;

            scores.add(new VocabScore(feature.getVocab(), pForget));
        }

        scores.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        return scores.stream()
            .limit(limit)
            .map(scoreObj -> {
                VocabularyEntity v = scoreObj.getVocab();

                Map<String, Object> map = new HashMap<>();
                map.put("word", v.getWord());
                map.put("meaning", v.getMeaning());
                map.put("pForget", scoreObj.getScore());

                return map;
            })
            .toList();
    }
}
