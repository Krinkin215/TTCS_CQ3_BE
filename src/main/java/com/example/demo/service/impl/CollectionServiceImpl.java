package com.example.demo.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.demo.dto.response.CollectionVocabResponse;
import com.example.demo.entity.CollectionEntity;
import com.example.demo.entity.CollectionVocabEntity;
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
    public List<CollectionVocabResponse> getVocabsInCollection(Long collectionId) {

        CollectionEntity collection = collectionRepository.findById(collectionId)
                .orElseThrow(() -> new RuntimeException("Collection not found"));

        List<CollectionVocabEntity> list =
                collectionVocabRepository.findByCollection(collection);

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
}