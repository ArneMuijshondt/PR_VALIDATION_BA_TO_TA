package com.hessers.testrepo.controller;

import com.hessers.testrepo.dto.ShipmentDTO;
import com.hessers.testrepo.model.Customer;
import com.hessers.testrepo.model.Driver;
import com.hessers.testrepo.model.Shipment;
import com.hessers.testrepo.service.CustomerService;
import com.hessers.testrepo.service.DriverService;
import com.hessers.testrepo.service.ShipmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ShipmentRestController.class)
class ShipmentRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ShipmentService shipmentService;

    @MockitoBean
    private CustomerService customerService;

    @MockitoBean
    private DriverService driverService;

    private Shipment shipment1;
    private Shipment shipment2;
    private Customer customer;
    private Driver driver;
    private LocalDate testDate;

    @BeforeEach
    void setUp() {
        testDate = LocalDate.now();

        customer = new Customer();
        customer.setId(1L);
        customer.setName("John Doe");

        driver = new Driver();
        driver.setId(2L);
        driver.setFirstName("Jane");
        driver.setLastName("Smith");

        shipment1 = new Shipment();
        shipment1.setId(1L);
        shipment1.setOrigin("London");
        shipment1.setDestination("Paris");
        shipment1.setStatus("Pending");
        shipment1.setDate(testDate);
        shipment1.setCustomer(customer);
        shipment1.setDriver(driver);

        shipment2 = new Shipment();
        shipment2.setId(2L);
        shipment2.setOrigin("Paris");
        shipment2.setDestination("Berlin");
        shipment2.setStatus("Delivered");
        shipment2.setDate(testDate);
        shipment2.setCustomer(customer);
        shipment2.setDriver(driver);
    }

    @Test
    void testGetAllShipments() throws Exception {
        when(shipmentService.getShipments()).thenReturn(List.of(shipment1, shipment2));

        mockMvc.perform(get("/api/shipments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].origin").value("London"))
            .andExpect(jsonPath("$[1].id").value(2))
            .andExpect(jsonPath("$[1].origin").value("Paris"));

        verify(shipmentService).getShipments();
    }

    @Test
    void testGetShipmentById() throws Exception {
        when(shipmentService.getShipment(1L)).thenReturn(shipment1);

        mockMvc.perform(get("/api/shipments/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.origin").value("London"))
            .andExpect(jsonPath("$.destination").value("Paris"));

        verify(shipmentService).getShipment(1L);
    }

    @Test
    void testGetShipmentsByCustomer() throws Exception {
        when(shipmentService.getShipmentsByCustomer(1L)).thenReturn(List.of(shipment1));

        mockMvc.perform(get("/api/shipments/customer/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].customerId").value(1));

        verify(shipmentService).getShipmentsByCustomer(1L);
    }

    @Test
    void testGetShipmentsByDriver() throws Exception {
        when(shipmentService.getShipmentsByDriver(2L)).thenReturn(List.of(shipment1, shipment2));

        mockMvc.perform(get("/api/shipments/driver/2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].driverId").value(2))
            .andExpect(jsonPath("$[1].driverId").value(2));

        verify(shipmentService).getShipmentsByDriver(2L);
    }

    @ParameterizedTest
    @MethodSource("createShipmentRequests")
    void testCreateShipment(Long customerId, Long driverId) throws Exception {
        when(shipmentService.createShipment(any(Shipment.class))).thenReturn(shipment1);

        if (customerId != null) {
            when(customerService.getCustomer(customerId)).thenReturn(customer);
        }
        if (driverId != null) {
            when(driverService.getDriver(driverId)).thenReturn(driver);
        }

        ShipmentDTO shipmentDTO = new ShipmentDTO();
        shipmentDTO.setOrigin("London");
        shipmentDTO.setDestination("Paris");
        shipmentDTO.setCustomerId(customerId);
        shipmentDTO.setDriverId(driverId);

        mockMvc.perform(post("/api/shipments")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(shipmentDTO)))
            .andExpect(status().isOk());

        verify(shipmentService).createShipment(any(Shipment.class));

        if (customerId != null) {
            verify(customerService).getCustomer(customerId);
        } else {
            verify(customerService, never()).getCustomer(anyLong());
        }

        if (driverId != null) {
            verify(driverService).getDriver(driverId);
        } else {
            verify(driverService, never()).getDriver(anyLong());
        }
    }

    private static Stream<Arguments> createShipmentRequests() {
        return Stream.of(
            Arguments.of(null, null),
            Arguments.of(1L, null),
            Arguments.of(1L, 2L)
        );
    }

    @Test
    void testUpdateShipment() throws Exception {
        ShipmentDTO updateDTO = new ShipmentDTO(1L, "Updated", "Paris", "Pending", testDate, 1L, 2L);

        when(customerService.getCustomer(1L)).thenReturn(customer);
        when(driverService.getDriver(2L)).thenReturn(driver);
        when(shipmentService.changeShipment(any(Shipment.class), eq(1L))).thenReturn(shipment1);

        mockMvc.perform(put("/api/shipments/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(updateDTO)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));

        verify(shipmentService).changeShipment(any(Shipment.class), eq(1L));
    }

    @Test
    void testDeleteShipment() throws Exception {
        ShipmentDTO shipmentDTO = new ShipmentDTO(1L, "London", "Paris", "Pending", testDate, 1L, 2L);

        when(customerService.getCustomer(1L)).thenReturn(customer);
        when(driverService.getDriver(2L)).thenReturn(driver);

        mockMvc.perform(delete("/api/shipments")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(shipmentDTO)))
            .andExpect(status().isOk());

        verify(shipmentService).removeShipment(any(Shipment.class));
    }


    @Test
    void testGetShipmentsByCustomerEmpty() throws Exception {
        when(shipmentService.getShipmentsByCustomer(99L)).thenReturn(List.of());

        mockMvc.perform(get("/api/shipments/customer/99"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));

        verify(shipmentService).getShipmentsByCustomer(99L);
    }

    @Test
    void testGetShipmentsByDriverEmpty() throws Exception {
        when(shipmentService.getShipmentsByDriver(99L)).thenReturn(List.of());

        mockMvc.perform(get("/api/shipments/driver/99"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));

        verify(shipmentService).getShipmentsByDriver(99L);
    }

    @Test
    void testGetAllShipmentsEmpty() throws Exception {
        when(shipmentService.getShipments()).thenReturn(List.of());

        mockMvc.perform(get("/api/shipments"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));

        verify(shipmentService).getShipments();
    }

    @Test
    void testShipmentDTOReturnsOnlyForeignKeyIds() throws Exception {
        when(shipmentService.getShipment(1L)).thenReturn(shipment1);

        mockMvc.perform(get("/api/shipments/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.customerId").value(1))
            .andExpect(jsonPath("$.driverId").value(2))
            .andExpect(jsonPath("$.customer").doesNotExist())
            .andExpect(jsonPath("$.driver").doesNotExist());

        verify(shipmentService).getShipment(1L);
    }

}
