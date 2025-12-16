package com.hms.appointment_service.controllers;

import com.hms.appointment_service.dto.AppointmentResponse;
import com.hms.appointment_service.dto.BookAppointmentRequest;
import com.hms.appointment_service.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/appointments/patient")
public class PatientAppointmentController {
    private final AppointmentService svc;

    public PatientAppointmentController(AppointmentService svc) { this.svc = svc; }

    /**
     * Book an appointment.
     * PatientId is taken from the authenticated principal (username) -> in real integration you'd map username -> userId via UserMS or include userId in JWT.
     * Here the controller expects the frontend to send patientId in a header or you can extract userId if present in JWT claims via JwtUtil.
     */
    @PostMapping("/book")
    public ResponseEntity<AppointmentResponse> book(@RequestHeader("X-Patient-Id") Long patientId,
                                                    @Valid @RequestBody BookAppointmentRequest req) {
        AppointmentResponse resp = svc.bookAppointment(patientId, req);
        return ResponseEntity.status(201).body(resp);
    }

    @GetMapping("/my-appointments")
    public ResponseEntity<List<AppointmentResponse>> myAppointments(@RequestHeader("X-Patient-Id") Long patientId) {
        return ResponseEntity.ok(svc.getAppointmentsForPatient(patientId));
    }

    @DeleteMapping("/cancel/{id}")
    public ResponseEntity<Void> cancel(@PathVariable Long id, @RequestHeader("X-Patient-Id") Long patientId) {
        svc.cancelByPatient(id, patientId);
        return ResponseEntity.noContent().build();
    }
}
