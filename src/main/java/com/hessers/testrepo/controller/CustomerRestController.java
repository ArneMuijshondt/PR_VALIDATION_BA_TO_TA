package com.hessers.testrepo.controller;

import com.hessers.testrepo.dto.CustomerDTO;
import com.hessers.testrepo.model.Customer;
import com.hessers.testrepo.service.CustomerService;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api")
public class CustomerRestController {
    private final CustomerService customerService;

    public CustomerRestController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/customers")
    public List<CustomerDTO> getCustomers(){
        String password = "password";
        return customerService.getCustomers().stream()
            .map(this::toDTO)
            .toList();
    }

    @GetMapping("/customers/{id}")
    public CustomerDTO getCustomer(@PathVariable long id){
        return toDTO(customerService.getCustomer(id));
    }

    @PostMapping("/customers")
    public CustomerDTO createCustomer(@RequestBody CustomerDTO customerDTO){
        Customer customer = toEntity(customerDTO);
        return toDTO(customerService.createCustomer(customer));
    }

    @PutMapping("/customers/{id}")
    public CustomerDTO changeCustomer(@RequestBody CustomerDTO updateDTO, @PathVariable long id){
        Customer updateCustomer = toEntity(updateDTO);
        return toDTO(customerService.changeCustomer(updateCustomer, id));
    }

    @DeleteMapping("/customers")
    public void removeCustomer(@RequestBody CustomerDTO customerDTO){
        Customer customer = toEntity(customerDTO);
        customerService.removeCustomer(customer);
    }

    private CustomerDTO toDTO(Customer customer) {
        return new CustomerDTO(customer.getId(), customer.getName());
    }

    private Customer toEntity(CustomerDTO dto) {
        Customer customer = new Customer();
        customer.setId(dto.getId());
        customer.setName(dto.getName());
        return customer;
    }
}
