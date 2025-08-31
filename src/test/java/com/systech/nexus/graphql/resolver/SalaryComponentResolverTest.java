package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreateSalaryComponentInput;
import com.systech.nexus.graphql.input.UpdateSalaryComponentInput;
import com.systech.nexus.payroll.entity.SalaryComponent;
import com.systech.nexus.payroll.service.SalaryComponentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

/**
 * TDD Tests for SalaryComponentResolver - RED Phase
 * These tests will initially fail because SalaryComponentResolver doesn't exist yet
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SalaryComponentResolver TDD Tests - RED Phase")
class SalaryComponentResolverTest {

    @Mock
    private SalaryComponentService salaryComponentService;

    private SalaryComponentResolver salaryComponentResolver;

    private SalaryComponent testSalaryComponent;
    private UUID testId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        
        testSalaryComponent = new SalaryComponent("Basic Salary", "BASIC", "EARNING", true);
        testSalaryComponent.setId(testId);
        testSalaryComponent.setIsActive(true);
        testSalaryComponent.setIsPercentage(false);
        testSalaryComponent.setDefaultPercentage(null);
        
        // This will fail initially because SalaryComponentResolver doesn't exist yet
        salaryComponentResolver = new SalaryComponentResolver(salaryComponentService);
    }

    @Nested
    @DisplayName("Query Resolver Tests")
    class QueryResolverTests {

        @Test
        @DisplayName("Should get all salary components")
        void shouldGetAllSalaryComponents() {
            // Given
            List<SalaryComponent> expectedComponents = List.of(testSalaryComponent);
            given(salaryComponentService.getAllActiveSalaryComponents()).willReturn(expectedComponents);

            // When - This will fail initially because getSalaryComponents() method doesn't exist
            List<SalaryComponent> result = salaryComponentResolver.getSalaryComponents();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(testSalaryComponent);
            verify(salaryComponentService).getAllActiveSalaryComponents();
        }

        @Test
        @DisplayName("Should get salary component by ID")
        void shouldGetSalaryComponentById() {
            // Given
            given(salaryComponentService.getSalaryComponentById(testId)).willReturn(Optional.of(testSalaryComponent));

            // When - This will fail initially because getSalaryComponent() method doesn't exist
            SalaryComponent result = salaryComponentResolver.getSalaryComponent(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testSalaryComponent);
            verify(salaryComponentService).getSalaryComponentById(testId);
        }

        @Test
        @DisplayName("Should return null when salary component not found by ID")
        void shouldReturnNullWhenSalaryComponentNotFoundById() {
            // Given
            given(salaryComponentService.getSalaryComponentById(testId)).willReturn(Optional.empty());

            // When
            SalaryComponent result = salaryComponentResolver.getSalaryComponent(testId);

            // Then
            assertThat(result).isNull();
            verify(salaryComponentService).getSalaryComponentById(testId);
        }

        @Test
        @DisplayName("Should get salary component by code")
        void shouldGetSalaryComponentByCode() {
            // Given
            String code = "BASIC";
            given(salaryComponentService.getSalaryComponentByCode(code)).willReturn(Optional.of(testSalaryComponent));

            // When - This will fail initially because getSalaryComponentByCode() method doesn't exist
            SalaryComponent result = salaryComponentResolver.getSalaryComponentByCode(code);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testSalaryComponent);
            verify(salaryComponentService).getSalaryComponentByCode(code);
        }

        @Test
        @DisplayName("Should get earning components")
        void shouldGetEarningComponents() {
            // Given
            List<SalaryComponent> earningComponents = List.of(testSalaryComponent);
            given(salaryComponentService.getEarningComponents()).willReturn(earningComponents);

            // When - This will fail initially because getEarningComponents() method doesn't exist
            List<SalaryComponent> result = salaryComponentResolver.getEarningComponents();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getComponentType()).isEqualTo("EARNING");
            verify(salaryComponentService).getEarningComponents();
        }

        @Test
        @DisplayName("Should get deduction components")
        void shouldGetDeductionComponents() {
            // Given
            SalaryComponent deductionComponent = new SalaryComponent("Provident Fund", "PF", "DEDUCTION", false);
            List<SalaryComponent> deductionComponents = List.of(deductionComponent);
            given(salaryComponentService.getDeductionComponents()).willReturn(deductionComponents);

            // When - This will fail initially because getDeductionComponents() method doesn't exist
            List<SalaryComponent> result = salaryComponentResolver.getDeductionComponents();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getComponentType()).isEqualTo("DEDUCTION");
            verify(salaryComponentService).getDeductionComponents();
        }

        @Test
        @DisplayName("Should get taxable components")
        void shouldGetTaxableComponents() {
            // Given
            List<SalaryComponent> taxableComponents = List.of(testSalaryComponent);
            given(salaryComponentService.getTaxableComponents()).willReturn(taxableComponents);

            // When - This will fail initially because getTaxableComponents() method doesn't exist
            List<SalaryComponent> result = salaryComponentResolver.getTaxableComponents();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getIsTaxable()).isTrue();
            verify(salaryComponentService).getTaxableComponents();
        }
    }

    @Nested
    @DisplayName("Mutation Resolver Tests")
    class MutationResolverTests {

        @Test
        @DisplayName("Should create salary component")
        void shouldCreateSalaryComponent() {
            // Given
            CreateSalaryComponentInput input = new CreateSalaryComponentInput("House Rent Allowance", "HRA", 
                "EARNING", true, true, new BigDecimal("50.00"));
            given(salaryComponentService.createSalaryComponent(
                input.getName(), input.getCode(), input.getComponentType(),
                input.getIsTaxable(), input.getIsPercentage(), input.getDefaultPercentage()
            )).willReturn(testSalaryComponent);

            // When - This will fail initially because createSalaryComponent() method doesn't exist
            SalaryComponent result = salaryComponentResolver.createSalaryComponent(input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testSalaryComponent);
            verify(salaryComponentService).createSalaryComponent(
                input.getName(), input.getCode(), input.getComponentType(),
                input.getIsTaxable(), input.getIsPercentage(), input.getDefaultPercentage()
            );
        }

        @Test
        @DisplayName("Should update salary component")
        void shouldUpdateSalaryComponent() {
            // Given
            UpdateSalaryComponentInput input = new UpdateSalaryComponentInput("Basic Salary Updated", "BASIC", 
                "EARNING", true, false, null);
            given(salaryComponentService.updateSalaryComponent(
                testId, input.getName(), input.getCode(), input.getComponentType(),
                input.getIsTaxable(), input.getIsPercentage(), input.getDefaultPercentage()
            )).willReturn(testSalaryComponent);

            // When - This will fail initially because updateSalaryComponent() method doesn't exist
            SalaryComponent result = salaryComponentResolver.updateSalaryComponent(testId, input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testSalaryComponent);
            verify(salaryComponentService).updateSalaryComponent(
                testId, input.getName(), input.getCode(), input.getComponentType(),
                input.getIsTaxable(), input.getIsPercentage(), input.getDefaultPercentage()
            );
        }

        @Test
        @DisplayName("Should deactivate salary component")
        void shouldDeactivateSalaryComponent() {
            // Given
            doNothing().when(salaryComponentService).deactivateSalaryComponent(testId);

            // When - This will fail initially because deactivateSalaryComponent() method doesn't exist
            Boolean result = salaryComponentResolver.deactivateSalaryComponent(testId);

            // Then
            assertThat(result).isTrue();
            verify(salaryComponentService).deactivateSalaryComponent(testId);
        }

        @Test
        @DisplayName("Should activate salary component")
        void shouldActivateSalaryComponent() {
            // Given
            doNothing().when(salaryComponentService).activateSalaryComponent(testId);

            // When - This will fail initially because activateSalaryComponent() method doesn't exist
            Boolean result = salaryComponentResolver.activateSalaryComponent(testId);

            // Then
            assertThat(result).isTrue();
            verify(salaryComponentService).activateSalaryComponent(testId);
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should handle percentage-based salary component")
        void shouldHandlePercentageBasedSalaryComponent() {
            // Given
            SalaryComponent percentageComponent = new SalaryComponent("HRA", "HRA", "EARNING", true);
            percentageComponent.setIsPercentage(true);
            percentageComponent.setDefaultPercentage(new BigDecimal("50.00"));
            given(salaryComponentService.getSalaryComponentById(testId)).willReturn(Optional.of(percentageComponent));

            // When
            SalaryComponent result = salaryComponentResolver.getSalaryComponent(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getIsPercentage()).isTrue();
            assertThat(result.getDefaultPercentage()).isEqualTo(new BigDecimal("50.00"));
        }

        @Test
        @DisplayName("Should handle fixed amount salary component")
        void shouldHandleFixedAmountSalaryComponent() {
            // Given - testSalaryComponent is already set up as fixed amount
            given(salaryComponentService.getSalaryComponentById(testId)).willReturn(Optional.of(testSalaryComponent));

            // When
            SalaryComponent result = salaryComponentResolver.getSalaryComponent(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getIsPercentage()).isFalse();
            assertThat(result.getDefaultPercentage()).isNull();
        }

        @Test
        @DisplayName("Should handle service exceptions gracefully")
        void shouldHandleServiceExceptionsGracefully() {
            // Given
            given(salaryComponentService.getSalaryComponentById(testId))
                .willThrow(new RuntimeException("Database error"));

            // When & Then - Should propagate the exception
            assertThatThrownBy(() -> salaryComponentResolver.getSalaryComponent(testId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");
        }

        @Test
        @DisplayName("Should validate mandatory components cannot be deactivated")
        void shouldValidateMandatoryComponentsCannotBeDeactivated() {
            // Given
            doThrow(new IllegalStateException("Cannot deactivate mandatory component: BASIC"))
                .when(salaryComponentService).deactivateSalaryComponent(testId);

            // When & Then
            assertThatThrownBy(() -> salaryComponentResolver.deactivateSalaryComponent(testId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot deactivate mandatory component");
        }
    }

}