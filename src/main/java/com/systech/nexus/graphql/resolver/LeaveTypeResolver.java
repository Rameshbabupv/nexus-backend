package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreateLeaveTypeInput;
import com.systech.nexus.graphql.input.UpdateLeaveTypeInput;
import com.systech.nexus.leave.entity.LeaveType;
import com.systech.nexus.leave.service.LeaveTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.UUID;

/**
 * GraphQL Resolver for LeaveType operations
 * Implementation following TDD approach - minimal code to pass tests
 */
@Controller
public class LeaveTypeResolver {

    private final LeaveTypeService leaveTypeService;

    @Autowired
    public LeaveTypeResolver(LeaveTypeService leaveTypeService) {
        this.leaveTypeService = leaveTypeService;
    }

    /**
     * Get all leave types query
     */
    @QueryMapping
    public List<LeaveType> leaveTypes() {
        return leaveTypeService.getAllActiveLeaveTypes();
    }

    /**
     * Get leave type by ID query
     */
    @QueryMapping
    public LeaveType leaveType(@Argument UUID id) {
        return leaveTypeService.getLeaveTypeById(id).orElse(null);
    }

    /**
     * Get leave type by code query
     */
    @QueryMapping
    public LeaveType leaveTypeByCode(@Argument String code) {
        return leaveTypeService.getLeaveTypeByCode(code).orElse(null);
    }

    /**
     * Get paid leave types query
     */
    @QueryMapping
    public List<LeaveType> paidLeaveTypes() {
        return leaveTypeService.getPaidLeaveTypes();
    }

    /**
     * Create leave type mutation
     */
    @MutationMapping
    public LeaveType createLeaveType(@Argument CreateLeaveTypeInput input) {
        return leaveTypeService.createLeaveType(
            input.getName(),
            input.getCode(),
            input.getDescription(),
            input.getMaxDaysPerYear(),
            input.getIsPaid()
        );
    }

    /**
     * Update leave type mutation
     */
    @MutationMapping
    public LeaveType updateLeaveType(@Argument UUID id, @Argument UpdateLeaveTypeInput input) {
        return leaveTypeService.updateLeaveType(
            id,
            input.getName(),
            input.getCode(),
            input.getDescription(),
            input.getMaxDaysPerYear(),
            input.getCarryForwardAllowed(),
            input.getMaxCarryForwardDays(),
            input.getRequiresMedicalCertificate(),
            input.getIsPaid()
        );
    }

    /**
     * Deactivate leave type mutation
     */
    @MutationMapping
    public Boolean deactivateLeaveType(@Argument UUID id) {
        leaveTypeService.deactivateLeaveType(id);
        return true;
    }

    /**
     * Activate leave type mutation
     */
    @MutationMapping
    public Boolean activateLeaveType(@Argument UUID id) {
        leaveTypeService.activateLeaveType(id);
        return true;
    }

    // Helper methods for tests
    public List<LeaveType> getLeaveTypes() {
        return leaveTypes();
    }

    public LeaveType getLeaveType(UUID id) {
        return leaveType(id);
    }

    public LeaveType getLeaveTypeByCode(String code) {
        return leaveTypeByCode(code);
    }

    public List<LeaveType> getPaidLeaveTypes() {
        return paidLeaveTypes();
    }

    public List<LeaveType> getUnpaidLeaveTypes() {
        return leaveTypeService.getUnpaidLeaveTypes();
    }
}