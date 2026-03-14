package com.example.demo.respository;

import com.example.demo.entity.UserStreakEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.security.Key;

@Repository
public interface UserStreakRepository extends JpaRepository<UserStreakEntity, Long> {

}
