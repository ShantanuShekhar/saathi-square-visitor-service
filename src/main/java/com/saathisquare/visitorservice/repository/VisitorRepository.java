package com.saathisquare.visitorservice.repository;

import com.saathisquare.visitorservice.enums.VisitorStatus;
import com.saathisquare.visitorservice.enums.VisitorType;
import com.saathisquare.visitorservice.model.Visitor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VisitorRepository extends JpaRepository<Visitor, UUID> {

    Optional<Visitor> findByVisitorCode(String visitorCode);

    Optional<Visitor> findByGatePassNumber(String gatePassNumber);

    Page<Visitor> findBySocietyIdAndIsDeletedFalse(UUID societyId, Pageable pageable);

    Page<Visitor> findByHostIdAndIsDeletedFalse(UUID hostId, Pageable pageable);

    Page<Visitor> findByFlatIdAndIsDeletedFalse(UUID flatId, Pageable pageable);

    Page<Visitor> findBySocietyIdAndStatusAndIsDeletedFalse(UUID societyId, VisitorStatus status, Pageable pageable);

    @Query("SELECT v FROM Visitor v WHERE v.societyId = :societyId " +
           "AND v.isDeleted = false " +
           "AND (:status IS NULL OR v.status = :status) " +
           "AND (:visitorType IS NULL OR v.visitorType = :visitorType) " +
           "AND (:flatId IS NULL OR v.flatId = :flatId) " +
           "AND (:hostId IS NULL OR v.hostId = :hostId) " +
           "AND (:searchTerm IS NULL OR LOWER(v.visitorName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(v.phoneNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(v.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
           "ORDER BY v.expectedArrivalTime DESC")
    Page<Visitor> findBySocietyIdWithFilters(
            @Param("societyId") UUID societyId,
            @Param("status") VisitorStatus status,
            @Param("visitorType") VisitorType visitorType,
            @Param("flatId") UUID flatId,
            @Param("hostId") UUID hostId,
            @Param("searchTerm") String searchTerm,
            Pageable pageable);

    /**
     * Find visitors currently checked in (status = CHECKED_IN and no actual departure time)
     */
    @Query("SELECT v FROM Visitor v WHERE v.societyId = :societyId " +
           "AND v.status = 'CHECKED_IN' " +
           "AND v.isDeleted = false " +
           "AND (v.actualDepartureTime IS NULL)")
    List<Visitor> findCurrentlyCheckedInVisitors(@Param("societyId") UUID societyId);

    /**
     * Find visitors expected today
     */
    @Query("SELECT v FROM Visitor v WHERE v.societyId = :societyId " +
           "AND DATE(v.expectedArrivalTime) = CURRENT_DATE " +
           "AND v.isDeleted = false " +
           "AND v.status IN ('PENDING', 'APPROVED')")
    List<Visitor> findTodayExpectedVisitors(@Param("societyId") UUID societyId);

    /**
     * Count visitors by status
     */
    long countBySocietyIdAndStatusAndIsDeletedFalse(UUID societyId, VisitorStatus status);
}

