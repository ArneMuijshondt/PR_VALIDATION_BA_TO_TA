package com.hessers.testrepo.service;

import com.hessers.testrepo.dto.AppointmentRequestDTO;
import com.hessers.testrepo.dto.AppointmentResponseDTO;
import com.hessers.testrepo.exception.DailyLimitExceededException;
import com.hessers.testrepo.exception.TimeSlotUnavailableException;
import com.hessers.testrepo.model.Appointment;
import com.hessers.testrepo.model.AppointmentStatus;
import com.hessers.testrepo.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    AppointmentRepository appointmentRepository;

    @Mock
    AvailabilityService availabilityService;

    @Mock
    AppointmentNumberGenerator appointmentNumberGenerator;

    @InjectMocks
    AppointmentService appointmentService;

    private AppointmentRequestDTO validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new AppointmentRequestDTO();
        validRequest.setCustomerName("Jan Janssen");
        validRequest.setEmail("jan@example.com");
        validRequest.setDate(LocalDate.now().plusDays(1));
        validRequest.setTimeSlot("09:00");
    }

    private Appointment savedAppointment(String number) {
        Appointment a = new Appointment();
        a.setAppointmentNumber(number);
        a.setStatus(AppointmentStatus.CONFIRMED);
        return a;
    }

    @Test
    void createAppointment_validRequest_returnsAppointmentNumberAndStatus() {
        when(appointmentNumberGenerator.generate(any())).thenReturn("APP-2026-000001");
        when(appointmentRepository.save(any())).thenReturn(savedAppointment("APP-2026-000001"));

        AppointmentResponseDTO result = appointmentService.createAppointment(validRequest);

        assertThat(result.getAppointmentNumber()).isEqualTo("APP-2026-000001");
        assertThat(result.getStatus()).isEqualTo("CONFIRMED");
    }

    @Test
    void createAppointment_callsAvailabilityService() {
        when(appointmentNumberGenerator.generate(any())).thenReturn("APP-2026-000001");
        when(appointmentRepository.save(any())).thenReturn(savedAppointment("APP-2026-000001"));

        appointmentService.createAppointment(validRequest);

        verify(availabilityService, times(1)).ensureAvailability(
                eq("jan@example.com"), any(LocalDate.class), any(Instant.class), any(Instant.class));
    }

    @Test
    void createAppointment_savesEntityWithCorrectFields() {
        when(appointmentNumberGenerator.generate(any())).thenReturn("APP-2026-000001");
        when(appointmentRepository.save(any())).thenReturn(savedAppointment("APP-2026-000001"));

        appointmentService.createAppointment(validRequest);

        verify(appointmentRepository, times(1)).save(argThat(a ->
                AppointmentStatus.CONFIRMED.equals(a.getStatus()) &&
                "jan@example.com".equals(a.getEmail()) &&
                "Jan Janssen".equals(a.getCustomerName()) &&
                "APP-2026-000001".equals(a.getAppointmentNumber())
        ));
    }

    @Test
    void createAppointment_setsEndAtThirtyMinutesAfterStartAt() {
        when(appointmentNumberGenerator.generate(any())).thenReturn("APP-2026-000001");
        when(appointmentRepository.save(any())).thenReturn(savedAppointment("APP-2026-000001"));

        appointmentService.createAppointment(validRequest);

        verify(appointmentRepository, times(1)).save(argThat(a ->
                a.getEndAt().equals(a.getStartAt().plus(30, ChronoUnit.MINUTES))
        ));
    }

    @Test
    void createAppointment_setsCreatedAtAndUpdatedAt() {
        when(appointmentNumberGenerator.generate(any())).thenReturn("APP-2026-000001");
        when(appointmentRepository.save(any())).thenReturn(savedAppointment("APP-2026-000001"));

        appointmentService.createAppointment(validRequest);

        verify(appointmentRepository, times(1)).save(argThat(a ->
                a.getCreatedAt() != null && a.getUpdatedAt() != null
        ));
    }

    @Test
    void createAppointment_availabilityThrows_doesNotSave() {
        doThrow(new TimeSlotUnavailableException()).when(availabilityService)
                .ensureAvailability(any(), any(), any(), any());

        assertThatThrownBy(() -> appointmentService.createAppointment(validRequest))
                .isInstanceOf(TimeSlotUnavailableException.class);

        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void createAppointment_dailyLimitThrows_propagatesException() {
        doThrow(new DailyLimitExceededException()).when(availabilityService)
                .ensureAvailability(any(), any(), any(), any());

        assertThatThrownBy(() -> appointmentService.createAppointment(validRequest))
                .isInstanceOf(DailyLimitExceededException.class);
    }
}
