package com.example.demo.repository;

import com.example.demo.entity.FavoriteVocabEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FavoriteVocabRepository extends JpaRepository<FavoriteVocabEntity, Long> {

    void deleteByVocab_Lesson_Topic_TopicId(Long topicId);

}
