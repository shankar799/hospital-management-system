package com.hms.appointment_service.service;

import com.hms.appointment_service.dto.*;
import java.util.*;

public interface AppointmentService {

    AppointmentResponse bookAppointment(Long patientId, BookAppointmentRequest req);
    List<AppointmentResponse> getAppointmentsForPatient(Long patientId);
    List<AppointmentResponse> getAppointmentsForDoctor(Long doctorId);
    AppointmentResponse updateStatus(Long appointmentId, UpdateStatusRequest req, Long doctorIdOrNull);
    void cancelByPatient(Long appointmentId, Long patientId);
}
