package com.systech.nexus.graphql.resolver;

import com.systech.nexus.leave.entity.LeaveType;
import com.systech.nexus.leave.service.LeaveTypeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

/**
 * TDD Tests for LeaveTypeResolver - RED Phase
 * These tests will initially fail because LeaveTypeResolver doesn't exist yet
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("LeaveTypeResolver TDD Tests - RED Phase")
class LeaveTypeResolverTest {

    @Mock
    private LeaveTypeService leaveTypeService;

    private LeaveTypeResolver leaveTypeResolver;

    private LeaveType testLeaveType;
    private UUID testId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        
        testLeaveType = new LeaveType("Annual Leave", "ANNUAL", 21, true);
        testLeaveType.setId(testId);
        testLeaveType.setIsActive(true);
        testLeaveType.setDescription("Annual vacation leave");
        testLeaveType.setCarryForwardAllowed(true);
        testLeaveType.setMaxCarryForwardDays(5);
        testLeaveType.setRequiresMedicalCertificate(false);
        
        // This will fail initially because LeaveTypeResolver doesn't exist yet
        leaveTypeResolver = new LeaveTypeResolver(leaveTypeService);
    }

    @Nested
    @DisplayName("Query Resolver Tests")
    class QueryResolverTests {

        @Test
        @DisplayName("Should get all leave types")
        void shouldGetAllLeaveTypes() {
            // Given
            List<LeaveType> expectedLeaveTypes = List.of(testLeaveType);
            given(leaveTypeService.getAllActiveLeaveTypes()).willReturn(expectedLeaveTypes);

            // When - This will fail initially because getLeaveTypes() method doesn't exist
            List<LeaveType> result = leaveTypeResolver.getLeaveTypes();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(testLeaveType);
            verify(leaveTypeService).getAllActiveLeaveTypes();
        }

        @Test
        @DisplayName("Should get leave type by ID")
        void shouldGetLeaveTypeById() {
            // Given
            given(leaveTypeService.getLeaveTypeById(testId)).willReturn(Optional.of(testLeaveType));

            // When - This will fail initially because getLeaveType() method doesn't exist
            LeaveType result = leaveTypeResolver.getLeaveType(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testLeaveType);
            verify(leaveTypeService).getLeaveTypeById(testId);
        }

        @Test
        @DisplayName("Should return null when leave type not found by ID")
        void shouldReturnNullWhenLeaveTypeNotFoundById() {
            // Given
            given(leaveTypeService.getLeaveTypeById(testId)).willReturn(Optional.empty());

            // When
            LeaveType result = leaveTypeResolver.getLeaveType(testId);

            // Then
            assertThat(result).isNull();
            verify(leaveTypeService).getLeaveTypeById(testId);
        }

        @Test
        @DisplayName("Should get leave type by code")
        void shouldGetLeaveTypeByCode() {
            // Given
            String code = "ANNUAL";
            given(leaveTypeService.getLeaveTypeByCode(code)).willReturn(Optional.of(testLeaveType));

            // When - This will fail initially because getLeaveTypeByCode() method doesn't exist
            LeaveType result = leaveTypeResolver.getLeaveTypeByCode(code);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testLeaveType);
            verify(leaveTypeService).getLeaveTypeByCode(code);
        }

        @Test
        @DisplayName("Should get paid leave types")
        void shouldGetPaidLeaveTypes() {
            // Given
            List<LeaveType> paidLeaveTypes = List.of(testLeaveType);
            given(leaveTypeService.getPaidLeaveTypes()).willReturn(paidLeaveTypes);

            // When - This will fail initially because getPaidLeaveTypes() method doesn't exist
            List<LeaveType> result = leaveTypeResolver.getPaidLeaveTypes();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getIsPaid()).isTrue();
            verify(leaveTypeService).getPaidLeaveTypes();
        }

        @Test
        @DisplayName("Should get unpaid leave types")
        void shouldGetUnpaidLeaveTypes() {
            // Given
            LeaveType unpaidLeave = new LeaveType("Unpaid Leave", "UNPAID", null, false);
            List<LeaveType> unpaidLeaveTypes = List.of(unpaidLeave);
            given(leaveTypeService.getUnpaidLeaveTypes()).willReturn(unpaidLeaveTypes);

            // When - This will fail initially because getUnpaidLeaveTypes() method doesn't exist
            List<LeaveType> result = leaveTypeResolver.getUnpaidLeaveTypes();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getIsPaid()).isFalse();
            verify(leaveTypeService).getUnpaidLeaveTypes();
        }
    }

    @Nested
    @DisplayName("Mutation Resolver Tests")
    class MutationResolverTests {

        @Test
        @DisplayName("Should create leave type")
        void shouldCreateLeaveType() {
            // Given
            CreateLeaveTypeInput input = new CreateLeaveTypeInput("Sick Leave", "SICK", "Medical leave", 
                12, false, null, true, true);
            given(leaveTypeService.createLeaveType(
                input.getName(), input.getCode(), input.getDescription(), 
                input.getMaxDaysPerYear(), input.getIsPaid()
            )).willReturn(testLeaveType);

            // When - This will fail initially because createLeaveType() method doesn't exist
            LeaveType result = leaveTypeResolver.createLeaveType(input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testLeaveType);
            verify(leaveTypeService).createLeaveType(
                input.getName(), input.getCode(), input.getDescription(), 
                input.getMaxDaysPerYear(), input.getIsPaid()
            );
        }

        @Test
        @DisplayName("Should update leave type")
        void shouldUpdateLeaveType() {
            // Given
            UpdateLeaveTypeInput input = new UpdateLeaveTypeInput("Annual Leave Updated", "ANNUAL", 
                "Updated annual leave", 22, true, 7, false, true);
            given(leaveTypeService.updateLeaveType(
                testId, input.getName(), input.getCode(), input.getDescription(),
                input.getMaxDaysPerYear(), input.getCarryForwardAllowed(),
                input.getMaxCarryForwardDays(), input.getRequiresMedicalCertificate(),
                input.getIsPaid()
            )).willReturn(testLeaveType);

            // When - This will fail initially because updateLeaveType() method doesn't exist
            LeaveType result = leaveTypeResolver.updateLeaveType(testId, input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testLeaveType);
            verify(leaveTypeService).updateLeaveType(
                testId, input.getName(), input.getCode(), input.getDescription(),
                input.getMaxDaysPerYear(), input.getCarryForwardAllowed(),
                input.getMaxCarryForwardDays(), input.getRequiresMedicalCertificate(),
                input.getIsPaid()
            );
        }

        @Test
        @DisplayName("Should deactivate leave type")
        void shouldDeactivateLeaveType() {
            // Given
            doNothing().when(leaveTypeService).deactivateLeaveType(testId);

            // When - This will fail initially because deactivateLeaveType() method doesn't exist
            Boolean result = leaveTypeResolver.deactivateLeaveType(testId);

            // Then
            assertThat(result).isTrue();
            verify(leaveTypeService).deactivateLeaveType(testId);
        }

        @Test
        @DisplayName("Should activate leave type")
        void shouldActivateLeaveType() {
            // Given
            doNothing().when(leaveTypeService).activateLeaveType(testId);

            // When - This will fail initially because activateLeaveType() method doesn't exist
            Boolean result = leaveTypeResolver.activateLeaveType(testId);

            // Then
            assertThat(result).isTrue();
            verify(leaveTypeService).activateLeaveType(testId);
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should handle leave type with null max days")
        void shouldHandleLeaveTypeWithNullMaxDays() {
            // Given
            LeaveType unlimitedLeave = new LeaveType("Unlimited Leave", "UNLIMITED", null, true);
            given(leaveTypeService.getLeaveTypeById(testId)).willReturn(Optional.of(unlimitedLeave));

            // When
            LeaveType result = leaveTypeResolver.getLeaveType(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getMaxDaysPerYear()).isNull();
        }

        @Test
        @DisplayName("Should handle service exceptions gracefully")
        void shouldHandleServiceExceptionsGracefully() {
            // Given
            given(leaveTypeService.getLeaveTypeById(testId)).willThrow(new RuntimeException("Database error"));

            // When & Then - Should propagate the exception
            assertThatThrownBy(() -> leaveTypeResolver.getLeaveType(testId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");
        }
    }

    /**
     * Input classes for testing - these will need to be created
     */
    public static class CreateLeaveTypeInput {
        private String name;
        private String code;
        private String description;
        private Integer maxDaysPerYear;
        private Boolean carryForwardAllowed;
        private Integer maxCarryForwardDays;
        private Boolean requiresMedicalCertificate;
        private Boolean isPaid;

        public CreateLeaveTypeInput(String name, String code, String description, Integer maxDaysPerYear,
                                   Boolean carryForwardAllowed, Integer maxCarryForwardDays,
                                   Boolean requiresMedicalCertificate, Boolean isPaid) {
            this.name = name;
            this.code = code;
            this.description = description;
            this.maxDaysPerYear = maxDaysPerYear;
            this.carryForwardAllowed = carryForwardAllowed;
            this.maxCarryForwardDays = maxCarryForwardDays;
            this.requiresMedicalCertificate = requiresMedicalCertificate;
            this.isPaid = isPaid;
        }

        // Getters
        public String getName() { return name; }
        public String getCode() { return code; }
        public String getDescription() { return description; }
        public Integer getMaxDaysPerYear() { return maxDaysPerYear; }
        public Boolean getCarryForwardAllowed() { return carryForwardAllowed; }
        public Integer getMaxCarryForwardDays() { return maxCarryForwardDays; }
        public Boolean getRequiresMedicalCertificate() { return requiresMedicalCertificate; }
        public Boolean getIsPaid() { return isPaid; }
    }

    public static class UpdateLeaveTypeInput {
        private String name;
        private String code;
        private String description;
        private Integer maxDaysPerYear;
        private Boolean carryForwardAllowed;
        private Integer maxCarryForwardDays;
        private Boolean requiresMedicalCertificate;
        private Boolean isPaid;

        public UpdateLeaveTypeInput(String name, String code, String description, Integer maxDaysPerYear,
                                   Boolean carryForwardAllowed, Integer maxCarryForwardDays,
                                   Boolean requiresMedicalCertificate, Boolean isPaid) {
            this.name = name;
            this.code = code;
            this.description = description;
            this.maxDaysPerYear = maxDaysPerYear;
            this.carryForwardAllowed = carryForwardAllowed;
            this.maxCarryForwardDays = maxCarryForwardDays;
            this.requiresMedicalCertificate = requiresMedicalCertificate;
            this.isPaid = isPaid;
        }

        // Getters
        public String getName() { return name; }
        public String getCode() { return code; }
        public String getDescription() { return description; }
        public Integer getMaxDaysPerYear() { return maxDaysPerYear; }
        public Boolean getCarryForwardAllowed() { return carryForwardAllowed; }
        public Integer getMaxCarryForwardDays() { return maxCarryForwardDays; }
        public Boolean getRequiresMedicalCertificate() { return requiresMedicalCertificate; }
        public Boolean getIsPaid() { return isPaid; }
    }
}