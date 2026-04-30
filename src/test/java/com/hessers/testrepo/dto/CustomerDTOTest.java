package com.hessers.testrepo.dto;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class CustomerDTOTest {

    @Test
    void testCustomerDTOCreation() {
        CustomerDTO dto = new CustomerDTO(1L, "John Doe");

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("John Doe");
    }

    @Test
    void testCustomerDTOSetters() {
        CustomerDTO dto = new CustomerDTO();
        dto.setId(2L);
        dto.setName("Jane Smith");

        assertThat(dto.getId()).isEqualTo(2L);
        assertThat(dto.getName()).isEqualTo("Jane Smith");
    }

    @Test
    void testCustomerDTODefaultConstructor() {
        CustomerDTO dto = new CustomerDTO();

        assertThat(dto.getId()).isNull();
        assertThat(dto.getName()).isNull();
    }
}
