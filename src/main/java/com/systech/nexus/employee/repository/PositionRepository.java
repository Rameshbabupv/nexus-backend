package com.systech.nexus.employee.repository;

import com.systech.nexus.employee.entity.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Position entity
 * Provides CRUD operations and custom queries for job positions
 */
@Repository
public interface PositionRepository extends JpaRepository<Position, UUID> {

    /**
     * Find all active positions
     */
    List<Position> findByIsActiveTrue();

    /**
     * Find position by title (case-insensitive)
     */
    Optional<Position> findByTitleIgnoreCase(String title);

    /**
     * Check if position title exists (for uniqueness validation)
     */
    boolean existsByTitleIgnoreCase(String title);

    /**
     * Find positions by department
     */
    List<Position> findByDepartmentIdAndIsActiveTrue(UUID departmentId);

    /**
     * Find positions by level
     */
    List<Position> findByLevelAndIsActiveTrue(String level);

    /**
     * Find positions with employee count
     */
    @Query("SELECT p FROM Position p LEFT JOIN FETCH p.employees WHERE p.isActive = true")
    List<Position> findActivePositionsWithEmployees();

    /**
     * Find positions by department name
     */
    @Query("SELECT p FROM Position p JOIN p.department d WHERE d.name = :departmentName AND p.isActive = true")
    List<Position> findByDepartmentName(@Param("departmentName") String departmentName);

    /**
     * Count positions by level
     */
    long countByLevelAndIsActiveTrue(String level);

    /**
     * Find available positions (with no employees or capacity)
     */
    @Query("SELECT p FROM Position p WHERE p.isActive = true AND (SELECT COUNT(e) FROM Employee e WHERE e.position = p) = 0")
    List<Position> findAvailablePositions();
}