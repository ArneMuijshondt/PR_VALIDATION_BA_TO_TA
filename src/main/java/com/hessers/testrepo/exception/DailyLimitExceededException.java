package com.hessers.testrepo.exception;

public class DailyLimitExceededException extends RuntimeException {
    public DailyLimitExceededException() {
        super("U heeft het maximum aantal afspraken per dag bereikt");
    }
}
