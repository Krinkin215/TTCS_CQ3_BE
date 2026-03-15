package com.example.demo.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.demo.dto.request.VocabularyRequestDTO;
import com.example.demo.dto.response.VocabularyResponseDTO;
import com.example.demo.entity.LessonEntity;
import com.example.demo.entity.VocabularyEntity;
import com.example.demo.respository.LessonRepository;
import com.example.demo.respository.VocabularyRepository;
import com.example.demo.service.VocabularyService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor //tạo constructor cho final
public class VocabularyServiceImpl implements VocabularyService {
    private final VocabularyRepository vocabularyRepository;
    private final LessonRepository lessonRepository;

    @Override
    public VocabularyResponseDTO createVocab(VocabularyRequestDTO request){
        LessonEntity lesson = lessonRepository.findById(request.getLessonId())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy lesson"));

        VocabularyEntity vocab = new VocabularyEntity();
        vocab.setAudio(request.getAudio());
        vocab.setExample(request.getExample());
        vocab.setLesson(lesson);
        vocab.setLevel(request.getLevel());
        vocab.setMeaning(request.getMeaning());
        vocab.setPronunciation(request.getPronunciation());
        vocab.setWord(request.getWord());
        vocab.setWordType(request.getWordType());

        vocab = vocabularyRepository.save(vocab);

        return VocabularyResponseDTO.builder()
                .vocabId(vocab.getVocabId())
                .audio(vocab.getAudio())
                .example(vocab.getExample())
                .level(vocab.getLevel())
                .meaning(vocab.getMeaning())
                .pronunciation(vocab.getPronunciation())
                .lessonId(vocab.getLesson().getLessonId())
                .lessonName(vocab.getLesson().getLessonName())
                .word(vocab.getWord())
                .wordType(vocab.getWordType())
                .build();
    }

    @Override
    public List<VocabularyResponseDTO> getAllVocabs(){
        List<VocabularyEntity> vocabs = vocabularyRepository.findAll();
        return vocabs.stream()
                .map(vocab -> VocabularyResponseDTO.builder()
                        .vocabId(vocab.getVocabId())
                        .audio(vocab.getAudio())
                        .example(vocab.getExample())
                        .level(vocab.getLevel())
                        .meaning(vocab.getMeaning())
                        .pronunciation(vocab.getPronunciation())
                        .lessonId(vocab.getLesson().getLessonId())
                        .lessonName(vocab.getLesson().getLessonName())
                        .word(vocab.getWord())
                        .wordType(vocab.getWordType())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public VocabularyResponseDTO getVocabById(Long id){
        VocabularyEntity vocab = vocabularyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy vocabulary"));

        return VocabularyResponseDTO.builder()
                .vocabId(vocab.getVocabId())
                .audio(vocab.getAudio())
                .example(vocab.getExample())
                .level(vocab.getLevel())
                .meaning(vocab.getMeaning())
                .pronunciation(vocab.getPronunciation())
                .lessonId(vocab.getLesson().getLessonId())
                .lessonName(vocab.getLesson().getLessonName())
                .word(vocab.getWord())
                .wordType(vocab.getWordType())
                .build();
    }

    @Override
    public VocabularyResponseDTO updateVocab(Long id, VocabularyRequestDTO request){
        VocabularyEntity vocab = vocabularyRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy vocabulary"));
        LessonEntity lesson = lessonRepository.findById(request.getLessonId())
            .orElseThrow(() -> new RuntimeException("Không tìm thấy lesson"));
        
        vocab.setAudio(request.getAudio());
        vocab.setExample(request.getExample());
        vocab.setLesson(lesson);
        vocab.setLevel(request.getLevel());
        vocab.setMeaning(request.getMeaning());
        vocab.setPronunciation(request.getPronunciation());
        vocab.setWord(request.getWord());
        vocab.setWordType(request.getWordType());

        vocab = vocabularyRepository.save(vocab);

        return VocabularyResponseDTO.builder()
                .vocabId(vocab.getVocabId())
                .audio(vocab.getAudio())
                .example(vocab.getExample())
                .level(vocab.getLevel())
                .meaning(vocab.getMeaning())
                .pronunciation(vocab.getPronunciation())
                .lessonId(vocab.getLesson().getLessonId())
                .lessonName(vocab.getLesson().getLessonName())
                .word(vocab.getWord())
                .wordType(vocab.getWordType())
                .build();
    }

    @Override
    public void deleteVocab(Long id){
        vocabularyRepository.deleteById(id);
    }
}
