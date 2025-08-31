package com.systech.nexus.graphql.input;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDateTime;

/**
 * GraphQL Input type for updating attendance records
 * Corresponds to UpdateAttendanceInput in GraphQL schema
 */
public class UpdateAttendanceInput {

    @NotNull(message = "Check-in time is required")
    @PastOrPresent(message = "Check-in time cannot be in the future")
    private LocalDateTime checkInTime;

    @PastOrPresent(message = "Check-out time cannot be in the future")
    private LocalDateTime checkOutTime;

    @NotNull(message = "Status is required")
    @Pattern(regexp = "^(PRESENT|ABSENT|LATE|HALF_DAY)$", message = "Status must be one of: PRESENT, ABSENT, LATE, HALF_DAY")
    private String status;

    // Default constructor
    public UpdateAttendanceInput() {}

    // Constructor for tests
    public UpdateAttendanceInput(LocalDateTime checkInTime, LocalDateTime checkOutTime, String status) {
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
        this.status = status;
    }

    // Getters and Setters
    public LocalDateTime getCheckInTime() {
        return checkInTime;
    }

    public void setCheckInTime(LocalDateTime checkInTime) {
        this.checkInTime = checkInTime;
    }

    public LocalDateTime getCheckOutTime() {
        return checkOutTime;
    }

    public void setCheckOutTime(LocalDateTime checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}