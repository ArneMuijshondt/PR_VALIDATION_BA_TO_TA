package com.hessers.testrepo.service;

import com.hessers.testrepo.model.Driver;
import com.hessers.testrepo.repository.DriverRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DriverService {
    private final DriverRepository driverRepository;

    public DriverService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    public List<Driver> getDrivers(){
        return driverRepository.findAll().stream().sorted((d1, d2) -> d1.getLastName().compareTo(d2.getLastName())).toList();
    }

    public Driver getDriver(long id){
        return driverRepository.findById(id).orElseThrow();
    }

    public Driver createDriver(Driver driver){
        return driverRepository.save(driver);
    }

    public Driver changeDriver(Driver updateDriver, long id){
        updateDriver.setId(id);
        return driverRepository.save(updateDriver);
    }

    public void removeDriver(Driver driver) {
        driverRepository.delete(driver);
    }
}
