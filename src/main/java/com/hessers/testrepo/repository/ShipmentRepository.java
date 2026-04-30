package com.hessers.testrepo.repository;


import com.hessers.testrepo.model.Shipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    List<Shipment> findByCustomer_Id(long customerId);
    List<Shipment> findByDriver_Id(long driverId);
}
