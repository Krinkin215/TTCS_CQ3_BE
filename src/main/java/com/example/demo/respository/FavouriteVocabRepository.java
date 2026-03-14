package com.example.demo.respository;

import com.example.demo.entity.FavouriteVocabEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FavouriteVocabRepository extends JpaRepository<FavouriteVocabEntity, Long> {

}
