package com.example.demo.respository;

import com.example.demo.entity.QuestionDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionDetailRepository extends JpaRepository<QuestionDetailEntity, Long> {

}
