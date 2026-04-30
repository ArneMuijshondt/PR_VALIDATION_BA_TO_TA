package com.hessers.testrepo.dto;

public class AppointmentResponseDTO {

    private String appointmentNumber;
    private String status;

    public AppointmentResponseDTO() {}

    public AppointmentResponseDTO(String appointmentNumber, String status) {
        this.appointmentNumber = appointmentNumber;
        this.status = status;
    }

    public String getAppointmentNumber() { return appointmentNumber; }
    public void setAppointmentNumber(String appointmentNumber) { this.appointmentNumber = appointmentNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
