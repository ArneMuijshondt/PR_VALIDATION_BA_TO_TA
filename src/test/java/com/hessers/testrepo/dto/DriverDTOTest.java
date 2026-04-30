package com.hessers.testrepo.dto;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class DriverDTOTest {

    @Test
    void testDriverDTOCreation() {
        DriverDTO dto = new DriverDTO(1L, "John", "Doe");

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getFirstName()).isEqualTo("John");
        assertThat(dto.getLastName()).isEqualTo("Doe");
    }

    @Test
    void testDriverDTOSetters() {
        DriverDTO dto = new DriverDTO();
        dto.setId(2L);
        dto.setFirstName("Jane");
        dto.setLastName("Smith");

        assertThat(dto.getId()).isEqualTo(2L);
        assertThat(dto.getFirstName()).isEqualTo("Jane");
        assertThat(dto.getLastName()).isEqualTo("Smith");
    }

    @Test
    void testDriverDTODefaultConstructor() {
        DriverDTO dto = new DriverDTO();

        assertThat(dto.getId()).isNull();
        assertThat(dto.getFirstName()).isNull();
        assertThat(dto.getLastName()).isNull();
    }
}
