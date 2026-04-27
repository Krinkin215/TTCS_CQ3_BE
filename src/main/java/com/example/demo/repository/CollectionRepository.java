package com.example.demo.repository;

import com.example.demo.entity.CollectionEntity;
import com.example.demo.entity.UserEntity;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CollectionRepository extends JpaRepository<CollectionEntity, Long> {
    List<CollectionEntity> findByUser(UserEntity user);
}
