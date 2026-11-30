package ru.circus.service;

import ru.circus.model.Role;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class UserCriteria extends SearchCriteria {

    private String username;
    private String fullName;
    private Role role;

    public UserCriteria() {
        super("/users", Set.of("id", "username", "fullName", "role", "registeredAt"),
                "username", "asc");
    }

    @Override
    protected Map<String, Object> filters() {
        Map<String, Object> filters = new LinkedHashMap<>();
        filters.put("username", username);
        filters.put("fullName", fullName);
        filters.put("role", role);
        return filters;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
