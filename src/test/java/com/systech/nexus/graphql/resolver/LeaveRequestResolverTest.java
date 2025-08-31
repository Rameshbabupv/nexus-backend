package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreateLeaveRequestInput;
import com.systech.nexus.graphql.input.UpdateLeaveRequestInput;
import com.systech.nexus.graphql.input.ApproveLeaveRequestInput;
import com.systech.nexus.leave.entity.LeaveRequest;
import com.systech.nexus.leave.service.LeaveRequestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

/**
 * TDD Tests for LeaveRequestResolver - RED Phase
 * These tests will initially fail because LeaveRequestResolver doesn't exist yet
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LeaveRequestResolver TDD Tests - RED Phase")
class LeaveRequestResolverTest {

    @Mock
    private LeaveRequestService leaveRequestService;

    private LeaveRequestResolver leaveRequestResolver;

    private LeaveRequest testLeaveRequest;
    private UUID testId;
    private UUID employeeId;
    private UUID leaveTypeId;
    private UUID approverId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        employeeId = UUID.randomUUID();
        leaveTypeId = UUID.randomUUID();
        approverId = UUID.randomUUID();
        
        testLeaveRequest = new LeaveRequest(employeeId, leaveTypeId, 
            LocalDate.of(2023, 9, 1), LocalDate.of(2023, 9, 3), "Vacation with family");
        testLeaveRequest.setId(testId);
        testLeaveRequest.setStatus("PENDING");
        testLeaveRequest.setDaysRequested(3);
        testLeaveRequest.setRequestedAt(LocalDate.now().atStartOfDay());
        
        // This will fail initially because LeaveRequestResolver doesn't exist yet
        leaveRequestResolver = new LeaveRequestResolver(leaveRequestService);
    }

    @Nested
    @DisplayName("Query Resolver Tests")
    class QueryResolverTests {

        @Test
        @DisplayName("Should get all leave requests")
        void shouldGetAllLeaveRequests() {
            // Given
            List<LeaveRequest> expectedRequests = List.of(testLeaveRequest);
            given(leaveRequestService.getAllLeaveRequests()).willReturn(expectedRequests);

            // When - This will fail initially because getLeaveRequests() method doesn't exist
            List<LeaveRequest> result = leaveRequestResolver.getLeaveRequests();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(testLeaveRequest);
            verify(leaveRequestService).getAllLeaveRequests();
        }

        @Test
        @DisplayName("Should get leave request by ID")
        void shouldGetLeaveRequestById() {
            // Given
            given(leaveRequestService.getLeaveRequestById(testId)).willReturn(Optional.of(testLeaveRequest));

            // When - This will fail initially because getLeaveRequest() method doesn't exist
            LeaveRequest result = leaveRequestResolver.getLeaveRequest(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testLeaveRequest);
            verify(leaveRequestService).getLeaveRequestById(testId);
        }

        @Test
        @DisplayName("Should return null when leave request not found by ID")
        void shouldReturnNullWhenLeaveRequestNotFoundById() {
            // Given
            given(leaveRequestService.getLeaveRequestById(testId)).willReturn(Optional.empty());

            // When
            LeaveRequest result = leaveRequestResolver.getLeaveRequest(testId);

            // Then
            assertThat(result).isNull();
            verify(leaveRequestService).getLeaveRequestById(testId);
        }

        @Test
        @DisplayName("Should get leave requests by employee")
        void shouldGetLeaveRequestsByEmployee() {
            // Given
            List<LeaveRequest> employeeRequests = List.of(testLeaveRequest);
            given(leaveRequestService.getLeaveRequestsByEmployee(employeeId)).willReturn(employeeRequests);

            // When - This will fail initially because getLeaveRequestsByEmployee() method doesn't exist
            List<LeaveRequest> result = leaveRequestResolver.getLeaveRequestsByEmployee(employeeId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getEmployeeId()).isEqualTo(employeeId);
            verify(leaveRequestService).getLeaveRequestsByEmployee(employeeId);
        }

        @Test
        @DisplayName("Should get leave requests by status")
        void shouldGetLeaveRequestsByStatus() {
            // Given
            String status = "PENDING";
            List<LeaveRequest> statusRequests = List.of(testLeaveRequest);
            given(leaveRequestService.getLeaveRequestsByStatus(status)).willReturn(statusRequests);

            // When - This will fail initially because getLeaveRequestsByStatus() method doesn't exist
            List<LeaveRequest> result = leaveRequestResolver.getLeaveRequestsByStatus(status);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStatus()).isEqualTo(status);
            verify(leaveRequestService).getLeaveRequestsByStatus(status);
        }

        @Test
        @DisplayName("Should get leave requests by date range")
        void shouldGetLeaveRequestsByDateRange() {
            // Given
            LocalDate startDate = LocalDate.of(2023, 9, 1);
            LocalDate endDate = LocalDate.of(2023, 9, 30);
            List<LeaveRequest> dateRangeRequests = List.of(testLeaveRequest);
            given(leaveRequestService.getLeaveRequestsByDateRange(startDate, endDate)).willReturn(dateRangeRequests);

            // When - This will fail initially because getLeaveRequestsByDateRange() method doesn't exist
            List<LeaveRequest> result = leaveRequestResolver.getLeaveRequestsByDateRange(startDate, endDate);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            verify(leaveRequestService).getLeaveRequestsByDateRange(startDate, endDate);
        }

        @Test
        @DisplayName("Should get pending approval requests for manager")
        void shouldGetPendingApprovalRequestsForManager() {
            // Given
            List<LeaveRequest> pendingRequests = List.of(testLeaveRequest);
            given(leaveRequestService.getPendingApprovalRequests(approverId)).willReturn(pendingRequests);

            // When - This will fail initially because getPendingApprovalRequests() method doesn't exist
            List<LeaveRequest> result = leaveRequestResolver.getPendingApprovalRequests(approverId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            verify(leaveRequestService).getPendingApprovalRequests(approverId);
        }
    }

    @Nested
    @DisplayName("Mutation Resolver Tests")
    class MutationResolverTests {

        @Test
        @DisplayName("Should create leave request")
        void shouldCreateLeaveRequest() {
            // Given
            CreateLeaveRequestInput input = new CreateLeaveRequestInput(employeeId, leaveTypeId,
                LocalDate.of(2023, 10, 1), LocalDate.of(2023, 10, 5), "Medical checkup");
            given(leaveRequestService.createLeaveRequest(
                input.getEmployeeId(), input.getLeaveTypeId(), input.getStartDate(), 
                input.getEndDate(), input.getReason()
            )).willReturn(testLeaveRequest);

            // When - This will fail initially because createLeaveRequest() method doesn't exist
            LeaveRequest result = leaveRequestResolver.createLeaveRequest(input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testLeaveRequest);
            verify(leaveRequestService).createLeaveRequest(
                input.getEmployeeId(), input.getLeaveTypeId(), input.getStartDate(),
                input.getEndDate(), input.getReason()
            );
        }

        @Test
        @DisplayName("Should update leave request")
        void shouldUpdateLeaveRequest() {
            // Given
            UpdateLeaveRequestInput input = new UpdateLeaveRequestInput(leaveTypeId,
                LocalDate.of(2023, 9, 2), LocalDate.of(2023, 9, 4), "Extended vacation");
            given(leaveRequestService.updateLeaveRequest(
                testId, input.getLeaveTypeId(), input.getStartDate(), 
                input.getEndDate(), input.getReason()
            )).willReturn(testLeaveRequest);

            // When - This will fail initially because updateLeaveRequest() method doesn't exist
            LeaveRequest result = leaveRequestResolver.updateLeaveRequest(testId, input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testLeaveRequest);
            verify(leaveRequestService).updateLeaveRequest(
                testId, input.getLeaveTypeId(), input.getStartDate(),
                input.getEndDate(), input.getReason()
            );
        }

        @Test
        @DisplayName("Should approve leave request")
        void shouldApproveLeaveRequest() {
            // Given
            ApproveLeaveRequestInput input = new ApproveLeaveRequestInput(approverId, "Approved for vacation");
            given(leaveRequestService.approveLeaveRequest(
                testId, input.getApproverId(), input.getApproverComments()
            )).willReturn(testLeaveRequest);

            // When - This will fail initially because approveLeaveRequest() method doesn't exist
            LeaveRequest result = leaveRequestResolver.approveLeaveRequest(testId, input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testLeaveRequest);
            verify(leaveRequestService).approveLeaveRequest(
                testId, input.getApproverId(), input.getApproverComments()
            );
        }

        @Test
        @DisplayName("Should reject leave request")
        void shouldRejectLeaveRequest() {
            // Given
            ApproveLeaveRequestInput input = new ApproveLeaveRequestInput(approverId, "Rejected due to team unavailability");
            given(leaveRequestService.rejectLeaveRequest(
                testId, input.getApproverId(), input.getApproverComments()
            )).willReturn(testLeaveRequest);

            // When - This will fail initially because rejectLeaveRequest() method doesn't exist
            LeaveRequest result = leaveRequestResolver.rejectLeaveRequest(testId, input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testLeaveRequest);
            verify(leaveRequestService).rejectLeaveRequest(
                testId, input.getApproverId(), input.getApproverComments()
            );
        }

        @Test
        @DisplayName("Should cancel leave request")
        void shouldCancelLeaveRequest() {
            // Given
            String cancelReason = "Personal emergency resolved";
            given(leaveRequestService.cancelLeaveRequest(testId, cancelReason)).willReturn(testLeaveRequest);

            // When - This will fail initially because cancelLeaveRequest() method doesn't exist
            LeaveRequest result = leaveRequestResolver.cancelLeaveRequest(testId, cancelReason);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testLeaveRequest);
            verify(leaveRequestService).cancelLeaveRequest(testId, cancelReason);
        }
    }

    @Nested
    @DisplayName("Business Logic and Validation Tests")
    class BusinessLogicAndValidationTests {

        @Test
        @DisplayName("Should handle overlapping leave requests validation")
        void shouldHandleOverlappingLeaveRequestsValidation() {
            // Given
            CreateLeaveRequestInput input = new CreateLeaveRequestInput(employeeId, leaveTypeId,
                LocalDate.of(2023, 9, 1), LocalDate.of(2023, 9, 3), "Vacation");
            given(leaveRequestService.createLeaveRequest(
                input.getEmployeeId(), input.getLeaveTypeId(), input.getStartDate(),
                input.getEndDate(), input.getReason()
            )).willThrow(new IllegalArgumentException("Leave request overlaps with existing approved leave"));

            // When & Then
            assertThatThrownBy(() -> leaveRequestResolver.createLeaveRequest(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Leave request overlaps with existing approved leave");
        }

        @Test
        @DisplayName("Should handle insufficient leave balance validation")
        void shouldHandleInsufficientLeaveBalanceValidation() {
            // Given
            CreateLeaveRequestInput input = new CreateLeaveRequestInput(employeeId, leaveTypeId,
                LocalDate.of(2023, 9, 1), LocalDate.of(2023, 9, 10), "Extended vacation");
            given(leaveRequestService.createLeaveRequest(
                input.getEmployeeId(), input.getLeaveTypeId(), input.getStartDate(),
                input.getEndDate(), input.getReason()
            )).willThrow(new IllegalArgumentException("Insufficient leave balance. Requested: 8 days, Available: 5 days"));

            // When & Then
            assertThatThrownBy(() -> leaveRequestResolver.createLeaveRequest(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Insufficient leave balance");
        }

        @Test
        @DisplayName("Should handle service exceptions gracefully")
        void shouldHandleServiceExceptionsGracefully() {
            // Given
            given(leaveRequestService.getLeaveRequestById(testId))
                .willThrow(new RuntimeException("Database error"));

            // When & Then - Should propagate the exception
            assertThatThrownBy(() -> leaveRequestResolver.getLeaveRequest(testId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");
        }

        @Test
        @DisplayName("Should validate unauthorized approval attempt")
        void shouldValidateUnauthorizedApprovalAttempt() {
            // Given
            UUID unauthorizedApproverId = UUID.randomUUID();
            ApproveLeaveRequestInput input = new ApproveLeaveRequestInput(unauthorizedApproverId, "Approving as manager");
            given(leaveRequestService.approveLeaveRequest(
                testId, input.getApproverId(), input.getApproverComments()
            )).willThrow(new SecurityException("User is not authorized to approve this leave request"));

            // When & Then
            assertThatThrownBy(() -> leaveRequestResolver.approveLeaveRequest(testId, input))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("User is not authorized to approve this leave request");
        }
    }
}