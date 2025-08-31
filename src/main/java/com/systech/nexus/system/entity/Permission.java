package com.systech.nexus.system.entity;

import com.systech.nexus.common.entity.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Permission entity for system_mgmt schema
 * Represents granular permissions for access control
 */
@Entity
@Table(name = "permissions", schema = "system_mgmt")
public class Permission extends BaseEntity {

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name; // READ_ALL_EMPLOYEES, WRITE_ALL_EMPLOYEES, etc.

    @NotBlank
    @Size(max = 50)
    @Column(name = "resource", nullable = false, length = 50)
    private String resource; // EMPLOYEE, ATTENDANCE, LEAVE, PAYROLL

    @NotBlank
    @Size(max = 20)
    @Column(name = "action", nullable = false, length = 20)
    private String action; // READ, WRITE, DELETE, APPROVE

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToMany(mappedBy = "permissions", fetch = FetchType.LAZY)
    private List<Role> roles = new ArrayList<>();

    // Constructors
    public Permission() {}

    public Permission(String name, String resource, String action, String description) {
        this.name = name;
        this.resource = resource;
        this.action = action;
        this.description = description;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getResource() {
        return resource;
    }

    public void setResource(String resource) {
        this.resource = resource;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Role> getRoles() {
        return roles;
    }

    public void setRoles(List<Role> roles) {
        this.roles = roles;
    }
}