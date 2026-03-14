package com.example.demo.respository;

import com.example.demo.entity.UserVocabProgressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserVocabProgressRepository extends JpaRepository<UserVocabProgressEntity, Long> {

}
