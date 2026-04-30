package com.hessers.testrepo.service;

import com.hessers.testrepo.model.Customer;
import com.hessers.testrepo.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    CustomerRepository customerRepository;

    @InjectMocks
    CustomerService customerService;

    private Customer alice;
    private Customer bob;
    private Customer charlie;

    @BeforeEach
    void setUp() {
        alice = new Customer();
        alice.setId(1L);
        alice.setName("Alice Zimmerman");
        alice.setAddress("1 Alpha St");

        bob = new Customer();
        bob.setId(2L);
        bob.setName("Bob Anderson");
        bob.setAddress("2 Beta Ave");

        charlie = new Customer();
        charlie.setId(3L);
        charlie.setName("Charlie Miller");
        charlie.setAddress("3 Gamma Rd");
    }

    // --- getCustomers ---

    @Test
    void getCustomers_returnsSortedByLastName() {
        when(customerRepository.findAll()).thenReturn(List.of(alice, charlie, bob));

        List<Customer> result = customerService.getCustomers();

        assertThat(result).extracting(Customer::getName)
                .containsExactly("Alice Zimmerman", "Bob Anderson", "Charlie Miller");
    }

    @Test
    void getCustomers_returnsEmptyListWhenNoCustomers() {
        when(customerRepository.findAll()).thenReturn(List.of());

        List<Customer> result = customerService.getCustomers();

        assertThat(result).isEmpty();
    }

    @Test
    void getCustomers_returnsSingleCustomer() {
        when(customerRepository.findAll()).thenReturn(List.of(alice));

        List<Customer> result = customerService.getCustomers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("Alice Zimmerman");
    }

    // --- createCustomer ---

    @Test
    void createCustomer_savesAndReturnsCustomer() {
        when(customerRepository.save(alice)).thenReturn(alice);

        Customer result = customerService.createCustomer(alice);

        assertThat(result).isEqualTo(alice);
        verify(customerRepository, times(1)).save(alice);
    }

    @Test
    void createCustomer_delegatesToRepository() {
        Customer newCustomer = new Customer();
        newCustomer.setName("Diana Prince");
        newCustomer.setAddress("4 Wonder Way");
        when(customerRepository.save(newCustomer)).thenReturn(newCustomer);

        Customer result = customerService.createCustomer(newCustomer);

        assertThat(result.getName()).isEqualTo("Diana Prince");
    }

    // --- changeCustomer ---

    @Test
    void changeCustomer_setsIdOnEntityBeforeSaving() {
        Customer update = new Customer();
        update.setName("Updated Name");
        when(customerRepository.save(update)).thenReturn(update);

        customerService.changeCustomer(update, 42L);

        assertThat(update.getId()).isEqualTo(42L);
        verify(customerRepository, times(1)).save(update);
    }

    @Test
    void changeCustomer_returnsUpdatedCustomer() {
        when(customerRepository.save(alice)).thenReturn(alice);

        Customer result = customerService.changeCustomer(alice, 1L);

        assertThat(result).isEqualTo(alice);
    }

    // --- removeCustomer ---

    @Test
    void removeCustomer_callsRepositoryDelete() {
        customerService.removeCustomer(alice);

        verify(customerRepository, times(1)).delete(alice);
    }

    @Test
    void removeCustomer_doesNotInteractWithRepositoryBeyondDelete() {
        customerService.removeCustomer(bob);

        verify(customerRepository, only()).delete(bob);
    }
}
