package com.systech.nexus.graphql.input;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * GraphQL Input type for approving/rejecting leave requests
 * Corresponds to ApproveLeaveRequestInput in GraphQL schema
 */
public class ApproveLeaveRequestInput {

    @NotNull(message = "Approver ID is required")
    private UUID approverId;

    @Size(max = 500, message = "Approver comments must not exceed 500 characters")
    private String approverComments;

    // Default constructor
    public ApproveLeaveRequestInput() {}

    // Constructor for tests
    public ApproveLeaveRequestInput(UUID approverId, String approverComments) {
        this.approverId = approverId;
        this.approverComments = approverComments;
    }

    // Getters and Setters
    public UUID getApproverId() {
        return approverId;
    }

    public void setApproverId(UUID approverId) {
        this.approverId = approverId;
    }

    public String getApproverComments() {
        return approverComments;
    }

    public void setApproverComments(String approverComments) {
        this.approverComments = approverComments;
    }
}