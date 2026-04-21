// package com.example.demo.service.impl;

// import com.example.demo.dto.request.GameFinishRequestDTO;
// import com.example.demo.dto.request.GameInitRequestDTO;
// import com.example.demo.dto.response.QuestionResponseDTO;
// import com.example.demo.entity.*;
// import com.example.demo.enums.SourceType;
// import com.example.demo.enums.VocabStatus;
// import com.example.demo.exception.NotFoundException;
// import com.example.demo.repository.*;
// import com.example.demo.service.GameService;
// import jakarta.transaction.Transactional;
// import lombok.RequiredArgsConstructor;
// import org.springframework.stereotype.Service;

// import java.time.LocalDateTime;
// import java.util.ArrayList;
// import java.util.Collections;
// import java.util.List;
// import java.util.stream.Collectors;

// @Service

// public class GameServiceImpl {

//     private final VocabularyRepository vocabularyRepository;
//     private final UserRepository userRepository;
//     private final GameSessionRepository gameSessionRepository;
//     private final UserVocabProgressRepository userVocabProgressRepository;
//     private final GameLogRepository gameLogRepository;

//     // Tao constructor
//     public GameServiceImpl(VocabularyRepository vocabularyRepository, UserRepository userRepository, GameSessionRepository gameSessionRepository, UserVocabProgressRepository userVocabProgressRepository, GameLogRepository gameLogRepository) {
//         this.vocabularyRepository = vocabularyRepository;
//         this.userRepository = userRepository;
//         this.gameSessionRepository = gameSessionRepository;
//         this.userVocabProgressRepository = userVocabProgressRepository;
//         this.gameLogRepository = gameLogRepository;
//     }

//     public List<QuestionResponseDTO> generateQuestions(String email, String gameType, GameInitRequestDTO request) {

//         // User chon va ta dua vao request.getMode() va getSourceId() de chon vocab
//         // VD: Lay theo topic
//         List<VocabularyEntity> vocabs;
//         if("TOPIC".equalsIgnoreCase(request.getMode())){
//             vocabs = vocabularyRepository.findByLesson_Topic_TopicId(request.getSourceId());
//         } else {
//             vocabs = vocabularyRepository.findAll();
//             // Tam thoi lay het (sau nay them dieu kien lesson, collection, ...)
//         }

//         // Random danh sach tu vung ngau nhien
//         Collections.shuffle(vocabs);

//         // Lay theo so luong tu nguoi dung yeu cau
//         int limit = Math.min(vocabs.size(), request.getWordCount());
//         List<VocabularyEntity> selectedVocabs = vocabs.subList(0, limit);

//         // Lay tat ca nghia trong database de lam dap an sai
//         List<String> allMeanings = vocabularyRepository.findAll()
//                 .stream()
//                 .map(VocabularyEntity::getMeaning)
//                 .collect(Collectors.toList());

//         List<QuestionResponseDTO> result = new ArrayList<>();

//         for(VocabularyEntity vocab : selectedVocabs){

//             QuestionResponseDTO.QuestionResponseDTOBuilder builder = QuestionResponseDTO.builder()
//                     .vocabId(vocab.getVocabId())
//                     .word(vocab.getWord())
//                     .meaning(vocab.getMeaning())
//                     .pronunciation(vocab.getPronunciation())
//                     .audio(vocab.getAudio())
//                     .wordType(vocab.getWordType());

//             // Truong hop la game trac nghiem -> Sinh 4 dap an
//             if("QUIZ".equalsIgnoreCase(gameType)){
//                 List<String> options = new ArrayList<>();
//                 options.add(vocab.getMeaning()); // Dua dap an dung vao List truoc

//                 Collections.shuffle(allMeanings); // Xao tron cac tu sai
//                 for(String wrongMeaning : allMeanings){
//                     if(options.size() == 4) break;
//                     // Loc de khong lay trung dap an dung, va khong bi trung nhau
//                     if(!wrongMeaning.equals(vocab.getMeaning()) && !options.contains(wrongMeaning)) {
//                         options.add(wrongMeaning);
//                     }
//                 }

//                 // Tron them 1 lan nua de dap an dung nam o vi tri bat ki -> Lua User
//                 Collections.shuffle(options);

//                 builder.options(options);
//                 builder.correctIndex(options.indexOf(vocab.getMeaning()));
//             }
//             result.add(builder.build());
//         }
//         return result;
//     }

//     @Override
//     @Transactional  // Dam bao neu loi xay ra giua chung thi roll-back Database, khong luu nua voi
//     public void processGameResult(String email, String gameType, GameFinishRequestDTO request) {

//         UserEntity user = userRepository.findByEmail(email)
//                 .orElseThrow(() -> new NullPointerException("Không tìm thấy người dùng"));

//         // Luu lai game session
//         GameSessionEntity session = GameSessionEntity.builder()
//                 .user(user)
//                 .gameType(gameType.toUpperCase())
//                 .score(request.getTotalScore())
//                 .timeSpent(request.getTimeSpent())
//                 .startAt(LocalDateTime.now()) // Co the lay tu FE neu muon do chinh xac thoi gian cao hon
//                 .sourceType(SourceType.LESSON)
//                 // Tam thoi de co dinh SourceType, sau doi thanh request.getMode()
//                 .build();

//         GameSessionEntity savedSession = gameSessionRepository.save(session);

//         // Duyet tung log cau hoi => Luu vao DB va cap nhat tien trinh
//         List<GameLogEntity> logsToSave = new ArrayList<>();

//         for(GameFinishRequestDTO.GameLogDTO logDTO : request.getLogs()){

//             VocabularyEntity vocab = vocabularyRepository.findById(logDTO.getVocabId())
//                     .orElseThrow(() -> new NotFoundException("Không tìm thấy từ vựng"));

//             // Tao dong Log luu lai dap an van game nay
//             GameLogEntity gameLog = GameLogEntity.builder()
//                     .session(savedSession)
//                     .vocab(vocab)
//                     .isCorrect(logDTO.getIsCorrect())
//                     .responseTime(logDTO.getTimeSpent())
//                     .createdAt(LocalDateTime.now())
//                     // userAnswer tạm gửi null, hoặc thêm cột userAnswer vào DTO nếu game đó yêu cầu gõ (Listen)
//                     .build();
//             logsToSave.add(gameLog);

//             // Cap nhat bang User_vocab_progress
//             UserVocabProgressEntity progress = userVocabProgressRepository
//                     .findByUser_EmailAndVocab_VocabId(email, vocab.getVocabId())
//                     .orElse(new UserVocabProgressEntity());

//             if(progress.getId() == null) {
//                 progress.setUser(user);
//                 progress.setVocab(vocab);
//                 progress.setCorrect(0);
//                 progress.setIncorrect(0);
//             }

//             // Cong/Tru diem tien do
//             if(logDTO.getIsCorrect()) {
//                 progress.setCorrect(progress.getCorrect() + 1);
//             }  else {
//                 progress.setIncorrect(progress.getIncorrect() + 1);
//             }

//             // Tinh ti le thuoc tu vung
//             int totalAttempts = progress.getCorrect() + progress.getIncorrect();
//             float rememberRate = ((float) progress.getCorrect() / totalAttempts) * 100;
//             progress.setRememberRate(rememberRate);

//             // Phan cap do level tu vung
//             if(rememberRate >= 80 && totalAttempts >= 5) {
//                 progress.setStatus(VocabStatus.MASTERED);
//             } else if(totalAttempts >= 1){
//                 progress.setStatus(VocabStatus.LEARNING);
//             }

//             progress.setLastLearn(LocalDateTime.now());
//             userVocabProgressRepository.save(progress);
//         }

//         // Luu lai toan bo list log de tang toc do ghi DB
//         gameLogRepository.saveAll(logsToSave);

//     }
// }

