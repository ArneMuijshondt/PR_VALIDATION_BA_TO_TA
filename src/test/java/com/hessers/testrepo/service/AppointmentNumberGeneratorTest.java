package com.hessers.testrepo.service;

import com.hessers.testrepo.repository.AppointmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentNumberGeneratorTest {

    @Mock
    AppointmentRepository appointmentRepository;

    @InjectMocks
    AppointmentNumberGenerator generator;

    private static final ZoneId ZONE = ZoneId.of("Europe/Brussels");

    @Test
    void generate_firstAppointmentOfYear_returnsFormattedNumber() {
        Instant startAt = LocalDateTime.of(2026, 4, 15, 9, 0).atZone(ZONE).toInstant();
        when(appointmentRepository.countForYear(any(Instant.class), any(Instant.class))).thenReturn(0L);

        String result = generator.generate(startAt);

        assertThat(result).isEqualTo("APP-2026-000001");
    }

    @Test
    void generate_secondAppointmentOfYear_returnsIncrementedNumber() {
        Instant startAt = LocalDateTime.of(2026, 4, 15, 9, 0).atZone(ZONE).toInstant();
        when(appointmentRepository.countForYear(any(Instant.class), any(Instant.class))).thenReturn(1L);

        String result = generator.generate(startAt);

        assertThat(result).isEqualTo("APP-2026-000002");
    }

    @Test
    void generate_largeCount_returnsZeroPaddedNumber() {
        Instant startAt = LocalDateTime.of(2026, 4, 15, 9, 0).atZone(ZONE).toInstant();
        when(appointmentRepository.countForYear(any(Instant.class), any(Instant.class))).thenReturn(99999L);

        String result = generator.generate(startAt);

        assertThat(result).isEqualTo("APP-2026-100000");
    }

    @Test
    void generate_extractsYearFromStartAt() {
        Instant startAt = LocalDateTime.of(2027, 1, 1, 8, 0).atZone(ZONE).toInstant();
        when(appointmentRepository.countForYear(any(Instant.class), any(Instant.class))).thenReturn(0L);

        String result = generator.generate(startAt);

        assertThat(result).startsWith("APP-2027-");
    }

    @Test
    void generate_alwaysProducesExpectedFormat() {
        Instant startAt = LocalDateTime.of(2026, 6, 10, 14, 30).atZone(ZONE).toInstant();
        when(appointmentRepository.countForYear(any(Instant.class), any(Instant.class))).thenReturn(42L);

        String result = generator.generate(startAt);

        assertThat(result).matches("APP-\\d{4}-\\d{6}");
    }
}
