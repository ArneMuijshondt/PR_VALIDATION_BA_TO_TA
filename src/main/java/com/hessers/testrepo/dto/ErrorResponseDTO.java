package com.hessers.testrepo.dto;

import java.util.List;

public class ErrorResponseDTO {

    private String errorCode;
    private String message;
    private String correlationId;
    private List<FieldErrorDTO> fieldErrors;

    public ErrorResponseDTO() {}

    public ErrorResponseDTO(String errorCode, String message, String correlationId, List<FieldErrorDTO> fieldErrors) {
        this.errorCode = errorCode;
        this.message = message;
        this.correlationId = correlationId;
        this.fieldErrors = fieldErrors;
    }

    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }

    public List<FieldErrorDTO> getFieldErrors() { return fieldErrors; }
    public void setFieldErrors(List<FieldErrorDTO> fieldErrors) { this.fieldErrors = fieldErrors; }
}
