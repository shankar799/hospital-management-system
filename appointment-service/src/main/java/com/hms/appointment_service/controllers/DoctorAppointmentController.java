package com.hms.appointment_service.controllers;


import com.hms.appointment_service.dto.AppointmentResponse;
import com.hms.appointment_service.dto.UpdateStatusRequest;
import com.hms.appointment_service.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/appointments/doctor")
public class DoctorAppointmentController {

    private final AppointmentService svc;

    public DoctorAppointmentController(AppointmentService svc) { this.svc = svc; }

    @GetMapping("/my-appointments")
    public ResponseEntity<List<AppointmentResponse>> myAppointments(@RequestHeader("X-Doctor-Id") Long doctorId) {
        return ResponseEntity.ok(svc.getAppointmentsForDoctor(doctorId));
    }

    @PutMapping("/update-status/{id}")
    public ResponseEntity<AppointmentResponse> updateStatus(@PathVariable Long id,
                                                            @Valid @RequestBody UpdateStatusRequest req,
                                                            @RequestHeader("X-Doctor-Id") Long doctorId) {
        AppointmentResponse resp = svc.updateStatus(id, req, doctorId);
        return ResponseEntity.ok(resp);
    }
}
