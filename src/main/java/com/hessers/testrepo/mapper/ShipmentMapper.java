package com.hessers.testrepo.mapper;

import com.hessers.testrepo.dto.ShipmentDTO;
import com.hessers.testrepo.model.Customer;
import com.hessers.testrepo.model.Driver;
import com.hessers.testrepo.model.Shipment;

public class ShipmentMapper {
    private ShipmentMapper() {
    }

    public static ShipmentDTO toDTO(Shipment shipment) {
        if (shipment == null) {
            return null;
        }
        return new ShipmentDTO(
            shipment.getId(),
            shipment.getOrigin(),
            shipment.getDestination(),
            shipment.getStatus(),
            shipment.getDate(),
            shipment.getCustomer() != null ? shipment.getCustomer().getId() : null,
            shipment.getDriver() != null ? shipment.getDriver().getId() : null
        );
    }

    public static Shipment toEntity(ShipmentDTO dto, Customer customer, Driver driver) {
        if (dto == null) {
            return null;
        }
        Shipment shipment = new Shipment();
        if (dto.getId() != null) {
            shipment.setId(dto.getId());
        }
        shipment.setOrigin(dto.getOrigin());
        shipment.setDestination(dto.getDestination());
        shipment.setStatus(dto.getStatus());
        shipment.setDate(dto.getDate());
        shipment.setCustomer(customer);
        shipment.setDriver(driver);
        return shipment;
    }
}
