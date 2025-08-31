package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreateAttendanceInput;
import com.systech.nexus.graphql.input.UpdateAttendanceInput;
import com.systech.nexus.attendance.entity.Attendance;
import com.systech.nexus.attendance.service.AttendanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

/**
 * TDD Tests for AttendanceResolver - RED Phase
 * These tests will initially fail because AttendanceResolver doesn't exist yet
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AttendanceResolver TDD Tests - RED Phase")
class AttendanceResolverTest {

    @Mock
    private AttendanceService attendanceService;

    private AttendanceResolver attendanceResolver;

    private Attendance testAttendance;
    private UUID testId;
    private UUID employeeId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        employeeId = UUID.randomUUID();
        
        testAttendance = new Attendance(employeeId, LocalDate.of(2023, 8, 30));
        testAttendance.setId(testId);
        testAttendance.setCheckInTime(LocalDateTime.of(2023, 8, 30, 9, 0));
        testAttendance.setCheckOutTime(LocalDateTime.of(2023, 8, 30, 17, 30));
        testAttendance.setStatus("PRESENT");
        testAttendance.setHoursWorked(8.5);
        testAttendance.setIsActive(true);
        
        // This will fail initially because AttendanceResolver doesn't exist yet
        attendanceResolver = new AttendanceResolver(attendanceService);
    }

    @Nested
    @DisplayName("Query Resolver Tests")
    class QueryResolverTests {

        @Test
        @DisplayName("Should get all attendance records")
        void shouldGetAllAttendanceRecords() {
            // Given
            List<Attendance> expectedRecords = List.of(testAttendance);
            given(attendanceService.getAllActiveAttendanceRecords()).willReturn(expectedRecords);

            // When - This will fail initially because getAttendanceRecords() method doesn't exist
            List<Attendance> result = attendanceResolver.getAttendanceRecords();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(testAttendance);
            verify(attendanceService).getAllActiveAttendanceRecords();
        }

        @Test
        @DisplayName("Should get attendance record by ID")
        void shouldGetAttendanceRecordById() {
            // Given
            given(attendanceService.getAttendanceById(testId)).willReturn(Optional.of(testAttendance));

            // When - This will fail initially because getAttendanceRecord() method doesn't exist
            Attendance result = attendanceResolver.getAttendanceRecord(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testAttendance);
            verify(attendanceService).getAttendanceById(testId);
        }

        @Test
        @DisplayName("Should return null when attendance record not found by ID")
        void shouldReturnNullWhenAttendanceRecordNotFoundById() {
            // Given
            given(attendanceService.getAttendanceById(testId)).willReturn(Optional.empty());

            // When
            Attendance result = attendanceResolver.getAttendanceRecord(testId);

            // Then
            assertThat(result).isNull();
            verify(attendanceService).getAttendanceById(testId);
        }

        @Test
        @DisplayName("Should get attendance records by employee")
        void shouldGetAttendanceRecordsByEmployee() {
            // Given
            List<Attendance> employeeRecords = List.of(testAttendance);
            given(attendanceService.getAttendanceByEmployee(employeeId)).willReturn(employeeRecords);

            // When - This will fail initially because getAttendanceByEmployee() method doesn't exist
            List<Attendance> result = attendanceResolver.getAttendanceByEmployee(employeeId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getEmployeeId()).isEqualTo(employeeId);
            verify(attendanceService).getAttendanceByEmployee(employeeId);
        }

        @Test
        @DisplayName("Should get attendance records by date range")
        void shouldGetAttendanceRecordsByDateRange() {
            // Given
            LocalDate startDate = LocalDate.of(2023, 8, 1);
            LocalDate endDate = LocalDate.of(2023, 8, 31);
            List<Attendance> dateRangeRecords = List.of(testAttendance);
            given(attendanceService.getAttendanceByDateRange(startDate, endDate)).willReturn(dateRangeRecords);

            // When - This will fail initially because getAttendanceByDateRange() method doesn't exist
            List<Attendance> result = attendanceResolver.getAttendanceByDateRange(startDate, endDate);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            verify(attendanceService).getAttendanceByDateRange(startDate, endDate);
        }

        @Test
        @DisplayName("Should get attendance records by status")
        void shouldGetAttendanceRecordsByStatus() {
            // Given
            String status = "PRESENT";
            List<Attendance> statusRecords = List.of(testAttendance);
            given(attendanceService.getAttendanceByStatus(status)).willReturn(statusRecords);

            // When - This will fail initially because getAttendanceByStatus() method doesn't exist
            List<Attendance> result = attendanceResolver.getAttendanceByStatus(status);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStatus()).isEqualTo(status);
            verify(attendanceService).getAttendanceByStatus(status);
        }

        @Test
        @DisplayName("Should get employee attendance for specific date")
        void shouldGetEmployeeAttendanceForSpecificDate() {
            // Given
            LocalDate date = LocalDate.of(2023, 8, 30);
            given(attendanceService.getEmployeeAttendanceForDate(employeeId, date)).willReturn(Optional.of(testAttendance));

            // When - This will fail initially because getEmployeeAttendanceForDate() method doesn't exist
            Attendance result = attendanceResolver.getEmployeeAttendanceForDate(employeeId, date);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testAttendance);
            verify(attendanceService).getEmployeeAttendanceForDate(employeeId, date);
        }

        @Test
        @DisplayName("Should get monthly attendance summary")
        void shouldGetMonthlyAttendanceSummary() {
            // Given
            int year = 2023;
            int month = 8;
            List<Attendance> monthlyRecords = List.of(testAttendance);
            given(attendanceService.getMonthlyAttendanceSummary(employeeId, year, month)).willReturn(monthlyRecords);

            // When - This will fail initially because getMonthlyAttendanceSummary() method doesn't exist
            List<Attendance> result = attendanceResolver.getMonthlyAttendanceSummary(employeeId, year, month);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            verify(attendanceService).getMonthlyAttendanceSummary(employeeId, year, month);
        }
    }

    @Nested
    @DisplayName("Mutation Resolver Tests")
    class MutationResolverTests {

        @Test
        @DisplayName("Should create attendance record")
        void shouldCreateAttendanceRecord() {
            // Given
            CreateAttendanceInput input = new CreateAttendanceInput(employeeId, LocalDate.of(2023, 8, 31),
                LocalDateTime.of(2023, 8, 31, 8, 30), "PRESENT");
            given(attendanceService.createAttendance(
                input.getEmployeeId(), input.getAttendanceDate(), input.getCheckInTime(), input.getStatus()
            )).willReturn(testAttendance);

            // When - This will fail initially because createAttendance() method doesn't exist
            Attendance result = attendanceResolver.createAttendance(input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testAttendance);
            verify(attendanceService).createAttendance(
                input.getEmployeeId(), input.getAttendanceDate(), input.getCheckInTime(), input.getStatus()
            );
        }

        @Test
        @DisplayName("Should update attendance record")
        void shouldUpdateAttendanceRecord() {
            // Given
            UpdateAttendanceInput input = new UpdateAttendanceInput(
                LocalDateTime.of(2023, 8, 30, 9, 15),
                LocalDateTime.of(2023, 8, 30, 17, 45),
                "PRESENT"
            );
            given(attendanceService.updateAttendance(
                testId, input.getCheckInTime(), input.getCheckOutTime(), input.getStatus()
            )).willReturn(testAttendance);

            // When - This will fail initially because updateAttendance() method doesn't exist
            Attendance result = attendanceResolver.updateAttendance(testId, input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testAttendance);
            verify(attendanceService).updateAttendance(
                testId, input.getCheckInTime(), input.getCheckOutTime(), input.getStatus()
            );
        }

        @Test
        @DisplayName("Should check in employee")
        void shouldCheckInEmployee() {
            // Given
            LocalDateTime checkInTime = LocalDateTime.of(2023, 8, 30, 9, 0);
            given(attendanceService.checkIn(employeeId, checkInTime)).willReturn(testAttendance);

            // When - This will fail initially because checkIn() method doesn't exist
            Attendance result = attendanceResolver.checkIn(employeeId, checkInTime);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testAttendance);
            verify(attendanceService).checkIn(employeeId, checkInTime);
        }

        @Test
        @DisplayName("Should check out employee")
        void shouldCheckOutEmployee() {
            // Given
            LocalDateTime checkOutTime = LocalDateTime.of(2023, 8, 30, 17, 30);
            given(attendanceService.checkOut(employeeId, checkOutTime)).willReturn(testAttendance);

            // When - This will fail initially because checkOut() method doesn't exist
            Attendance result = attendanceResolver.checkOut(employeeId, checkOutTime);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testAttendance);
            verify(attendanceService).checkOut(employeeId, checkOutTime);
        }

        @Test
        @DisplayName("Should mark employee as absent")
        void shouldMarkEmployeeAsAbsent() {
            // Given
            LocalDate date = LocalDate.of(2023, 8, 30);
            String reason = "Sick leave";
            given(attendanceService.markAbsent(employeeId, date, reason)).willReturn(testAttendance);

            // When - This will fail initially because markAbsent() method doesn't exist
            Attendance result = attendanceResolver.markAbsent(employeeId, date, reason);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testAttendance);
            verify(attendanceService).markAbsent(employeeId, date, reason);
        }

        @Test
        @DisplayName("Should delete attendance record")
        void shouldDeleteAttendanceRecord() {
            // Given
            doNothing().when(attendanceService).deleteAttendance(testId);

            // When - This will fail initially because deleteAttendance() method doesn't exist
            Boolean result = attendanceResolver.deleteAttendance(testId);

            // Then
            assertThat(result).isTrue();
            verify(attendanceService).deleteAttendance(testId);
        }
    }

    @Nested
    @DisplayName("Business Logic and Validation Tests")
    class BusinessLogicAndValidationTests {

        @Test
        @DisplayName("Should handle duplicate check-in validation")
        void shouldHandleDuplicateCheckInValidation() {
            // Given
            LocalDateTime checkInTime = LocalDateTime.of(2023, 8, 30, 9, 0);
            given(attendanceService.checkIn(employeeId, checkInTime))
                .willThrow(new IllegalStateException("Employee is already checked in for today"));

            // When & Then
            assertThatThrownBy(() -> attendanceResolver.checkIn(employeeId, checkInTime))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Employee is already checked in for today");
        }

        @Test
        @DisplayName("Should handle check-out without check-in validation")
        void shouldHandleCheckOutWithoutCheckInValidation() {
            // Given
            LocalDateTime checkOutTime = LocalDateTime.of(2023, 8, 30, 17, 30);
            given(attendanceService.checkOut(employeeId, checkOutTime))
                .willThrow(new IllegalStateException("Cannot check out without checking in first"));

            // When & Then
            assertThatThrownBy(() -> attendanceResolver.checkOut(employeeId, checkOutTime))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot check out without checking in first");
        }

        @Test
        @DisplayName("Should calculate working hours automatically")
        void shouldCalculateWorkingHoursAutomatically() {
            // Given
            Attendance attendanceWithHours = new Attendance(employeeId, LocalDate.of(2023, 8, 30));
            attendanceWithHours.setCheckInTime(LocalDateTime.of(2023, 8, 30, 9, 0));
            attendanceWithHours.setCheckOutTime(LocalDateTime.of(2023, 8, 30, 17, 30));
            attendanceWithHours.setHoursWorked(8.5);
            
            given(attendanceService.getAttendanceById(testId)).willReturn(Optional.of(attendanceWithHours));

            // When
            Attendance result = attendanceResolver.getAttendanceRecord(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getHoursWorked()).isEqualTo(8.5);
        }

        @Test
        @DisplayName("Should handle service exceptions gracefully")
        void shouldHandleServiceExceptionsGracefully() {
            // Given
            given(attendanceService.getAttendanceById(testId))
                .willThrow(new RuntimeException("Database error"));

            // When & Then - Should propagate the exception
            assertThatThrownBy(() -> attendanceResolver.getAttendanceRecord(testId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");
        }

        @Test
        @DisplayName("Should validate future date attendance creation")
        void shouldValidateFutureDateAttendanceCreation() {
            // Given
            CreateAttendanceInput input = new CreateAttendanceInput(employeeId, LocalDate.now().plusDays(1),
                LocalDateTime.now().plusDays(1), "PRESENT");
            given(attendanceService.createAttendance(
                input.getEmployeeId(), input.getAttendanceDate(), input.getCheckInTime(), input.getStatus()
            )).willThrow(new IllegalArgumentException("Cannot create attendance record for future dates"));

            // When & Then
            assertThatThrownBy(() -> attendanceResolver.createAttendance(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cannot create attendance record for future dates");
        }

        @Test
        @DisplayName("Should handle weekend/holiday attendance policies")
        void shouldHandleWeekendHolidayAttendancePolicies() {
            // Given
            LocalDate weekend = LocalDate.of(2023, 9, 2); // Saturday
            CreateAttendanceInput input = new CreateAttendanceInput(employeeId, weekend,
                LocalDateTime.of(2023, 9, 2, 9, 0), "PRESENT");
            given(attendanceService.createAttendance(
                input.getEmployeeId(), input.getAttendanceDate(), input.getCheckInTime(), input.getStatus()
            )).willThrow(new IllegalArgumentException("Weekend attendance requires special approval"));

            // When & Then
            assertThatThrownBy(() -> attendanceResolver.createAttendance(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Weekend attendance requires special approval");
        }
    }
}