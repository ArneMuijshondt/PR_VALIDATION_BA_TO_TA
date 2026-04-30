package com.hessers.testrepo.exception;

public class TimeSlotLimitExceededException extends RuntimeException {
    public TimeSlotLimitExceededException() {
        super("U heeft het maximum aantal afspraken voor dit tijdslot bereikt");
    }
}
