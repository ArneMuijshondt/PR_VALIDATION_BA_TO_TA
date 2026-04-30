package com.hessers.testrepo.service;

import com.hessers.testrepo.dto.AppointmentRequestDTO;
import com.hessers.testrepo.dto.AppointmentResponseDTO;
import com.hessers.testrepo.model.Appointment;
import com.hessers.testrepo.model.AppointmentStatus;
import com.hessers.testrepo.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@Service
public class AppointmentService {

    private static final ZoneId ZONE = ZoneId.of("Europe/Brussels");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    private final AppointmentRepository appointmentRepository;
    private final AvailabilityService availabilityService;
    private final AppointmentNumberGenerator appointmentNumberGenerator;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              AvailabilityService availabilityService,
                              AppointmentNumberGenerator appointmentNumberGenerator) {
        this.appointmentRepository = appointmentRepository;
        this.availabilityService = availabilityService;
        this.appointmentNumberGenerator = appointmentNumberGenerator;
    }

    @Transactional
    public AppointmentResponseDTO createAppointment(AppointmentRequestDTO request) {
        LocalTime time = LocalTime.parse(request.getTimeSlot(), TIME_FORMATTER);
        Instant startAt = LocalDateTime.of(request.getDate(), time).atZone(ZONE).toInstant();
        Instant endAt = startAt.plus(30, ChronoUnit.MINUTES);

        availabilityService.ensureAvailability(request.getEmail(), request.getDate(), startAt, endAt);

        String appointmentNumber = appointmentNumberGenerator.generate(startAt);

        Appointment appointment = new Appointment();
        appointment.setCustomerName(request.getCustomerName());
        appointment.setEmail(request.getEmail());
        appointment.setStartAt(startAt);
        appointment.setEndAt(endAt);
        appointment.setStatus(AppointmentStatus.CONFIRMED);
        appointment.setAppointmentNumber(appointmentNumber);
        appointment.setCreatedAt(Instant.now());
        appointment.setUpdatedAt(Instant.now());

        Appointment saved = appointmentRepository.save(appointment);

        return new AppointmentResponseDTO(saved.getAppointmentNumber(), saved.getStatus().name());
    }
}
