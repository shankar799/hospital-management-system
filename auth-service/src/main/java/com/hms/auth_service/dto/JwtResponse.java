package com.hms.auth_service.dto;

import com.hms.auth_service.enums.Role;
import lombok.Getter;

import java.util.Set;

@Getter
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long expiresIn;
    private String username;
    private Set<Role> roles;

    public JwtResponse(String token, Long expiresIn, String username, Set<Role> roles) {
        this.token = token;
        this.expiresIn = expiresIn;
        this.username = username;
        this.roles = roles;
    }
}
