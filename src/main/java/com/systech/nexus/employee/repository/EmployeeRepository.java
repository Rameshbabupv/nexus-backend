package com.systech.nexus.employee.repository;

import com.systech.nexus.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Employee entity
 * Extends JpaRepository for basic CRUD operations and defines custom queries
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    
    // Basic finder methods
    List<Employee> findByIsActiveTrue();
    
    Optional<Employee> findByEmployeeCodeIgnoreCase(String employeeCode);
    
    Optional<Employee> findByEmailIgnoreCase(String email);
    
    // Department-based queries
    List<Employee> findByDepartmentIdAndIsActiveTrue(UUID departmentId);
    
    long countByDepartmentIdAndIsActiveTrue(UUID departmentId);
    
    // Role-based queries
    List<Employee> findByRoleIdAndIsActiveTrue(UUID roleId);
    
    // Search queries
    List<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName, String lastName);
    
    @Query("SELECT e FROM Employee e WHERE " +
           "(LOWER(e.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.employeeCode) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "e.isActive = true")
    List<Employee> searchActiveEmployees(@Param("searchTerm") String searchTerm);
    
    // Date range queries
    List<Employee> findByHireDateBetweenAndIsActiveTrue(LocalDate startDate, LocalDate endDate);
    
    List<Employee> findByTerminationDateBetween(LocalDate startDate, LocalDate endDate);
    
    // Salary range queries
    List<Employee> findBySalaryBetweenAndIsActiveTrue(BigDecimal minSalary, BigDecimal maxSalary);
    
    @Query("SELECT AVG(e.salary) FROM Employee e WHERE e.departmentId = :departmentId AND e.isActive = true")
    BigDecimal getAverageSalaryByDepartment(@Param("departmentId") UUID departmentId);
    
    // Existence checks
    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);
    
    boolean existsByEmailIgnoreCase(String email);
    
    // Count queries
    long countByIsActiveTrue();
    
    long countByDepartmentId(UUID departmentId);
    
    long countByRoleId(UUID roleId);
    
    // Manager-related queries
    List<Employee> findByManagerIdAndIsActiveTrue(UUID managerId);
    
    @Query("SELECT COUNT(e) FROM Employee e WHERE e.managerId = :managerId AND e.isActive = true")
    long countDirectReportsByManager(@Param("managerId") UUID managerId);
    
    // Performance queries
    @Query("SELECT e FROM Employee e WHERE " +
           "e.hireDate < :beforeDate AND e.isActive = true " +
           "ORDER BY e.hireDate ASC")
    List<Employee> findLongTermEmployees(@Param("beforeDate") LocalDate beforeDate);
    
    @Query("SELECT e FROM Employee e WHERE " +
           "e.hireDate > :afterDate AND e.isActive = true " +
           "ORDER BY e.hireDate DESC")
    List<Employee> findRecentHires(@Param("afterDate") LocalDate afterDate);
    
    // Advanced queries with joins
    @Query("SELECT e FROM Employee e " +
           "JOIN Department d ON e.departmentId = d.id " +
           "WHERE d.name = :departmentName AND e.isActive = true")
    List<Employee> findByDepartmentName(@Param("departmentName") String departmentName);
    
    @Query("SELECT e FROM Employee e " +
           "JOIN Role r ON e.roleId = r.id " +
           "WHERE r.name = :roleName AND e.isActive = true")
    List<Employee> findByRoleName(@Param("roleName") String roleName);
    
    // Bulk operations
    @Query("UPDATE Employee e SET e.isActive = false, e.terminationDate = :terminationDate " +
           "WHERE e.departmentId = :departmentId AND e.isActive = true")
    int deactivateEmployeesByDepartment(@Param("departmentId") UUID departmentId, 
                                       @Param("terminationDate") LocalDate terminationDate);
    
    @Query("UPDATE Employee e SET e.salary = e.salary * :multiplier " +
           "WHERE e.departmentId = :departmentId AND e.isActive = true")
    int applySalaryIncreaseByDepartment(@Param("departmentId") UUID departmentId, 
                                       @Param("multiplier") BigDecimal multiplier);
    
    // Validation queries
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END " +
           "FROM Employee e WHERE e.managerId = :employeeId AND e.isActive = true")
    boolean hasDirectReports(@Param("employeeId") UUID employeeId);
    
    @Query("SELECT CASE WHEN COUNT(lr) > 0 THEN true ELSE false END " +
           "FROM LeaveRequest lr WHERE lr.employeeId = :employeeId AND lr.status = 'PENDING'")
    boolean hasPendingLeaveRequests(@Param("employeeId") UUID employeeId);
}