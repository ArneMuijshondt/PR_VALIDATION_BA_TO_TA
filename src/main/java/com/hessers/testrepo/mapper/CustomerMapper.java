package com.hessers.testrepo.mapper;

import com.hessers.testrepo.dto.CustomerDTO;
import com.hessers.testrepo.model.Customer;

public class CustomerMapper {
    private CustomerMapper() {
    }

    public static CustomerDTO toDTO(Customer customer) {
        if (customer == null) {
            return null;
        }
        return new CustomerDTO(customer.getId(), customer.getName());
    }

    public static Customer toEntity(CustomerDTO dto) {
        if (dto == null) {
            return null;
        }
        Customer customer = new Customer();
        if (dto.getId() != null) {
            customer.setId(dto.getId());
        }
        customer.setName(dto.getName());
        return customer;
    }
}
