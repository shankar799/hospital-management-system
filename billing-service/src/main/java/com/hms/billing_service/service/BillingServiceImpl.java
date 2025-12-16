package com.hms.billing_service.service;

import com.hms.billing_service.dto.BillingResponse;
import com.hms.billing_service.dto.GenerateBillRequest;
import com.hms.billing_service.dto.PayBillRequest;
import com.hms.billing_service.entity.Billing;
import com.hms.billing_service.entity.PaymentStatus;
import com.hms.billing_service.entity.Speciality;
import com.hms.billing_service.exception.ResourceNotFoundException;
import com.hms.billing_service.repository.BillingRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class BillingServiceImpl implements BillingService {
    private final BillingRepository repo;

    // Example speciality multiplier adjustments (can be read from config or DB)
    private static final Map<Speciality, Double> SPECIALITY_MULTIPLIER = new HashMap<>();
    static {
        SPECIALITY_MULTIPLIER.put(Speciality.GENERAL_MEDICINE, 1.0);
        SPECIALITY_MULTIPLIER.put(Speciality.CARDIOLOGY, 1.5);
        SPECIALITY_MULTIPLIER.put(Speciality.NEUROLOGY, 1.6);
        SPECIALITY_MULTIPLIER.put(Speciality.DERMATOLOGY, 1.1);
        SPECIALITY_MULTIPLIER.put(Speciality.ORTHOPEDICS, 1.3);
        SPECIALITY_MULTIPLIER.put(Speciality.PEDIATRICS, 1.0);
        SPECIALITY_MULTIPLIER.put(Speciality.ONCOLOGY, 2.0);
        SPECIALITY_MULTIPLIER.put(Speciality.ENT, 1.05);
        SPECIALITY_MULTIPLIER.put(Speciality.DENTAL, 0.9);
    }

    public BillingServiceImpl(BillingRepository repo) { this.repo = repo; }

    @Override
    public BillingResponse generateBill(GenerateBillRequest req) {
        // calculate amount using base price from treatment + speciality multiplier
        double base = req.getTreatmentType().getBasePrice();
        double mult = SPECIALITY_MULTIPLIER.getOrDefault(req.getSpeciality(), 1.0);
        double amount = Math.round(base * mult * 100.0) / 100.0;

        Billing b = Billing.builder()
                .patientId(req.getPatientId())
                .appointmentId(req.getAppointmentId())
                .speciality(req.getSpeciality())
                .treatmentType(req.getTreatmentType())
                .amount(amount)
                .status(PaymentStatus.PENDING)
                .build();

        Billing saved = repo.save(b);
        return toDto(saved);
    }

    @Override
    public BillingResponse payBill(Long billId, PayBillRequest req) {
        Billing b = repo.findById(billId).orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + billId));
        if (b.getStatus() == PaymentStatus.PAID) return toDto(b); // idempotent

        // Here you'd integrate with real payment gateway. We'll simulate success:
        boolean paymentSucceeded = true; // replace with gateway call

        if (paymentSucceeded) {
            b.setStatus(PaymentStatus.PAID);
            b.setPaymentMethod(req.getPaymentMethod());
            b.setPaidAt(LocalDateTime.now());
            Billing saved = repo.save(b);

            // Integration point: notify AppointmentService to set appointment status to CONFIRMED
            // callAppointmentServiceToConfirm(saved.getAppointmentId());

            // Integration point: call NotificationService or publish event to message broker
            // notifyPaymentSuccess(saved);

            return toDto(saved);
        } else {
            b.setStatus(PaymentStatus.FAILED);
            repo.save(b);
            throw new IllegalStateException("Payment failed for bill: " + billId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillingResponse> getBillsForPatient(Long patientId) {
        return repo.findByPatientId(patientId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BillingResponse getBill(Long billId) {
        Billing b = repo.findById(billId).orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + billId));
        return toDto(b);
    }

    private BillingResponse toDto(Billing b) {
        return BillingResponse.builder()
                .id(b.getId())
                .patientId(b.getPatientId())
                .appointmentId(b.getAppointmentId())
                .speciality(b.getSpeciality())
                .treatmentType(b.getTreatmentType())
                .amount(b.getAmount())
                .status(b.getStatus())
                .paymentMethod(b.getPaymentMethod())
                .createdAt(b.getCreatedAt())
                .paidAt(b.getPaidAt())
                .build();
    }

// Example integration methods (commented out) — implement using WebClient/RestTemplate and Eureka
    /*
    private void callAppointmentServiceToConfirm(Long appointmentId) {
        // use WebClient or RestTemplate to PUT appointment status -> CONFIRMED
    }

    private void notifyPaymentSuccess(Billing saved) {
        // publish event or call Notification Service
    }*/
}
