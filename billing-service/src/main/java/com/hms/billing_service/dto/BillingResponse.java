package com.hms.billing_service.dto;

import com.hms.billing_service.entity.PaymentMethod;
import com.hms.billing_service.entity.PaymentStatus;
import com.hms.billing_service.entity.Speciality;
import com.hms.billing_service.entity.TreatmentType;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BillingResponse {

    private Long id;
    private Long patientId;
    private Long appointmentId;
    private Speciality speciality;
    private TreatmentType treatmentType;
    private double amount;
    private PaymentStatus status;
    private PaymentMethod paymentMethod;
    private LocalDateTime createdAt;
    private LocalDateTime paidAt;
}
