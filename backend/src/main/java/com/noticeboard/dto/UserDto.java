package com.noticeboard.dto;

import com.noticeboard.entity.User;

public class UserDto {
    private Long id;
    private String name;
    private String email;
    private String role;
    private String department;
    private boolean active;

    public UserDto() {}
    public UserDto(Long id, String name, String email, String role, String department, boolean active) {
        this.id = id; this.name = name; this.email = email; this.role = role; this.department = department; this.active = active;
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; } public void setRole(String role) { this.role = role; }
    public String getDepartment() { return department; } public void setDepartment(String department) { this.department = department; }
    public boolean isActive() { return active; } public void setActive(boolean active) { this.active = active; }

    public static UserDto fromEntity(User user) {
        return new UserDto(
            user.getId(), user.getName(), user.getEmail(),
            user.getRole().name().toLowerCase(), user.getDepartment(), user.isActive()
        );
    }
}
