package com.hessers.testrepo.dto;

import java.time.LocalDate;

public class ShipmentDTO {
    private Long id;
    private String origin;
    private String destination;
    private String status;
    private LocalDate date;
    private Long customerId;
    private Long driverId;

    public ShipmentDTO() {}

    public ShipmentDTO(Long id, String origin, String destination, String status, LocalDate date, Long customerId, Long driverId) {
        this.id = id;
        this.origin = origin;
        this.destination = destination;
        this.status = status;
        this.date = date;
        this.customerId = customerId;
        this.driverId = driverId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getDriverId() {
        return driverId;
    }

    public void setDriverId(Long driverId) {
        this.driverId = driverId;
    }
}
