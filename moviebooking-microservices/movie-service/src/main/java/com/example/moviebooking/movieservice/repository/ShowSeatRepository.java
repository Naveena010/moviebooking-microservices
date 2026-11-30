package com.example.moviebooking.movieservice.repository;

import com.example.moviebooking.movieservice.entity.ShowSeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ShowSeat s WHERE s.id = :id")
    Optional<ShowSeat> findByIdForUpdate(@Param("id") Long id);

    List<ShowSeat> findByShowId(Long showId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE ShowSeat s SET s.status = 'AVAILABLE', s.lockedByUserId = null, s.lockedAt = null " +
            "WHERE s.status = 'LOCKED' AND s.lockedAt < :cutoff")
    int releaseExpiredLocks(@Param("cutoff") LocalDateTime cutoff);
}