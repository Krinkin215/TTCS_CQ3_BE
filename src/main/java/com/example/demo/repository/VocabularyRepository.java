package com.example.demo.repository;

import com.example.demo.entity.LessonEntity;
import com.example.demo.entity.VocabularyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VocabularyRepository extends JpaRepository<VocabularyEntity, Long> {

    Optional<VocabularyEntity> findByWordAndLesson(String word, LessonEntity lesson);
}
