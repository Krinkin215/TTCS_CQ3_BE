package com.example.demo.repository;

import com.example.demo.entity.CollectionEntity;
import com.example.demo.entity.CollectionVocabEntity;
import com.example.demo.entity.VocabularyEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CollectionVocabRepository extends JpaRepository<CollectionVocabEntity, Long> {

    boolean existsByCollectionAndVocab(CollectionEntity collection, VocabularyEntity vocab);

    List<CollectionVocabEntity> findByCollection(CollectionEntity collection);
}