package com.hms.user_service.dto;

import lombok.*;
import com.hms.user_service.enums.Role;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserResponse {
    private Long id;
    private String authUserId;
    private String fullName;
    private String username;
    private String email;
    private String phone;
    private Integer age;
    private String gender;
    private String address;
    private Role role;
}
