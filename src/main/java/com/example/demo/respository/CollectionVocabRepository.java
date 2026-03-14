package com.example.demo.respository;

import com.example.demo.entity.CollectionVocabEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CollectionVocabRepository extends JpaRepository<CollectionVocabEntity, Long> {

}
