package com.systech.nexus.graphql.input;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * GraphQL Input type for creating attendance records
 * Corresponds to CreateAttendanceInput in GraphQL schema
 */
public class CreateAttendanceInput {

    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @NotNull(message = "Attendance date is required")
    @PastOrPresent(message = "Attendance date cannot be in the future")
    private LocalDate attendanceDate;

    @NotNull(message = "Check-in time is required")
    @PastOrPresent(message = "Check-in time cannot be in the future")
    private LocalDateTime checkInTime;

    @NotNull(message = "Status is required")
    @Pattern(regexp = "^(PRESENT|ABSENT|LATE|HALF_DAY)$", message = "Status must be one of: PRESENT, ABSENT, LATE, HALF_DAY")
    private String status;

    // Default constructor
    public CreateAttendanceInput() {}

    // Constructor for tests
    public CreateAttendanceInput(UUID employeeId, LocalDate attendanceDate, 
                                LocalDateTime checkInTime, String status) {
        this.employeeId = employeeId;
        this.attendanceDate = attendanceDate;
        this.checkInTime = checkInTime;
        this.status = status;
    }

    // Getters and Setters
    public UUID getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(UUID employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}