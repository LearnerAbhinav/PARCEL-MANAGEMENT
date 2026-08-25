package com.parcelmanagement.auth.dto;

import com.parcelmanagement.auth.model.Role;

public class UserProfileDto {

    private String userId;
    private Role role;
    private Boolean active;

    public UserProfileDto() {
    }

    public UserProfileDto(String userId, Role role, Boolean active) {
        this.userId = userId;
        this.role = role;
        this.active = active;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
