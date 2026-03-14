package com.example.demo.respository;

import com.example.demo.entity.GameLogEntity;
import com.example.demo.entity.GameSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameLogRepository extends JpaRepository<GameLogEntity, Long> {

}
