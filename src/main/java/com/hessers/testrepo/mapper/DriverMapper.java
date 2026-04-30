package com.hessers.testrepo.mapper;

import com.hessers.testrepo.dto.DriverDTO;
import com.hessers.testrepo.model.Driver;

public class DriverMapper {
    private DriverMapper() {
    }

    public static DriverDTO toDTO(Driver driver) {
        if (driver == null) {
            return null;
        }
        return new DriverDTO(driver.getId(), driver.getFirstName(), driver.getLastName());
    }

    public static Driver toEntity(DriverDTO dto) {
        if (dto == null) {
            return null;
        }
        Driver driver = new Driver();
        if (dto.getId() != null) {
            driver.setId(dto.getId());
        }
        driver.setFirstName(dto.getFirstName());
        driver.setLastName(dto.getLastName());
        return driver;
    }
}
