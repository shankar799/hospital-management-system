package com.hms.appointment_service.dto;


import com.hms.appointment_service.entity.AppointmentStatus;
import com.hms.appointment_service.entity.Speciality;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AppointmentResponse {
    private Long id;
    private Long patientId;
    private Long doctorId;
    private Speciality specialty;
    private LocalDateTime appointmentAt;
    private AppointmentStatus status;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
