package com.hms.billing_service.dto;

import com.hms.billing_service.entity.Speciality;
import com.hms.billing_service.entity.TreatmentType;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GenerateBillRequest {
    @NotNull
    private Long patientId;

    @NotNull
    private Long appointmentId;

    @NotNull
    private Speciality speciality;

    @NotNull
    private TreatmentType treatmentType;
}
