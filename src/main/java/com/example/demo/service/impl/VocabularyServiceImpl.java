package com.example.demo.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import com.example.demo.service.AudioFetchService;
import com.example.demo.service.CloudinaryService;
import org.springframework.stereotype.Service;

import com.example.demo.dto.request.VocabularyRequestDTO;
import com.example.demo.dto.response.VocabularyResponseDTO;
import com.example.demo.entity.LessonEntity;
import com.example.demo.entity.VocabularyEntity;
import com.example.demo.repository.LessonRepository;
import com.example.demo.repository.VocabularyRepository;
import com.example.demo.service.VocabularyService;
import com.example.demo.exception.NotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor //tạo constructor cho final
public class VocabularyServiceImpl implements VocabularyService {

    private final VocabularyRepository vocabularyRepository;
    private final LessonRepository lessonRepository;
    private final CloudinaryService cloudinaryService;
    private final AudioFetchService audioFetchService;

    // Build sẵn hàm trả về
    private VocabularyResponseDTO toResponseDTO(VocabularyEntity vocab) {
        return VocabularyResponseDTO.builder()
                .vocabId(vocab.getVocabId())
                .word(vocab.getWord())
                .wordType(vocab.getWordType())
                .meaning(vocab.getMeaning())
                .pronunciation(vocab.getPronunciation())
                .example(vocab.getExample())
                .audio(vocab.getAudio())
                .level(vocab.getLevel())
                .build();
    }


    @Override
    public VocabularyResponseDTO createVocab(VocabularyRequestDTO request){
        LessonEntity lesson = lessonRepository.findById(request.getLessonId())
            .orElseThrow(() -> new NotFoundException("Không tìm thấy lesson"));

        VocabularyEntity vocab = new VocabularyEntity();
        //vocab.setAudio(request.getAudio());
        vocab.setLesson(lesson);
        vocab.setWord(request.getWord());
        vocab.setWordType(request.getWordType());
        vocab.setMeaning(request.getMeaning());
        vocab.setPronunciation(request.getPronunciation());
        vocab.setExample(request.getExample());
        vocab.setLevel(request.getLevel());

        try {
            // Lấy âm thanh từ Edge TTS
            byte[] audioBytes = audioFetchService.fetchAudioBytes(request.getWord());
            // Đẩy lên Cloudinary
            String audioUrl = cloudinaryService.uploadAudio(audioBytes, request.getWord());
            // Gắn link vào Database
            vocab.setAudio(audioUrl);
        } catch (Exception e) {
            // Nếu lỗi TTS, cứ lưu từ vựng vào DB nhưng để trống Audio
            System.err.println("Lỗi sinh audio cho từ " + request.getWord() + ": " + e.getMessage());
        }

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
    public List<VocabularyResponseDTO> getVocabsByLessonId(Long lessonId){
//        List<VocabularyEntity> vocabs = vocabularyRepository.findByLesson_LessonId(lessonId);
//        return vocabs.stream()
//                .map(vocab -> VocabularyResponseDTO.builder()
//                        .vocabId(vocab.getVocabId())
//                        .word(vocab.getWord())
//                        .wordType(vocab.getWordType())
//                        .meaning(vocab.getMeaning())
//                        .pronunciation(vocab.getPronunciation())
//                        .audio(vocab.getAudio())
//                        .example(vocab.getExample())
//                        .level(vocab.getLevel())
//                        .build())
//                .collect(Collectors.toList());
        return vocabularyRepository.findByLesson_LessonId(lessonId)
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public VocabularyResponseDTO getVocabById(Long id){
        VocabularyEntity vocab = vocabularyRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Không tìm thấy vocabulary"));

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
            .orElseThrow(() -> new NotFoundException("Không tìm thấy vocabulary"));
        LessonEntity lesson = lessonRepository.findById(request.getLessonId())
            .orElseThrow(() -> new NotFoundException("Không tìm thấy lesson"));
        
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

    @Override
    public List<VocabularyResponseDTO> getVocabsByTopicId(Long topicId) {

        List<VocabularyEntity> res = vocabularyRepository.findByLesson_Topic_TopicId(topicId);

        //Map Entity chặn data dư thừa trước khi gửi về DTO
        return res.stream()
                .map(entity -> VocabularyResponseDTO.builder()
                        .vocabId(entity.getVocabId())
                        .word(entity.getWord())
                        .wordType(entity.getWordType())
                        .meaning(entity.getMeaning())
                        .pronunciation(entity.getPronunciation())
                        .example(entity.getExample())
                        .audio(entity.getAudio())
                        .level(entity.getLevel())
                        .build())
                .collect(Collectors.toList());
    }
}

