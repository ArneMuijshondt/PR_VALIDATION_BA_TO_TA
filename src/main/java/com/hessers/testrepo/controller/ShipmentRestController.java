package com.hessers.testrepo.controller;

import com.hessers.testrepo.dto.ShipmentDTO;
import com.hessers.testrepo.mapper.ShipmentMapper;
import com.hessers.testrepo.model.Customer;
import com.hessers.testrepo.model.Driver;
import com.hessers.testrepo.model.Shipment;
import com.hessers.testrepo.service.CustomerService;
import com.hessers.testrepo.service.DriverService;
import com.hessers.testrepo.service.ShipmentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ShipmentRestController {
    private final ShipmentService shipmentService;
    private final CustomerService customerService;
    private final DriverService driverService;

    public ShipmentRestController(ShipmentService shipmentService, CustomerService customerService, DriverService driverService) {
        this.shipmentService = shipmentService;
        this.customerService = customerService;
        this.driverService = driverService;
    }

    @GetMapping("/shipments")
    public List<ShipmentDTO> getShipments() {
        return shipmentService.getShipments().stream()
            .map(ShipmentMapper::toDTO)
            .toList();
    }

    @GetMapping("/shipments/{id}")
    public ShipmentDTO getShipment(@PathVariable long id) {
        return ShipmentMapper.toDTO(shipmentService.getShipment(id));
    }

    @GetMapping("/shipments/customer/{customerId}")
    public List<ShipmentDTO> getShipmentsByCustomer(@PathVariable long customerId) {
        return shipmentService.getShipmentsByCustomer(customerId).stream()
            .map(ShipmentMapper::toDTO)
            .toList();
    }

    @GetMapping("/shipments/driver/{driverId}")
    public List<ShipmentDTO> getShipmentsByDriver(@PathVariable long driverId) {
        return shipmentService.getShipmentsByDriver(driverId).stream()
            .map(ShipmentMapper::toDTO)
            .toList();
    }

    @PostMapping("/shipments")
    public ShipmentDTO createShipment(@RequestBody ShipmentDTO shipmentDTO) {
        Customer customer = shipmentDTO.getCustomerId() != null ? customerService.getCustomer(shipmentDTO.getCustomerId()) : null;
        Driver driver = shipmentDTO.getDriverId() != null ? driverService.getDriver(shipmentDTO.getDriverId()) : null;
        Shipment shipment = ShipmentMapper.toEntity(shipmentDTO, customer, driver);
        return ShipmentMapper.toDTO(shipmentService.createShipment(shipment));
    }

    @PutMapping("/shipments/{id}")
    public ShipmentDTO changeShipment(@RequestBody ShipmentDTO updateDTO, @PathVariable long id) {
        Customer customer = updateDTO.getCustomerId() != null ? customerService.getCustomer(updateDTO.getCustomerId()) : null;
        Driver driver = updateDTO.getDriverId() != null ? driverService.getDriver(updateDTO.getDriverId()) : null;
        Shipment updateShipment = ShipmentMapper.toEntity(updateDTO, customer, driver);
        return ShipmentMapper.toDTO(shipmentService.changeShipment(updateShipment, id));
    }

    @DeleteMapping("/shipments")
    public void removeShipment(@RequestBody ShipmentDTO shipmentDTO) {
        Customer customer = shipmentDTO.getCustomerId() != null ? customerService.getCustomer(shipmentDTO.getCustomerId()) : null;
        Driver driver = shipmentDTO.getDriverId() != null ? driverService.getDriver(shipmentDTO.getDriverId()) : null;
        Shipment shipment = ShipmentMapper.toEntity(shipmentDTO, customer, driver);
        shipmentService.removeShipment(shipment);
    }
}
