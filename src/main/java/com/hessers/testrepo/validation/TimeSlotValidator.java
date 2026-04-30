package com.hessers.testrepo.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class TimeSlotValidator implements ConstraintValidator<ValidTimeSlot, String> {

    private static final LocalTime MIN_SLOT = LocalTime.of(8, 0);
    private static final LocalTime MAX_SLOT = LocalTime.of(16, 30);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        try {
            LocalTime time = LocalTime.parse(value, FORMATTER);
            boolean inRange = !time.isBefore(MIN_SLOT) && !time.isAfter(MAX_SLOT);
            boolean onGrid = time.getMinute() == 0 || time.getMinute() == 30;
            return inRange && onGrid;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
