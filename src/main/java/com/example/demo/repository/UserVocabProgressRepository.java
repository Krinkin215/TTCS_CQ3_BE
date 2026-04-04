package com.example.demo.repository;

import com.example.demo.entity.UserVocabProgressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserVocabProgressRepository extends JpaRepository<UserVocabProgressEntity, Long> {

    Optional<UserVocabProgressEntity> findByUser_EmailAndVocab_VocabId(String email, Long vocabId);
}
