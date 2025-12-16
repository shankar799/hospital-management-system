package com.hms.appointment_service.service;

import com.hms.appointment_service.dto.AppointmentResponse;
import com.hms.appointment_service.dto.BookAppointmentRequest;
import com.hms.appointment_service.dto.UpdateStatusRequest;
import com.hms.appointment_service.entity.Appointment;
import com.hms.appointment_service.entity.AppointmentStatus;
import com.hms.appointment_service.exception.ResourceNotFoundException;
import com.hms.appointment_service.repository.AppointmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AppointmentServiceImpl implements AppointmentService{

    private final AppointmentRepository repo;

    public AppointmentServiceImpl(AppointmentRepository repo) { this.repo = repo; }

    @Override
    public AppointmentResponse bookAppointment(Long patientId, BookAppointmentRequest req) {
        // NOTE: You can add business checks: doctor availability, conflicting slots, etc.
        Appointment a = Appointment.builder()
                .patientId(patientId)
                .doctorId(req.getDoctorId())
                .specialty(req.getSpecialty())
                .appointmentAt(req.getAppointmentAt())
                .notes(req.getNotes())
                .status(AppointmentStatus.PENDING)
                .build();

        return toDto(repo.save(a));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAppointmentsForPatient(Long patientId) {
        return repo.findByPatientIdOrderByAppointmentAtDesc(patientId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> getAppointmentsForDoctor(Long doctorId) {
        return repo.findByDoctorIdOrderByAppointmentAtDesc(doctorId).stream().map(this::toDto).toList();
    }

    @Override
    public AppointmentResponse updateStatus(Long appointmentId, UpdateStatusRequest req, Long doctorIdOrNull) {
        Appointment a = repo.findById(appointmentId).orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + appointmentId));
        // If doctorIdOrNull provided, make sure only that doctor can change that appointment (or admins through gateway)
        if (doctorIdOrNull != null && !a.getDoctorId().equals(doctorIdOrNull)) {
            throw new IllegalArgumentException("Doctor not authorized to update this appointment");
        }
        a.setStatus(req.getStatus());
        return toDto(repo.save(a));
    }

    @Override
    public void cancelByPatient(Long appointmentId, Long patientId) {
        Appointment a = repo.findById(appointmentId).orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + appointmentId));
        if (!a.getPatientId().equals(patientId)) throw new IllegalArgumentException("Not authorized to cancel this appointment");
        a.setStatus(AppointmentStatus.CANCELLED);
        repo.save(a);
    }

    private AppointmentResponse toDto(Appointment e){
        return AppointmentResponse.builder()
                .id(e.getId())
                .patientId(e.getPatientId())
                .doctorId(e.getDoctorId())
                .specialty(e.getSpecialty())
                .appointmentAt(e.getAppointmentAt())
                .status(e.getStatus())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
