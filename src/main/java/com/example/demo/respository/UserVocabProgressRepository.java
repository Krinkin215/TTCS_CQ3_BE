package com.example.demo.respository;

import com.example.demo.entity.UserEntity;
import com.example.demo.entity.UserVocabProgressEntity;
import com.example.demo.entity.VocabularyEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserVocabProgressRepository extends JpaRepository<UserVocabProgressEntity, Long> {
    UserVocabProgressEntity findTopByUserAndVocabOrderByCreatedAtDesc(UserEntity user, VocabularyEntity vocab);

    //lấy vocab dự đoán xác suất quên từ vựng
    @Query("""
            SELECT p FROM UserVocabProgressEntity p
            WHERE p.user = :user
            AND p.createdAt = (
                SELECT MAX(p2.createdAt) 
                FROM UserVocabProgressEntity p2
                WHERE p2.user = :user
                AND p2.vocab = p.vocab
            )
            """)
    List<UserVocabProgressEntity> findLatestByUser(@Param("user") UserEntity user);
}
