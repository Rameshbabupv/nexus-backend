package com.systech.nexus.leave.repository;

import com.systech.nexus.leave.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for LeaveType entity
 * Provides CRUD operations and custom queries for leave types
 */
@Repository
public interface LeaveTypeRepository extends JpaRepository<LeaveType, UUID> {

    /**
     * Find leave type by code
     */
    Optional<LeaveType> findByCode(String code);

    /**
     * Find leave type by name (case-insensitive)
     */
    Optional<LeaveType> findByNameIgnoreCase(String name);

    /**
     * Check if code exists
     */
    boolean existsByCode(String code);

    /**
     * Find all active leave types
     */
    List<LeaveType> findByIsActiveTrue();

    /**
     * Find paid leave types
     */
    List<LeaveType> findByIsPaidTrueAndIsActiveTrue();

    /**
     * Find unpaid leave types
     */
    List<LeaveType> findByIsPaidFalseAndIsActiveTrue();

    /**
     * Find leave types that require medical certificate
     */
    List<LeaveType> findByRequiresMedicalCertificateTrueAndIsActiveTrue();

    /**
     * Find leave types that allow carry forward
     */
    List<LeaveType> findByCarryForwardAllowedTrueAndIsActiveTrue();

    /**
     * Find leave types with unlimited days (null maxDaysPerYear)
     */
    List<LeaveType> findByMaxDaysPerYearIsNullAndIsActiveTrue();

    /**
     * Count leave requests by leave type
     */
    @Query("SELECT lt.name, COUNT(lr) FROM LeaveType lt " +
           "LEFT JOIN lt.leaveRequests lr " +
           "WHERE lt.isActive = true " +
           "GROUP BY lt.name")
    List<Object[]> countLeaveRequestsByType();

    /**
     * Find most used leave types
     */
    @Query("SELECT lt FROM LeaveType lt " +
           "WHERE lt.isActive = true " +
           "ORDER BY (SELECT COUNT(lr) FROM LeaveRequest lr WHERE lr.leaveType = lt) DESC")
    List<LeaveType> findMostUsedLeaveTypes();
}