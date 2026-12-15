package com.smartatm.dto;

import com.smartatm.enums.Role;
import jakarta.validation.constraints.NotNull;

/**
 * Form DTO for assigning a user role in System Admin user management.
 */
public class UserRoleUpdateDto {

    @NotNull(message = "Role selection is required.")
    private Role role;

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
