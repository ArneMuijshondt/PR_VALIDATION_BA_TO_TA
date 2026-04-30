package com.hessers.testrepo.exception;

import com.hessers.testrepo.dto.ErrorResponseDTO;
import com.hessers.testrepo.dto.FieldErrorDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private String resolveCorrelationId(HttpServletRequest request) {
        String correlationId = request.getHeader("X-Correlation-Id");
        return (correlationId != null && !correlationId.isBlank()) ? correlationId : UUID.randomUUID().toString();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<FieldErrorDTO> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> new FieldErrorDTO(e.getField(), e.getCode(), e.getDefaultMessage()))
                .toList();

        return ResponseEntity.badRequest().body(
                new ErrorResponseDTO("VALIDATION_ERROR", "Validatiefout(en) in de invoer", resolveCorrelationId(request), fieldErrors));
    }

    @ExceptionHandler(TimeSlotUnavailableException.class)
    public ResponseEntity<ErrorResponseDTO> handleTimeSlotUnavailable(TimeSlotUnavailableException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new ErrorResponseDTO("TIME_SLOT_UNAVAILABLE", ex.getMessage(), resolveCorrelationId(request), List.of()));
    }

    @ExceptionHandler(DailyLimitExceededException.class)
    public ResponseEntity<ErrorResponseDTO> handleDailyLimit(DailyLimitExceededException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new ErrorResponseDTO("DAILY_LIMIT_REACHED", ex.getMessage(), resolveCorrelationId(request), List.of()));
    }

    @ExceptionHandler(TimeSlotLimitExceededException.class)
    public ResponseEntity<ErrorResponseDTO> handleTimeslotLimit(TimeSlotLimitExceededException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                new ErrorResponseDTO("TIMESLOT_LIMIT_REACHED", ex.getMessage(), resolveCorrelationId(request), List.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGeneric(Exception ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ErrorResponseDTO(
                        "INTERNAL_SERVER_ERROR",
                        "Er ging iets mis. Probeer het later opnieuw. Vermeld onderstaande code bij contact met support.",
                        resolveCorrelationId(request),
                        List.of()));
    }
}
