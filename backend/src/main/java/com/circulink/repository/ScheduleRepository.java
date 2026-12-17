package com.circulink.repository;

import com.circulink.enums.ScheduleStatus;
import com.circulink.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    @Query("SELECT s FROM Schedule s JOIN FETCH s.user WHERE s.user.id = :userId ORDER BY s.scheduledAt ASC")
    List<Schedule> findByUserIdOrderByScheduledAtAsc(@Param("userId") Long userId);

    @Query("SELECT COUNT(s) > 0 FROM Schedule s WHERE s.user.id = :userId " +
           "AND s.status = com.circulink.enums.ScheduleStatus.SCHEDULED " +
           "AND (:excludeId IS NULL OR s.id <> :excludeId) " +
           "AND s.scheduledAt < :endAt AND s.endAt > :startAt")
    boolean existsOverlappingSchedule(@Param("userId") Long userId,
                                      @Param("startAt") LocalDateTime startAt,
                                      @Param("endAt") LocalDateTime endAt,
                                      @Param("excludeId") Long excludeId);

    List<Schedule> findByStatus(ScheduleStatus status);
}
