package com.systech.nexus.leave.service;

import com.systech.nexus.leave.entity.LeaveType;
import com.systech.nexus.leave.repository.LeaveTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for LeaveType entity
 * Contains business logic for leave type management
 */
@Service
@Transactional
public class LeaveTypeService {

    private final LeaveTypeRepository leaveTypeRepository;

    @Autowired
    public LeaveTypeService(LeaveTypeRepository leaveTypeRepository) {
        this.leaveTypeRepository = leaveTypeRepository;
    }

    /**
     * Get all active leave types
     */
    @Transactional(readOnly = true)
    public List<LeaveType> getAllActiveLeaveTypes() {
        return leaveTypeRepository.findByIsActiveTrue();
    }

    /**
     * Get leave type by ID
     */
    @Transactional(readOnly = true)
    public Optional<LeaveType> getLeaveTypeById(UUID id) {
        return leaveTypeRepository.findById(id);
    }

    /**
     * Get leave type by code
     */
    @Transactional(readOnly = true)
    public Optional<LeaveType> getLeaveTypeByCode(String code) {
        return leaveTypeRepository.findByCode(code);
    }

    /**
     * Get paid leave types
     */
    @Transactional(readOnly = true)
    public List<LeaveType> getPaidLeaveTypes() {
        return leaveTypeRepository.findByIsPaidTrueAndIsActiveTrue();
    }

    /**
     * Get unpaid leave types
     */
    @Transactional(readOnly = true)
    public List<LeaveType> getUnpaidLeaveTypes() {
        return leaveTypeRepository.findByIsPaidFalseAndIsActiveTrue();
    }

    /**
     * Create new leave type
     */
    public LeaveType createLeaveType(String name, String code, String description, 
                                   Integer maxDaysPerYear, Boolean isPaid) {
        // Validate leave type code uniqueness
        if (leaveTypeRepository.existsByCode(code)) {
            throw new IllegalArgumentException("Leave type with code '" + code + "' already exists");
        }

        // Validate code format
        validateLeaveTypeCode(code);

        LeaveType leaveType = new LeaveType(name, code, maxDaysPerYear, isPaid);
        leaveType.setDescription(description);
        
        return leaveTypeRepository.save(leaveType);
    }

    /**
     * Update leave type
     */
    public LeaveType updateLeaveType(UUID id, String name, String code, String description,
                                   Integer maxDaysPerYear, Boolean carryForwardAllowed,
                                   Integer maxCarryForwardDays, Boolean requiresMedicalCertificate,
                                   Boolean isPaid) {
        LeaveType leaveType = leaveTypeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Leave type not found with id: " + id));

        // Check code uniqueness if code is changed
        if (!leaveType.getCode().equals(code) && leaveTypeRepository.existsByCode(code)) {
            throw new IllegalArgumentException("Leave type with code '" + code + "' already exists");
        }

        // Validate code format
        validateLeaveTypeCode(code);

        leaveType.setName(name);
        leaveType.setCode(code);
        leaveType.setDescription(description);
        leaveType.setMaxDaysPerYear(maxDaysPerYear);
        leaveType.setCarryForwardAllowed(carryForwardAllowed);
        leaveType.setMaxCarryForwardDays(maxCarryForwardDays);
        leaveType.setRequiresMedicalCertificate(requiresMedicalCertificate);
        leaveType.setIsPaid(isPaid);

        return leaveTypeRepository.save(leaveType);
    }

    /**
     * Deactivate leave type
     */
    public void deactivateLeaveType(UUID id) {
        LeaveType leaveType = leaveTypeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Leave type not found with id: " + id));

        // Check if leave type is being used in pending/approved requests
        // This would require a more complex query but for now we'll allow deactivation
        leaveType.setIsActive(false);
        leaveTypeRepository.save(leaveType);
    }

    /**
     * Activate leave type
     */
    public void activateLeaveType(UUID id) {
        LeaveType leaveType = leaveTypeRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Leave type not found with id: " + id));

        leaveType.setIsActive(true);
        leaveTypeRepository.save(leaveType);
    }

    /**
     * Get leave types that require medical certificate
     */
    @Transactional(readOnly = true)
    public List<LeaveType> getLeaveTypesRequiringMedicalCertificate() {
        return leaveTypeRepository.findByRequiresMedicalCertificateTrueAndIsActiveTrue();
    }

    /**
     * Get leave types that allow carry forward
     */
    @Transactional(readOnly = true)
    public List<LeaveType> getLeaveTypesAllowingCarryForward() {
        return leaveTypeRepository.findByCarryForwardAllowedTrueAndIsActiveTrue();
    }

    /**
     * Validate leave type code format
     */
    private void validateLeaveTypeCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Leave type code cannot be empty");
        }

        if (code.length() > 20) {
            throw new IllegalArgumentException("Leave type code cannot exceed 20 characters");
        }

        // Code should be uppercase letters and underscores
        if (!code.matches("^[A-Z_]+$")) {
            throw new IllegalArgumentException("Leave type code must contain only uppercase letters and underscores");
        }
    }

    /**
     * Check if leave type requires medical certificate
     */
    @Transactional(readOnly = true)
    public boolean requiresMedicalCertificate(UUID leaveTypeId) {
        return leaveTypeRepository.findById(leaveTypeId)
            .map(LeaveType::getRequiresMedicalCertificate)
            .orElse(false);
    }

    /**
     * Get maximum allowed days for leave type
     */
    @Transactional(readOnly = true)
    public Integer getMaxAllowedDays(UUID leaveTypeId) {
        return leaveTypeRepository.findById(leaveTypeId)
            .map(LeaveType::getMaxDaysPerYear)
            .orElse(null);
    }

    /**
     * Check if leave type allows carry forward
     */
    @Transactional(readOnly = true)
    public boolean allowsCarryForward(UUID leaveTypeId) {
        return leaveTypeRepository.findById(leaveTypeId)
            .map(LeaveType::getCarryForwardAllowed)
            .orElse(false);
    }
}