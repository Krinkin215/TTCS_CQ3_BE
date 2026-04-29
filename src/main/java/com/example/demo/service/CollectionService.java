package com.example.demo.service;

import com.example.demo.dto.response.CollectionVocabResponse;
import com.example.demo.entity.CollectionEntity;

import java.util.List;

public interface CollectionService {

    // List<CollectionEntity> getUserCollections(Long userId);

    // CollectionEntity createCollection(Long userId, String name, String description);

    // void deleteCollection(Long collectionId);

    // void addVocabToCollection(Long collectionId, Long vocabId);

    List<CollectionVocabResponse> getVocabsInCollection(Long collectionId);
}