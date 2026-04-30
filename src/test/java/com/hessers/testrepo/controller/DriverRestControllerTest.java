package com.hessers.testrepo.controller;

import com.hessers.testrepo.dto.DriverDTO;
import com.hessers.testrepo.model.Driver;
import com.hessers.testrepo.service.DriverService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DriverRestController.class)
class DriverRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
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
    void testGetAllDrivers() throws Exception {
        when(driverService.getDrivers()).thenReturn(List.of(driver1, driver2));

        mockMvc.perform(get("/api/drivers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].firstName").value("John"))
            .andExpect(jsonPath("$[0].lastName").value("Doe"))
            .andExpect(jsonPath("$[1].id").value(2))
            .andExpect(jsonPath("$[1].firstName").value("Jane"))
            .andExpect(jsonPath("$[1].lastName").value("Smith"));

        verify(driverService).getDrivers();
    }

    @Test
    void testGetDriverById() throws Exception {
        when(driverService.getDriver(1L)).thenReturn(driver1);

        mockMvc.perform(get("/api/drivers/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.firstName").value("John"))
            .andExpect(jsonPath("$.lastName").value("Doe"));

        verify(driverService).getDriver(1L);
    }

    @Test
    void testCreateDriver() throws Exception {
        when(driverService.createDriver(any(Driver.class))).thenReturn(driver1);

        DriverDTO driverDTO = new DriverDTO();
        driverDTO.setFirstName("John");
        driverDTO.setLastName("Doe");

        mockMvc.perform(post("/api/drivers")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(driverDTO)))
            .andExpect(status().isOk());

        verify(driverService).createDriver(any(Driver.class));
    }

    @Test
    void testUpdateDriver() throws Exception {
        DriverDTO updateDTO = new DriverDTO(1L, "Updated", "Doe");

        when(driverService.changeDriver(any(Driver.class), eq(1L))).thenReturn(driver1);

        mockMvc.perform(put("/api/drivers/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(updateDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));

        verify(driverService).changeDriver(any(Driver.class), eq(1L));
    }

    @Test
    void testDeleteDriver() throws Exception {
        DriverDTO driverDTO = new DriverDTO(1L, "John", "Doe");

        mockMvc.perform(delete("/api/drivers")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(driverDTO)))
            .andExpect(status().isOk());

        verify(driverService).removeDriver(any(Driver.class));
    }

    @Test
    void testGetAllDriversEmpty() throws Exception {
        when(driverService.getDrivers()).thenReturn(List.of());

        mockMvc.perform(get("/api/drivers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$.length()").value(0));

        verify(driverService).getDrivers();
    }

    @Test
    void testGetDriverByIdReturnsDTO() throws Exception {
        when(driverService.getDriver(2L)).thenReturn(driver2);

        mockMvc.perform(get("/api/drivers/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.lastName").value("Smith"));

        verify(driverService).getDriver(2L);
    }

    @Test
    void testCreateDriverWithMinimalData() throws Exception {
        when(driverService.createDriver(any(Driver.class))).thenReturn(driver2);

        DriverDTO driverDTO = new DriverDTO();
        driverDTO.setFirstName("Jane");
        driverDTO.setLastName("Smith");

        mockMvc.perform(post("/api/drivers")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(driverDTO)))
            .andExpect(status().isOk());

        verify(driverService).createDriver(any(Driver.class));
    }

    @Test
    void testUpdateDriverPreservesId() throws Exception {
        driver1.setFirstName("UpdatedName");
        DriverDTO updateDTO = new DriverDTO(1L, "UpdatedName", "Doe");

        when(driverService.changeDriver(any(Driver.class), eq(1L))).thenReturn(driver1);

        mockMvc.perform(put("/api/drivers/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(updateDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.firstName").value("UpdatedName"));

        verify(driverService).changeDriver(any(Driver.class), eq(1L));
    }
}
