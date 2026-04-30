package com.hessers.testrepo.exception;

public class TimeSlotUnavailableException extends RuntimeException {
    public TimeSlotUnavailableException() {
        super("Het gevraagde tijdslot is niet beschikbaar");
    }
}
