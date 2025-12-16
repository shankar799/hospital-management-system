package com.hms.appointment_service.dto;

import com.hms.appointment_service.entity.Speciality;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BookAppointmentRequest {

    @NotNull(message = "doctorId is required")
    private Long doctorId;

    @NotNull(message = "specialty is required")
    private Speciality specialty;

    @NotNull(message = "appointmentAt is required")
    @Future(message = "appointment must be in future")
    private LocalDateTime appointmentAt;

    @Size(max = 500)
    private String notes;
}
