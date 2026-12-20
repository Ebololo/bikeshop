package com.example.bikeshop.repository;

import com.example.bikeshop.model.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    List<Customer> findAll();
    Optional<Customer> findById(long id);
    Optional<Customer> findByEmail(String email);
    Customer save(Customer customer);
}
