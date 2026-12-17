package com.circulink.repository;

import com.circulink.enums.RequestStatus;
import com.circulink.model.CollectorUser;
import com.circulink.model.PickupRequest;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PickupRepository extends JpaRepository<PickupRequest, Long> {

    @Query("SELECT p FROM PickupRequest p JOIN FETCH p.household LEFT JOIN FETCH p.collector JOIN FETCH p.material WHERE p.id = :id")
    Optional<PickupRequest> findByIdWithDetails(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PickupRequest p WHERE p.id = :id")
    Optional<PickupRequest> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT p FROM PickupRequest p JOIN FETCH p.household LEFT JOIN FETCH p.collector JOIN FETCH p.material " +
           "WHERE p.household.id = :householdId ORDER BY p.createdAt DESC")
    List<PickupRequest> findByHouseholdIdWithDetails(@Param("householdId") Long householdId);

    @Query("SELECT p FROM PickupRequest p JOIN FETCH p.household LEFT JOIN FETCH p.collector JOIN FETCH p.material " +
           "WHERE p.collector.id = :collectorId ORDER BY p.updatedAt DESC")
    List<PickupRequest> findByCollectorIdWithDetails(@Param("collectorId") Long collectorId);

    @Query("SELECT p FROM PickupRequest p JOIN FETCH p.household LEFT JOIN FETCH p.collector JOIN FETCH p.material " +
           "WHERE p.status = :status ORDER BY p.priorityScore DESC, p.createdAt ASC")
    List<PickupRequest> findByStatusRanked(@Param("status") RequestStatus status);

    @Query(value = "SELECT p FROM PickupRequest p JOIN FETCH p.household JOIN FETCH p.material WHERE p.status = :status",
           countQuery = "SELECT COUNT(p) FROM PickupRequest p WHERE p.status = :status")
    Page<PickupRequest> findByStatusPaged(@Param("status") RequestStatus status, Pageable pageable);

    @Query("SELECT p FROM PickupRequest p JOIN FETCH p.household LEFT JOIN FETCH p.collector JOIN FETCH p.material")
    List<PickupRequest> findAllWithDetails();

    /**
     * Atomic conditional update preventing race conditions when multiple collectors
     * attempt to accept the same PENDING pickup concurrently.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE PickupRequest p SET p.status = com.circulink.enums.RequestStatus.ACCEPTED, " +
           "p.collector = :collector, p.acceptedAt = :acceptedAt, p.updatedAt = :acceptedAt, " +
           "p.version = p.version + 1 " +
           "WHERE p.id = :requestId AND p.status = com.circulink.enums.RequestStatus.PENDING")
    int claimPickupAtomically(@Param("requestId") Long requestId,
                              @Param("collector") CollectorUser collector,
                              @Param("acceptedAt") LocalDateTime acceptedAt);

    List<PickupRequest> findByStatusAndCreatedAtBefore(RequestStatus status, LocalDateTime cutoff);
}
