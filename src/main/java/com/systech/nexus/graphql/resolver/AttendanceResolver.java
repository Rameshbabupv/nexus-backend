package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreateAttendanceInput;
import com.systech.nexus.graphql.input.UpdateAttendanceInput;
import com.systech.nexus.attendance.entity.Attendance;
import com.systech.nexus.attendance.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * GraphQL Resolver for Attendance operations
 * Implementation following TDD approach - minimal code to pass tests
 */
@Controller
public class AttendanceResolver {

    private final AttendanceService attendanceService;

    @Autowired
    public AttendanceResolver(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    /**
     * Get all attendance records query
     */
    @QueryMapping
    public List<Attendance> attendanceRecords() {
        return attendanceService.getAllActiveAttendanceRecords();
    }

    /**
     * Get attendance record by ID query
     */
    @QueryMapping
    public Attendance attendanceRecord(@Argument UUID id) {
        return attendanceService.getAttendanceById(id).orElse(null);
    }

    /**
     * Get attendance records by employee query
     */
    @QueryMapping
    public List<Attendance> attendanceByEmployee(@Argument UUID employeeId) {
        return attendanceService.getAttendanceByEmployee(employeeId);
    }

    /**
     * Get attendance records by date range query
     */
    @QueryMapping
    public List<Attendance> attendanceByDateRange(@Argument LocalDate startDate, @Argument LocalDate endDate) {
        return attendanceService.getAttendanceByDateRange(startDate, endDate);
    }

    /**
     * Get attendance records by status query
     */
    @QueryMapping
    public List<Attendance> attendanceByStatus(@Argument String status) {
        return attendanceService.getAttendanceByStatus(status);
    }

    /**
     * Get employee attendance for specific date query
     */
    @QueryMapping
    public Attendance employeeAttendanceForDate(@Argument UUID employeeId, @Argument LocalDate date) {
        return attendanceService.getEmployeeAttendanceForDate(employeeId, date).orElse(null);
    }

    /**
     * Get monthly attendance summary query
     */
    @QueryMapping
    public List<Attendance> monthlyAttendanceSummary(@Argument UUID employeeId, @Argument int year, @Argument int month) {
        return attendanceService.getMonthlyAttendanceSummary(employeeId, year, month);
    }

    /**
     * Create attendance record mutation
     */
    @MutationMapping
    public Attendance createAttendance(@Argument CreateAttendanceInput input) {
        return attendanceService.createAttendance(
            input.getEmployeeId(),
            input.getAttendanceDate(),
            input.getCheckInTime(),
            input.getStatus()
        );
    }

    /**
     * Update attendance record mutation
     */
    @MutationMapping
    public Attendance updateAttendance(@Argument UUID id, @Argument UpdateAttendanceInput input) {
        return attendanceService.updateAttendance(
            id,
            input.getCheckInTime(),
            input.getCheckOutTime(),
            input.getStatus()
        );
    }

    /**
     * Check in employee mutation
     */
    @MutationMapping
    public Attendance checkIn(@Argument UUID employeeId, @Argument LocalDateTime checkInTime) {
        return attendanceService.checkIn(employeeId, checkInTime);
    }

    /**
     * Check out employee mutation
     */
    @MutationMapping
    public Attendance checkOut(@Argument UUID employeeId, @Argument LocalDateTime checkOutTime) {
        return attendanceService.checkOut(employeeId, checkOutTime);
    }

    /**
     * Mark employee as absent mutation
     */
    @MutationMapping
    public Attendance markAbsent(@Argument UUID employeeId, @Argument LocalDate date, @Argument String reason) {
        return attendanceService.markAbsent(employeeId, date, reason);
    }

    /**
     * Delete attendance record mutation
     */
    @MutationMapping
    public Boolean deleteAttendance(@Argument UUID id) {
        attendanceService.deleteAttendance(id);
        return true;
    }

    // Helper methods for tests
    public List<Attendance> getAttendanceRecords() {
        return attendanceRecords();
    }

    public Attendance getAttendanceRecord(UUID id) {
        return attendanceRecord(id);
    }

    public List<Attendance> getAttendanceByEmployee(UUID employeeId) {
        return attendanceByEmployee(employeeId);
    }

    public List<Attendance> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {
        return attendanceByDateRange(startDate, endDate);
    }

    public List<Attendance> getAttendanceByStatus(String status) {
        return attendanceByStatus(status);
    }

    public Attendance getEmployeeAttendanceForDate(UUID employeeId, LocalDate date) {
        return employeeAttendanceForDate(employeeId, date);
    }

    public List<Attendance> getMonthlyAttendanceSummary(UUID employeeId, int year, int month) {
        return monthlyAttendanceSummary(employeeId, year, month);
    }
}