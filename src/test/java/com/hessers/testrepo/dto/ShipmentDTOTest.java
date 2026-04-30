package com.hessers.testrepo.dto;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;

class ShipmentDTOTest {

    @Test
    void testShipmentDTOCreation() {
        LocalDate date = LocalDate.now();
        ShipmentDTO dto = new ShipmentDTO(1L, "Origin", "Destination", "Pending", date, 2L, 3L);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getOrigin()).isEqualTo("Origin");
        assertThat(dto.getDestination()).isEqualTo("Destination");
        assertThat(dto.getStatus()).isEqualTo("Pending");
        assertThat(dto.getDate()).isEqualTo(date);
        assertThat(dto.getCustomerId()).isEqualTo(2L);
        assertThat(dto.getDriverId()).isEqualTo(3L);
    }

    @Test
    void testShipmentDTOSetters() {
        LocalDate date = LocalDate.now();
        ShipmentDTO dto = new ShipmentDTO();
        dto.setId(1L);
        dto.setOrigin("Origin");
        dto.setDestination("Destination");
        dto.setStatus("Pending");
        dto.setDate(date);
        dto.setCustomerId(2L);
        dto.setDriverId(3L);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getOrigin()).isEqualTo("Origin");
        assertThat(dto.getDestination()).isEqualTo("Destination");
        assertThat(dto.getStatus()).isEqualTo("Pending");
        assertThat(dto.getDate()).isEqualTo(date);
        assertThat(dto.getCustomerId()).isEqualTo(2L);
        assertThat(dto.getDriverId()).isEqualTo(3L);
    }

    @Test
    void testShipmentDTODefaultConstructor() {
        ShipmentDTO dto = new ShipmentDTO();

        assertThat(dto.getId()).isNull();
        assertThat(dto.getOrigin()).isNull();
        assertThat(dto.getDestination()).isNull();
        assertThat(dto.getStatus()).isNull();
        assertThat(dto.getDate()).isNull();
        assertThat(dto.getCustomerId()).isNull();
        assertThat(dto.getDriverId()).isNull();
    }

    @Test
    void testShipmentDTOWithNullForeignKeys() {
        LocalDate date = LocalDate.now();
        ShipmentDTO dto = new ShipmentDTO(1L, "Origin", "Destination", "Pending", date, null, null);

        assertThat(dto.getCustomerId()).isNull();
        assertThat(dto.getDriverId()).isNull();
    }
}
