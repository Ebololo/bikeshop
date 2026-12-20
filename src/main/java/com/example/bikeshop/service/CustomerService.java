package com.example.bikeshop.service;

import com.example.bikeshop.exception.ValidationException;
import com.example.bikeshop.model.Customer;
import com.example.bikeshop.repository.CustomerRepository;
import com.example.bikeshop.repository.RentalRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Service
public class CustomerService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;

    public CustomerService(CustomerRepository customerRepository, RentalRepository rentalRepository) {
        this.customerRepository = customerRepository;
        this.rentalRepository = rentalRepository;
    }

    /** Customers with their rentals filled in (the 1:N side). */
    public List<Customer> findAllWithRentals() {
        List<Customer> customers = customerRepository.findAll();
        for (Customer customer : customers) {
            customer.setRentals(rentalRepository.findByCustomerId(customer.getId()));
        }
        return customers;
    }

    public Customer findOrCreate(String name, String email) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name must not be empty");
        }
        if (email == null || !EMAIL.matcher(email.trim()).matches()) {
            throw new ValidationException("Please enter a valid email address");
        }
        String normalized = email.trim().toLowerCase();
        return customerRepository.findByEmail(normalized)
                .orElseGet(() -> customerRepository.save(new Customer(name.trim(), normalized)));
    }
}
