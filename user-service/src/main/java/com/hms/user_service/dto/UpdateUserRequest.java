package com.hms.user_service.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UpdateUserRequest {
    @NotBlank
    private String fullName;
    private String phone;
    @Min(0) @Max(120) private Integer age;
    private String gender;
    @Size(max = 400) private String address;
}
