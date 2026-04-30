package com.hessers.testrepo.service;

import com.hessers.testrepo.model.Customer;
import com.hessers.testrepo.model.Driver;
import com.hessers.testrepo.model.Shipment;
import com.hessers.testrepo.repository.ShipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShipmentServiceTest {

    @Mock
    ShipmentRepository shipmentRepository;

    @InjectMocks
    ShipmentService shipmentService;

    private Shipment shipment1;
    private Shipment shipment2;
    private Shipment shipment3;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setName("Alice Zimmerman");

        Driver driver = new Driver();
        driver.setId(1L);
        driver.setFirstName("John");
        driver.setLastName("Doe");

        shipment1 = new Shipment();
        shipment1.setId(1L);
        shipment1.setOrigin("Antwerp");
        shipment1.setDestination("Brussels");
        shipment1.setStatus("delivered");
        shipment1.setDate(LocalDate.of(2024, 1, 10));
        shipment1.setCustomer(customer);
        shipment1.setDriver(driver);

        shipment2 = new Shipment();
        shipment2.setId(2L);
        shipment2.setOrigin("Ghent");
        shipment2.setDestination("Liege");
        shipment2.setStatus("pending");
        shipment2.setDate(LocalDate.of(2024, 3, 5));
        shipment2.setCustomer(customer);
        shipment2.setDriver(driver);

        shipment3 = new Shipment();
        shipment3.setId(3L);
        shipment3.setOrigin("Bruges");
        shipment3.setDestination("Namur");
        shipment3.setStatus("in transit");
        shipment3.setDate(LocalDate.of(2024, 2, 20));
        shipment3.setCustomer(customer);
        shipment3.setDriver(driver);
    }

    // --- getShipments ---

    @Test
    void getShipments_returnsSortedByDate() {
        when(shipmentRepository.findAll()).thenReturn(List.of(shipment2, shipment1, shipment3));

        List<Shipment> result = shipmentService.getShipments();

        assertThat(result).extracting(Shipment::getDate)
                .containsExactly(
                        LocalDate.of(2024, 1, 10),
                        LocalDate.of(2024, 2, 20),
                        LocalDate.of(2024, 3, 5)
                );
    }

    @Test
    void getShipments_returnsEmptyListWhenNoShipments() {
        when(shipmentRepository.findAll()).thenReturn(List.of());

        List<Shipment> result = shipmentService.getShipments();

        assertThat(result).isEmpty();
    }

    @Test
    void getShipments_returnsSingleShipment() {
        when(shipmentRepository.findAll()).thenReturn(List.of(shipment1));

        List<Shipment> result = shipmentService.getShipments();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDate()).isEqualTo(LocalDate.of(2024, 1, 10));
    }

    // --- createShipment ---

    @Test
    void createShipment_savesAndReturnsShipment() {
        when(shipmentRepository.save(shipment1)).thenReturn(shipment1);

        Shipment result = shipmentService.createShipment(shipment1);

        assertThat(result).isEqualTo(shipment1);
        verify(shipmentRepository, times(1)).save(shipment1);
    }

    @Test
    void createShipment_delegatesToRepository() {
        Shipment newShipment = new Shipment();
        newShipment.setOrigin("Hasselt");
        newShipment.setDestination("Leuven");
        newShipment.setStatus("pending");
        newShipment.setDate(LocalDate.of(2024, 4, 1));
        when(shipmentRepository.save(newShipment)).thenReturn(newShipment);

        Shipment result = shipmentService.createShipment(newShipment);

        assertThat(result.getOrigin()).isEqualTo("Hasselt");
        assertThat(result.getDestination()).isEqualTo("Leuven");
    }

    // --- changeShipment ---

    @Test
    void changeShipment_setsIdOnEntityBeforeSaving() {
        Shipment update = new Shipment();
        update.setOrigin("Mechelen");
        update.setDestination("Tournai");
        update.setDate(LocalDate.of(2024, 5, 15));
        when(shipmentRepository.save(update)).thenReturn(update);

        shipmentService.changeShipment(update, 42L);

        assertThat(update.getId()).isEqualTo(42L);
        verify(shipmentRepository, times(1)).save(update);
    }

    @Test
    void changeShipment_returnsUpdatedShipment() {
        when(shipmentRepository.save(shipment1)).thenReturn(shipment1);

        Shipment result = shipmentService.changeShipment(shipment1, 1L);

        assertThat(result).isEqualTo(shipment1);
    }

    // --- removeShipment ---

    @Test
    void removeShipment_callsRepositoryDelete() {
        shipmentService.removeShipment(shipment1);

        verify(shipmentRepository, times(1)).delete(shipment1);
    }

    @Test
    void removeShipment_doesNotInteractWithRepositoryBeyondDelete() {
        shipmentService.removeShipment(shipment2);

        verify(shipmentRepository, only()).delete(shipment2);
    }
}
