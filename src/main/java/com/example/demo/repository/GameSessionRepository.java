package com.example.demo.repository;

import com.example.demo.entity.GameSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface GameSessionRepository extends JpaRepository<GameSessionEntity, Long> {

    @Query("""
            SELECT COALESCE(SUM(gs.score), 0)
            FROM GameSessionEntity gs
            WHERE gs.user.userId = :userId
              AND gs.startAt >= :startOfDay
              AND gs.startAt < :startOfNextDay
            """)
    Long sumScoreByUserIdAndStartAtBetween(
            @Param("userId") Long userId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("startOfNextDay") LocalDateTime startOfNextDay
    );
}
