package com.hessers.testrepo.controller;

import tools.jackson.databind.ObjectMapper;
import com.hessers.testrepo.model.Customer;
import com.hessers.testrepo.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CustomerRestController.class)
class CustomerRestControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    CustomerService customerService;

    private Customer alice;
    private Customer bob;

    @BeforeEach
    void setUp() {
        alice = new Customer();
        alice.setId(1L);
        alice.setName("Alice Anderson");
        alice.setAddress("1 Alpha St");

        bob = new Customer();
        bob.setId(2L);
        bob.setName("Bob Zimmerman");
        bob.setAddress("2 Beta Ave");
    }

    // --- GET /api/customers ---

    @Test
    void getCustomers_returnsOkWithList() throws Exception {
        when(customerService.getCustomers()).thenReturn(List.of(alice, bob));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Alice Anderson"))
                .andExpect(jsonPath("$[1].name").value("Bob Zimmerman"));
    }

    @Test
    void getCustomers_returnsEmptyList() throws Exception {
        when(customerService.getCustomers()).thenReturn(List.of());

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // --- POST /api/customers ---

    @Test
    void createCustomer_returnsCreatedCustomer() throws Exception {
        when(customerService.createCustomer(any(Customer.class))).thenReturn(alice);

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alice)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice Anderson"));
    }

    @Test
    void createCustomer_delegatesToService() throws Exception {
        when(customerService.createCustomer(any(Customer.class))).thenReturn(alice);

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alice)))
                .andExpect(status().isOk());

        verify(customerService, times(1)).createCustomer(any(Customer.class));
    }

    // --- PUT /api/customers/{id} ---

    @Test
    void changeCustomer_returnsUpdatedCustomer() throws Exception {
        when(customerService.changeCustomer(any(Customer.class), eq(1L))).thenReturn(alice);

        mockMvc.perform(put("/api/customers/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alice)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice Anderson"));
    }

    @Test
    void changeCustomer_delegatesToServiceWithCorrectId() throws Exception {
        when(customerService.changeCustomer(any(Customer.class), eq(2L))).thenReturn(bob);

        mockMvc.perform(put("/api/customers/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bob)))
                .andExpect(status().isOk());

        verify(customerService, times(1)).changeCustomer(any(Customer.class), eq(2L));
    }

    // --- DELETE /api/customers ---

    @Test
    void removeCustomer_returnsOk() throws Exception {
        doNothing().when(customerService).removeCustomer(any(Customer.class));

        mockMvc.perform(delete("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alice)))
                .andExpect(status().isOk());
    }

    @Test
    void removeCustomer_delegatesToService() throws Exception {
        doNothing().when(customerService).removeCustomer(any(Customer.class));

        mockMvc.perform(delete("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(alice)))
                .andExpect(status().isOk());

        verify(customerService, times(1)).removeCustomer(any(Customer.class));
    }
}
