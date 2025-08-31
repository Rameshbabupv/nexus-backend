package com.systech.nexus.leave.repository;

import com.systech.nexus.leave.entity.LeaveRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository interface for LeaveRequest entity
 * Provides CRUD operations and custom queries for leave requests
 */
@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, UUID> {

    /**
     * Find leave requests by employee
     */
    List<LeaveRequest> findByEmployeeId(UUID employeeId);

    /**
     * Find leave requests by employee and status
     */
    List<LeaveRequest> findByEmployeeIdAndStatus(UUID employeeId, String status);

    /**
     * Find leave requests by status
     */
    List<LeaveRequest> findByStatus(String status);

    /**
     * Find pending leave requests
     */
    List<LeaveRequest> findByStatusOrderByAppliedAtAsc(String status);

    /**
     * Find leave requests by leave type
     */
    List<LeaveRequest> findByLeaveTypeId(UUID leaveTypeId);

    /**
     * Find leave requests in date range
     */
    List<LeaveRequest> findByStartDateBetweenOrEndDateBetween(
        LocalDate startDate1, LocalDate endDate1,
        LocalDate startDate2, LocalDate endDate2
    );

    /**
     * Find overlapping leave requests for an employee
     */
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee.id = :employeeId " +
           "AND lr.status IN ('PENDING', 'APPROVED') " +
           "AND ((lr.startDate <= :endDate AND lr.endDate >= :startDate))")
    List<LeaveRequest> findOverlappingLeaveRequests(
        @Param("employeeId") UUID employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /**
     * Find leave requests approved by manager
     */
    List<LeaveRequest> findByApprovedBy(UUID approvedBy);

    /**
     * Find leave requests applied in date range
     */
    List<LeaveRequest> findByAppliedAtBetween(LocalDateTime startDateTime, LocalDateTime endDateTime);

    /**
     * Find leave requests for team members
     */
    @Query("SELECT lr FROM LeaveRequest lr " +
           "WHERE lr.employee.managerId = :managerId " +
           "AND lr.status = :status " +
           "ORDER BY lr.appliedAt ASC")
    List<LeaveRequest> findTeamLeaveRequests(@Param("managerId") UUID managerId, @Param("status") String status);

    /**
     * Count leave days by employee and leave type in year
     */
    @Query("SELECT COALESCE(SUM(lr.totalDays), 0) FROM LeaveRequest lr " +
           "WHERE lr.employee.id = :employeeId " +
           "AND lr.leaveType.id = :leaveTypeId " +
           "AND lr.status = 'APPROVED' " +
           "AND YEAR(lr.startDate) = :year")
    Double countApprovedLeaveDays(@Param("employeeId") UUID employeeId, 
                                  @Param("leaveTypeId") UUID leaveTypeId, 
                                  @Param("year") int year);

    /**
     * Find upcoming leaves
     */
    @Query("SELECT lr FROM LeaveRequest lr " +
           "WHERE lr.status = 'APPROVED' " +
           "AND lr.startDate >= :fromDate " +
           "AND lr.startDate <= :toDate " +
           "ORDER BY lr.startDate ASC")
    List<LeaveRequest> findUpcomingLeaves(@Param("fromDate") LocalDate fromDate, 
                                          @Param("toDate") LocalDate toDate);

    /**
     * Find leave requests requiring medical certificate
     */
    @Query("SELECT lr FROM LeaveRequest lr " +
           "JOIN lr.leaveType lt " +
           "WHERE lt.requiresMedicalCertificate = true " +
           "AND lr.medicalCertificateProvided = false " +
           "AND lr.status = 'PENDING'")
    List<LeaveRequest> findRequestsRequiringMedicalCertificate();

    /**
     * Search leave requests with pagination
     */
    @Query("SELECT lr FROM LeaveRequest lr " +
           "JOIN lr.employee e " +
           "WHERE (LOWER(e.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(e.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(e.employeeCode) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<LeaveRequest> searchLeaveRequests(@Param("searchTerm") String searchTerm, Pageable pageable);
}