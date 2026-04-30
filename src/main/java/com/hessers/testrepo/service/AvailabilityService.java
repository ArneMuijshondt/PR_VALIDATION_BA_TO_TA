package com.hessers.testrepo.service;

import com.hessers.testrepo.exception.DailyLimitExceededException;
import com.hessers.testrepo.exception.TimeSlotLimitExceededException;
import com.hessers.testrepo.exception.TimeSlotUnavailableException;
import com.hessers.testrepo.repository.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class AvailabilityService {

    private static final ZoneId ZONE = ZoneId.of("Europe/Brussels");
    private static final int MAX_APPOINTMENTS_PER_DAY = 5;
    private static final int MAX_APPOINTMENTS_PER_TIMESLOT = 2;

    private final AppointmentRepository appointmentRepository;

    public AvailabilityService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public void ensureAvailability(String email, LocalDate date, Instant startAt, Instant endAt) {
        if (!appointmentRepository.findOverlapping(startAt, endAt).isEmpty()) {
            throw new TimeSlotUnavailableException();
        }

        Instant dayStart = date.atStartOfDay(ZONE).toInstant();
        Instant dayEnd = date.plusDays(1).atStartOfDay(ZONE).toInstant();
        long dailyCount = appointmentRepository.countByEmailAndDay(email, dayStart, dayEnd);
        if (dailyCount >= MAX_APPOINTMENTS_PER_DAY) {
            throw new DailyLimitExceededException();
        }

        long slotCount = appointmentRepository.countByEmailAndStartAt(email, startAt);
        if (slotCount >= MAX_APPOINTMENTS_PER_TIMESLOT) {
            throw new TimeSlotLimitExceededException();
        }
    }
}
