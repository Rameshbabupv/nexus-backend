package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.ApproveLeaveRequestInput;
import com.systech.nexus.graphql.input.CreateLeaveRequestInput;
import com.systech.nexus.graphql.input.UpdateLeaveRequestInput;
import com.systech.nexus.leave.entity.LeaveRequest;
import com.systech.nexus.leave.service.LeaveRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * GraphQL Resolver for LeaveRequest operations
 * Implementation following TDD approach - minimal code to pass tests
 */
@Controller
public class LeaveRequestResolver {

    private final LeaveRequestService leaveRequestService;

    @Autowired
    public LeaveRequestResolver(LeaveRequestService leaveRequestService) {
        this.leaveRequestService = leaveRequestService;
    }

    /**
     * Get all leave requests query
     */
    @QueryMapping
    public List<LeaveRequest> leaveRequests() {
        return leaveRequestService.getAllLeaveRequests();
    }

    /**
     * Get leave request by ID query
     */
    @QueryMapping
    public LeaveRequest leaveRequest(@Argument UUID id) {
        return leaveRequestService.getLeaveRequestById(id).orElse(null);
    }

    /**
     * Get leave requests by employee query
     */
    @QueryMapping
    public List<LeaveRequest> leaveRequestsByEmployee(@Argument UUID employeeId) {
        return leaveRequestService.getLeaveRequestsByEmployee(employeeId);
    }

    /**
     * Get leave requests by status query
     */
    @QueryMapping
    public List<LeaveRequest> leaveRequestsByStatus(@Argument String status) {
        return leaveRequestService.getLeaveRequestsByStatus(status);
    }

    /**
     * Get leave requests by date range query
     */
    @QueryMapping
    public List<LeaveRequest> leaveRequestsByDateRange(@Argument LocalDate startDate, @Argument LocalDate endDate) {
        return leaveRequestService.getLeaveRequestsByDateRange(startDate, endDate);
    }

    /**
     * Get pending approval requests for manager query
     */
    @QueryMapping
    public List<LeaveRequest> pendingApprovalRequests(@Argument UUID managerId) {
        return leaveRequestService.getPendingApprovalRequests(managerId);
    }

    /**
     * Create leave request mutation
     */
    @MutationMapping
    public LeaveRequest createLeaveRequest(@Argument CreateLeaveRequestInput input) {
        return leaveRequestService.createLeaveRequest(
            input.getEmployeeId(),
            input.getLeaveTypeId(),
            input.getStartDate(),
            input.getEndDate(),
            input.getReason()
        );
    }

    /**
     * Update leave request mutation
     */
    @MutationMapping
    public LeaveRequest updateLeaveRequest(@Argument UUID id, @Argument UpdateLeaveRequestInput input) {
        return leaveRequestService.updateLeaveRequest(
            id,
            input.getLeaveTypeId(),
            input.getStartDate(),
            input.getEndDate(),
            input.getReason()
        );
    }

    /**
     * Approve leave request mutation
     */
    @MutationMapping
    public LeaveRequest approveLeaveRequest(@Argument UUID id, @Argument ApproveLeaveRequestInput input) {
        return leaveRequestService.approveLeaveRequest(
            id,
            input.getApproverId(),
            input.getApproverComments()
        );
    }

    /**
     * Reject leave request mutation
     */
    @MutationMapping
    public LeaveRequest rejectLeaveRequest(@Argument UUID id, @Argument ApproveLeaveRequestInput input) {
        return leaveRequestService.rejectLeaveRequest(
            id,
            input.getApproverId(),
            input.getApproverComments()
        );
    }

    /**
     * Cancel leave request mutation
     */
    @MutationMapping
    public LeaveRequest cancelLeaveRequest(@Argument UUID id, @Argument String cancelReason) {
        return leaveRequestService.cancelLeaveRequest(id, cancelReason);
    }

    // Helper methods for tests
    public List<LeaveRequest> getLeaveRequests() {
        return leaveRequests();
    }

    public LeaveRequest getLeaveRequest(UUID id) {
        return leaveRequest(id);
    }

    public List<LeaveRequest> getLeaveRequestsByEmployee(UUID employeeId) {
        return leaveRequestsByEmployee(employeeId);
    }

    public List<LeaveRequest> getLeaveRequestsByStatus(String status) {
        return leaveRequestsByStatus(status);
    }

    public List<LeaveRequest> getLeaveRequestsByDateRange(LocalDate startDate, LocalDate endDate) {
        return leaveRequestsByDateRange(startDate, endDate);
    }

    public List<LeaveRequest> getPendingApprovalRequests(UUID managerId) {
        return pendingApprovalRequests(managerId);
    }
}