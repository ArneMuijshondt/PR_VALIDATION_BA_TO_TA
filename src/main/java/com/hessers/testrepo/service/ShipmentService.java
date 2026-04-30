package com.hessers.testrepo.service;

import com.hessers.testrepo.model.Shipment;
import com.hessers.testrepo.repository.ShipmentRepository;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class ShipmentService {
    private final ShipmentRepository shipmentRepository;

    public ShipmentService(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    public List<Shipment> getShipments(){
        return shipmentRepository.findAll().stream().sorted((s1, s2) -> s1.getDate().compareTo(s2.getDate())).toList();
    }

    public Shipment getShipment(long id){
        return shipmentRepository.findById(id).orElseThrow();
    }

    public List<Shipment> getShipmentsByCustomer(long customerId){
        return shipmentRepository.findByCustomer_Id(customerId).stream().sorted((s1, s2) -> s1.getDate().compareTo(s2.getDate())).toList();
    }

    public List<Shipment> getShipmentsByDriver(long driverId){
        return shipmentRepository.findByDriver_Id(driverId).stream().sorted((s1, s2) -> s1.getDate().compareTo(s2.getDate())).toList();
    }

    public Shipment createShipment(Shipment shipment) {
        return shipmentRepository.save(shipment);
    }

    public Shipment changeShipment(Shipment updateShipment, long id) {
        updateShipment.setId(id);
        return shipmentRepository.save(updateShipment);
    }

    public void removeShipment(Shipment shipment) {
        shipmentRepository.delete(shipment);
    }
}
