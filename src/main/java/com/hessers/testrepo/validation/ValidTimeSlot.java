package com.hessers.testrepo.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TimeSlotValidator.class)
public @interface ValidTimeSlot {
    String message() default "Ongeldig tijdslot. Kies een slot van 30 minuten tussen 08:00 en 16:30";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
