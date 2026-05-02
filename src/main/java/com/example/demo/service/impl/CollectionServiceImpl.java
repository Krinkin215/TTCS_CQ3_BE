package com.example.demo.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.demo.dto.response.CollectionResponseDTO;
import com.example.demo.dto.response.CollectionVocabResponse;
import com.example.demo.entity.CollectionEntity;
import com.example.demo.entity.CollectionVocabEntity;
import com.example.demo.entity.UserEntity;
import com.example.demo.entity.VocabularyEntity;
import com.example.demo.repository.CollectionRepository;
import com.example.demo.repository.CollectionVocabRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.VocabularyRepository;
import com.example.demo.service.CollectionService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CollectionServiceImpl implements CollectionService {

        private final CollectionRepository collectionRepository;
        private final CollectionVocabRepository collectionVocabRepository;
        private final UserRepository userRepository;
        private final VocabularyRepository vocabularyRepository;

        @Override
        public List<CollectionResponseDTO> getUserCollections(Long userId) {
                List<CollectionEntity> collections = collectionRepository.findByUser_UserId(userId);
                return collections.stream()
                                .map(c -> CollectionResponseDTO.builder()
                                                .collectionId(c.getCollectionId())
                                                .collectionName(c.getCollectionName())
                                                .createdAt(c.getCreatedAt())
                                                .vocabCount(collectionVocabRepository.countByCollection(c))
                                                .build())
                                .collect(Collectors.toList());
        }

        @Override
        public CollectionResponseDTO createCollection(Long userId, String collectionName) {
                UserEntity user = userRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found"));
                CollectionEntity collection = CollectionEntity.builder()
                                .user(user)
                                .collectionName(collectionName)
                                .build();
                CollectionEntity saved = collectionRepository.save(collection);
                return CollectionResponseDTO.builder()
                                .collectionId(saved.getCollectionId())
                                .collectionName(saved.getCollectionName())
                                .createdAt(saved.getCreatedAt())
                                .vocabCount(0)
                                .build();
        }

        @Override
        public void addVocabToCollection(Long userId, Long collectionId, Long vocabId) {
                CollectionEntity collection = collectionRepository
                                .findByCollectionIdAndUser_UserId(collectionId, userId)
                                .orElseThrow(() -> new RuntimeException("Collection not found or access denied"));
                // Kiểm tra vocab đã có trong collection chưa
                boolean exists = collectionVocabRepository
                                .existsByCollection_CollectionIdAndVocab_VocabId(collectionId, vocabId);
                if (exists) {
                        throw new RuntimeException("Vocab already in collection");
                }
                VocabularyEntity vocab = vocabularyRepository.findById(vocabId)
                                .orElseThrow(() -> new RuntimeException("Vocab not found"));
                CollectionVocabEntity entry = CollectionVocabEntity.builder()
                                .collection(collection)
                                .vocab(vocab)
                                .build();
                collectionVocabRepository.save(entry);
        }

        @Override
        public void deleteCollection(Long userId, Long collectionId) {
                CollectionEntity collection = collectionRepository
                                .findByCollectionIdAndUser_UserId(collectionId, userId)
                                .orElseThrow(() -> new RuntimeException("Collection not found or access denied"));
                collectionRepository.delete(collection);
        }

        @Override
        public List<CollectionVocabResponse> getVocabsInCollection(Long userId, Long collectionId) {

                CollectionEntity collection = collectionRepository.findById(collectionId)
                                .orElseThrow(() -> new RuntimeException("Collection not found"));

                List<CollectionVocabEntity> list = collectionVocabRepository.findByCollection(collection);

                return list.stream()
                                .map(cv -> {
                                        VocabularyEntity v = cv.getVocab();

                                        return CollectionVocabResponse.builder()
                                                        .vocabId(v.getVocabId())
                                                        .word(v.getWord())
                                                        .meaning(v.getMeaning())
                                                        .pronunciation(v.getPronunciation())
                                                        .build();
                                })
                                .collect(Collectors.toList());
        }

        @Override
        public CollectionResponseDTO updateCollectionName(Long userId, Long collectionId, String newName) {
                CollectionEntity collection = collectionRepository
                                .findByCollectionIdAndUser_UserId(collectionId, userId)
                                .orElseThrow(() -> new RuntimeException("Không tìm thấy Collection"));

                collection.setCollectionName(newName);
                CollectionEntity updated = collectionRepository.save(collection);

                return CollectionResponseDTO.builder()
                                .collectionId(updated.getCollectionId())
                                .collectionName(updated.getCollectionName())
                                .createdAt(updated.getCreatedAt())
                                .vocabCount(collectionVocabRepository.countByCollection(updated))
                                .build();
        }

        @Override
        public void removeVocabFromCollection(Long userId, Long collectionId, Long vocabId) {

                CollectionEntity collection = collectionRepository
                                .findByCollectionIdAndUser_UserId(collectionId, userId)
                                .orElseThrow(() -> new RuntimeException("Không tìm thấy Collection"));

                CollectionVocabEntity entry = collectionVocabRepository
                                .findByCollection_CollectionIdAndVocab_VocabId(collectionId, vocabId)
                                .orElseThrow(() -> new RuntimeException("Vocab không có trong collection"));

                collectionVocabRepository.delete(entry);
        }
}