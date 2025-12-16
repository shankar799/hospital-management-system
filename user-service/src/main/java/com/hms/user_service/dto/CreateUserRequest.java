package com.hms.user_service.dto;


import com.hms.user_service.enums.Role;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateUserRequest {
    private String authUserId;

    @NotBlank
    private String fullName;

    @NotBlank @Size(max = 50)
    private String username;

    @NotBlank @Email
    private String email;

    private String phone;

    @Min(0) @Max(120)
    private Integer age;

    private String gender;

    private Role role;

    @Size(max = 400)
    private String address;
}
