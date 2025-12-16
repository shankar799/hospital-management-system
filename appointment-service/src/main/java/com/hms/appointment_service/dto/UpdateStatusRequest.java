package com.hms.appointment_service.dto;

import com.hms.appointment_service.entity.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UpdateStatusRequest {
    @NotNull
    private AppointmentStatus status;
}
