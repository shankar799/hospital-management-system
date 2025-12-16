package com.hms.auth_service.dto;

import com.hms.auth_service.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    private String username;
    @NotBlank @Size(min=6) private String password;
    @NotBlank @Email
    private String email;
    private String phone;
    private Integer age;
    @NotNull
    private Role role;
}
