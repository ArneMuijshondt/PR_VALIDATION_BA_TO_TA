package com.hessers.testrepo.service;

import com.hessers.testrepo.model.Customer;
import com.hessers.testrepo.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getCustomers(){
        return customerRepository.findAll().stream().sorted((c1, c2) -> c1.getName().compareTo(c2.getName())).toList();
    }

    public Customer getCustomer(long id){
        return customerRepository.findById(id).orElseThrow();
    }

    public Customer createCustomer(Customer customer){
        return customerRepository.save(customer);
    }

    public Customer changeCustomer(Customer updateCustomer, long id){
        updateCustomer.setId(id);
        return customerRepository.save(updateCustomer);
    }

    public void removeCustomer(Customer customer){
        customerRepository.delete(customer);
    }
}
