package com.example.bikeshop.repository;

import com.example.bikeshop.model.Rental;
import com.example.bikeshop.model.RentalStatus;

import java.util.List;
import java.util.Optional;

public interface RentalRepository {
    List<Rental> findAll();
    Optional<Rental> findById(long id);
    List<Rental> findByCustomerId(long customerId);
    List<Rental> findByCustomerEmail(String email);
    Rental save(Rental rental);
    boolean updateStatus(long id, RentalStatus status);
}
