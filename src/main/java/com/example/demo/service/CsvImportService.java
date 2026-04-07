package com.example.demo.service;
import com.example.demo.enums.VocabLevel;

import com.example.demo.entity.LessonEntity;
import com.example.demo.entity.TopicEntity;
import com.example.demo.entity.UserEntity;
import com.example.demo.entity.VocabularyEntity;
import com.example.demo.repository.LessonRepository;
import com.example.demo.repository.TopicRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.VocabularyRepository;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.example.demo.exception.NotFoundException;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor

public class CsvImportService {

    private final TopicRepository topicRepository;
    private final VocabularyRepository vocabularyRepository;
    private final LessonRepository lessonRepository;
    private final CloudinaryService cloudinaryService;
    private final AudioFetchService audioFetchService;
    private final UserRepository userRepository;

    @Transactional
    public String importFromCSV(Long topicId, MultipartFile file) throws Exception {

        TopicEntity topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy topic khớp với id đã nhập"));

//        LessonEntity lesson = lessonRepository.findById(topicId)
//                .orElseThrow(() -> new RuntimeException("Không tìm thấy topic"));

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8)
        );

        CSVReader csvReader = new CSVReaderBuilder(reader)
                .withSkipLines(1)
                .build();

        List<VocabularyEntity> vocabList = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        //Luu cac lesson vua tao khi doc file
        Map<String, LessonEntity> lessonCache = new HashMap<>();

        int lineNum = 1;
        String[] line;

        while((line = csvReader.readNext()) != null) {
            lineNum++;
            try {
                if (line.length < 7) {
                    errors.add("Dòng " + lineNum + ": thiếu cột");
                    continue;
                }

                String lessonName = line[0].trim();
                String word = line[1].trim();
                String wordType = line[2].trim();
                String meaning = line[3].trim();
                String pronunciation = line[4].trim();
                String example = line[5].trim();
                //int level = Integer.parseInt(line[6].trim());
                VocabLevel level = VocabLevel.valueOf(line[6].trim().toUpperCase());

                if (word.isBlank() || meaning.isBlank() || lessonName.isBlank()) {
                    errors.add("Dòng " + lineNum + ": word/meaning không được trống");
                    continue;
                }

                //Tìm hoặc tạo một lesson mới
                LessonEntity lessonEntity = lessonCache.get(lessonName);
                if(lessonEntity == null) {
                    lessonEntity = lessonRepository.findByLessonNameAndTopic(lessonName, topic)
                            .orElseGet(() -> {
                                LessonEntity newLesson = new LessonEntity();
                                newLesson.setLessonName(lessonName);
                                newLesson.setTopic(topic);
                                newLesson.setDifficulty(1);
                                return lessonRepository.save(newLesson);
                            });
                    lessonCache.put(lessonName, lessonEntity);
                }

                //Kiểm tra từ vựng đã tồn tại chưa
                VocabularyEntity vocab = vocabularyRepository.findByWordAndLesson(word, lessonEntity)
                        .orElse(new VocabularyEntity());

                //Tạo audio nếu chưa có
                if(vocab.getAudio() == null || vocab.getAudio().isEmpty()) {
                    try {
                        byte[] audioBytes = audioFetchService.fetchAudioBytes(word);
                        String audioUrl = cloudinaryService.uploadAudio(audioBytes, word);
                        vocab.setAudio(audioUrl);
                    } catch (Exception e) {
                        errors.add("Dòng " + lineNum + ": Lỗi khi tạo audio cho từ '" + word + "' - " + e.getMessage());
                    }
                }

//                String audioUrl = null;
//                try {
//                    byte[] audioBytes = audioFetchService.fetchAudioBytes(word);
//                    audioUrl = cloudinaryService.uploadAudio(audioBytes, word);
//                } catch (Exception e) {
//                    errors.add("Dòng " + lineNum + ": lỗi audio '"
//                            + word + "' - " + e.getMessage());
//                }

                vocab.setLesson(lessonEntity);
                vocab.setWord(word);
                vocab.setWordType(wordType);
                vocab.setMeaning(meaning);
                vocab.setPronunciation(pronunciation);
                vocab.setExample(example);
                vocab.setLevel(level);
                //vocab.setAudio(audioUrl);
                // Lấy tên/ID của người đang gọi API từ SecurityContext
//                String currentUser = SecurityContextHolder.getContext().getAuthentication().getName();
//                UserEntity user = userRepository.findByUsername(currentUser).orElseThrow();
                vocab.setCreateBy(1L);

                vocabList.add(vocab);

            } catch (Exception e) {
                errors.add("Dòng " + lineNum + ": lỗi - " + e.getMessage());
            }
        }

        vocabularyRepository.saveAll(vocabList);

        String result = "Đã import " + vocabList.size() + " từ thành công.";
        if (!errors.isEmpty()) {
            result += "\nCảnh báo:\n" + String.join("\n", errors);
        }

        return result;
    }
}

