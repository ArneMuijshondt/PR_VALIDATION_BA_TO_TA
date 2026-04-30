package com.hessers.testrepo.controller;

import com.hessers.testrepo.dto.DriverDTO;
import com.hessers.testrepo.mapper.DriverMapper;
import com.hessers.testrepo.model.Driver;
import com.hessers.testrepo.service.DriverService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class DriverRestController {
    private final DriverService driverService;

    public DriverRestController(DriverService driverService) {
        this.driverService = driverService;
    }

    @GetMapping("/drivers")
    public List<DriverDTO> getDrivers(){
        return driverService.getDrivers().stream()
            .map(DriverMapper::toDTO)
            .toList();
    }

    @GetMapping("/drivers/{id}")
    public DriverDTO getDriver(@PathVariable long id){
        return DriverMapper.toDTO(driverService.getDriver(id));
    }

    @PostMapping("/drivers")
    public DriverDTO createDriver(@RequestBody DriverDTO driverDTO){
        Driver driver = DriverMapper.toEntity(driverDTO);
        return DriverMapper.toDTO(driverService.createDriver(driver));
    }

    @PutMapping("/drivers/{id}")
    public DriverDTO changeDriver(@RequestBody DriverDTO updateDTO, @PathVariable long id){
        Driver updateDriver = DriverMapper.toEntity(updateDTO);
        return DriverMapper.toDTO(driverService.changeDriver(updateDriver, id));
    }

    @DeleteMapping("/drivers")
    public void removeDriver(@RequestBody DriverDTO driverDTO) {
        Driver driver = DriverMapper.toEntity(driverDTO);
        driverService.removeDriver(driver);
    }
}
