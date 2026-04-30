package com.hessers.testrepo.service;

import com.hessers.testrepo.model.Driver;
import com.hessers.testrepo.repository.DriverRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DriverServiceTest {

    @Mock
    private DriverRepository driverRepository;

    @InjectMocks
    private DriverService driverService;

    private Driver driver1;
    private Driver driver2;

    @BeforeEach
    void setUp() {
        driver1 = new Driver();
        driver1.setId(1L);
        driver1.setFirstName("John");
        driver1.setLastName("Doe");

        driver2 = new Driver();
        driver2.setId(2L);
        driver2.setFirstName("Jane");
        driver2.setLastName("Smith");
    }

    @Test
    void testGetDrivers() {
        when(driverRepository.findAll()).thenReturn(List.of(driver1, driver2));

        List<Driver> result = driverService.getDrivers();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getLastName()).isEqualTo("Doe");
        assertThat(result.get(1).getLastName()).isEqualTo("Smith");
        verify(driverRepository).findAll();
    }

    @Test
    void testGetDriver() {
        when(driverRepository.findById(1L)).thenReturn(Optional.of(driver1));

        Driver result = driverService.getDriver(1L);

        assertThat(result).isEqualTo(driver1);
        verify(driverRepository).findById(1L);
    }

    @Test
    void testGetDriverNotFound() {
        when(driverRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> driverService.getDriver(99L))
            .isInstanceOf(java.util.NoSuchElementException.class);
        verify(driverRepository).findById(99L);
    }

    @Test
    void testCreateDriver() {
        when(driverRepository.save(driver1)).thenReturn(driver1);

        Driver result = driverService.createDriver(driver1);

        assertThat(result).isEqualTo(driver1);
        verify(driverRepository).save(driver1);
    }

    @Test
    void testChangeDriver() {
        driver1.setFirstName("Updated");
        when(driverRepository.save(driver1)).thenReturn(driver1);

        Driver result = driverService.changeDriver(driver1, 1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getFirstName()).isEqualTo("Updated");
        verify(driverRepository).save(driver1);
    }

    @Test
    void testChangeDriverSetsId() {
        Driver updateDriver = new Driver();
        updateDriver.setFirstName("John");
        when(driverRepository.save(updateDriver)).thenReturn(updateDriver);

        driverService.changeDriver(updateDriver, 5L);

        assertThat(updateDriver.getId()).isEqualTo(5L);
        verify(driverRepository).save(updateDriver);
    }

    @Test
    void testRemoveDriver() {
        driverService.removeDriver(driver1);

        verify(driverRepository).delete(driver1);
    }

    @Test
    void testGetDriversSorted() {
        Driver driver3 = new Driver();
        driver3.setId(3L);
        driver3.setFirstName("Adam");
        driver3.setLastName("Brown");

        when(driverRepository.findAll()).thenReturn(List.of(driver1, driver2, driver3));

        List<Driver> result = driverService.getDrivers();

        assertThat(result).hasSize(3);
        assertThat(result.get(0).getLastName()).isEqualTo("Brown");
        assertThat(result.get(1).getLastName()).isEqualTo("Doe");
        assertThat(result.get(2).getLastName()).isEqualTo("Smith");
    }

    @Test
    void testGetDriversEmpty() {
        when(driverRepository.findAll()).thenReturn(List.of());

        List<Driver> result = driverService.getDrivers();

        assertThat(result).isEmpty();
        verify(driverRepository).findAll();
    }
}
