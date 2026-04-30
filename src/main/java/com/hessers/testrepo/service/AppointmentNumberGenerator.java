package com.hessers.testrepo.service;

import com.hessers.testrepo.repository.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class AppointmentNumberGenerator {

    private static final ZoneId ZONE = ZoneId.of("Europe/Brussels");

    private final AppointmentRepository appointmentRepository;

    public AppointmentNumberGenerator(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public String generate(Instant startAt) {
        int year = startAt.atZone(ZONE).getYear();
        Instant yearStart = LocalDate.of(year, 1, 1).atStartOfDay(ZONE).toInstant();
        Instant yearEnd = LocalDate.of(year + 1, 1, 1).atStartOfDay(ZONE).toInstant();
        long count = appointmentRepository.countForYear(yearStart, yearEnd);
        return String.format("APP-%d-%06d", year, count + 1);
    }
}
