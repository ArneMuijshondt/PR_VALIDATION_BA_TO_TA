package com.hessers.testrepo.service;

import com.hessers.testrepo.exception.DailyLimitExceededException;
import com.hessers.testrepo.exception.TimeSlotLimitExceededException;
import com.hessers.testrepo.exception.TimeSlotUnavailableException;
import com.hessers.testrepo.model.Appointment;
import com.hessers.testrepo.repository.AppointmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    @Mock
    AppointmentRepository appointmentRepository;

    @InjectMocks
    AvailabilityService availabilityService;

    private static final ZoneId ZONE = ZoneId.of("Europe/Brussels");
    private static final LocalDate DATE = LocalDate.of(2026, 5, 1);
    private static final Instant START_AT = LocalDateTime.of(2026, 5, 1, 9, 0).atZone(ZONE).toInstant();
    private static final Instant END_AT = START_AT.plus(30, ChronoUnit.MINUTES);
    private static final String EMAIL = "test@example.com";

    @Test
    void ensureAvailability_noConflicts_doesNotThrow() {
        when(appointmentRepository.findOverlapping(START_AT, END_AT)).thenReturn(List.of());
        when(appointmentRepository.countByEmailAndDay(eq(EMAIL), any(), any())).thenReturn(0L);
        when(appointmentRepository.countByEmailAndStartAt(EMAIL, START_AT)).thenReturn(0L);

        assertThatNoException().isThrownBy(() ->
                availabilityService.ensureAvailability(EMAIL, DATE, START_AT, END_AT));
    }

    @Test
    void ensureAvailability_overlappingAppointment_throwsTimeSlotUnavailableException() {
        when(appointmentRepository.findOverlapping(START_AT, END_AT)).thenReturn(List.of(new Appointment()));

        assertThatThrownBy(() -> availabilityService.ensureAvailability(EMAIL, DATE, START_AT, END_AT))
                .isInstanceOf(TimeSlotUnavailableException.class);
    }

    @Test
    void ensureAvailability_dailyLimitReached_throwsDailyLimitExceededException() {
        when(appointmentRepository.findOverlapping(START_AT, END_AT)).thenReturn(List.of());
        when(appointmentRepository.countByEmailAndDay(eq(EMAIL), any(), any())).thenReturn(5L);

        assertThatThrownBy(() -> availabilityService.ensureAvailability(EMAIL, DATE, START_AT, END_AT))
                .isInstanceOf(DailyLimitExceededException.class);
    }

    @Test
    void ensureAvailability_timeslotLimitReached_throwsTimeSlotLimitExceededException() {
        when(appointmentRepository.findOverlapping(START_AT, END_AT)).thenReturn(List.of());
        when(appointmentRepository.countByEmailAndDay(eq(EMAIL), any(), any())).thenReturn(1L);
        when(appointmentRepository.countByEmailAndStartAt(EMAIL, START_AT)).thenReturn(2L);

        assertThatThrownBy(() -> availabilityService.ensureAvailability(EMAIL, DATE, START_AT, END_AT))
                .isInstanceOf(TimeSlotLimitExceededException.class);
    }

    @Test
    void ensureAvailability_overlapFoundFirst_doesNotCheckLimits() {
        when(appointmentRepository.findOverlapping(START_AT, END_AT)).thenReturn(List.of(new Appointment()));

        assertThatThrownBy(() -> availabilityService.ensureAvailability(EMAIL, DATE, START_AT, END_AT))
                .isInstanceOf(TimeSlotUnavailableException.class);

        verify(appointmentRepository, never()).countByEmailAndDay(any(), any(), any());
        verify(appointmentRepository, never()).countByEmailAndStartAt(any(), any());
    }

    @Test
    void ensureAvailability_fourAppointmentsToday_doesNotThrow() {
        when(appointmentRepository.findOverlapping(START_AT, END_AT)).thenReturn(List.of());
        when(appointmentRepository.countByEmailAndDay(eq(EMAIL), any(), any())).thenReturn(4L);
        when(appointmentRepository.countByEmailAndStartAt(EMAIL, START_AT)).thenReturn(0L);

        assertThatNoException().isThrownBy(() ->
                availabilityService.ensureAvailability(EMAIL, DATE, START_AT, END_AT));
    }

    @Test
    void ensureAvailability_oneAppointmentOnSameSlot_doesNotThrow() {
        when(appointmentRepository.findOverlapping(START_AT, END_AT)).thenReturn(List.of());
        when(appointmentRepository.countByEmailAndDay(eq(EMAIL), any(), any())).thenReturn(1L);
        when(appointmentRepository.countByEmailAndStartAt(EMAIL, START_AT)).thenReturn(1L);

        assertThatNoException().isThrownBy(() ->
                availabilityService.ensureAvailability(EMAIL, DATE, START_AT, END_AT));
    }
}
