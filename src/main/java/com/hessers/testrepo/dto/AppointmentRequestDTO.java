package com.hessers.testrepo.dto;

import com.hessers.testrepo.validation.ValidTimeSlot;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class AppointmentRequestDTO {

    @NotBlank(message = "Naam is verplicht")
    @Size(min = 2, max = 100, message = "Naam moet tussen 2 en 100 tekens zijn")
    private String customerName;

    @NotBlank(message = "E-mailadres is verplicht")
    @Email(message = "Ongeldig e-mailadres")
    private String email;

    @NotNull(message = "Datum is verplicht")
    @Future(message = "Datum moet in de toekomst liggen")
    private LocalDate date;

    @NotBlank(message = "Tijdslot is verplicht")
    @ValidTimeSlot
    private String timeSlot;

    public AppointmentRequestDTO() {}

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
}
