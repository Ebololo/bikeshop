package com.example.bikeshop.service;

import com.example.bikeshop.exception.BusinessRuleException;
import com.example.bikeshop.exception.OutOfStockException;
import com.example.bikeshop.exception.ResourceNotFoundException;
import com.example.bikeshop.exception.ValidationException;
import com.example.bikeshop.model.Bike;
import com.example.bikeshop.model.Customer;
import com.example.bikeshop.model.Rental;
import com.example.bikeshop.model.RentalStatus;
import com.example.bikeshop.repository.BikeRepository;
import com.example.bikeshop.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class RentalService {

    public static final int MAX_HOURS = 72;

    private final RentalRepository rentalRepository;
    private final BikeRepository bikeRepository;
    private final BikeService bikeService;
    private final CustomerService customerService;

    public RentalService(RentalRepository rentalRepository, BikeRepository bikeRepository,
                         BikeService bikeService, CustomerService customerService) {
        this.rentalRepository = rentalRepository;
        this.bikeRepository = bikeRepository;
        this.bikeService = bikeService;
        this.customerService = customerService;
    }

    public List<Rental> findAll() {
        return rentalRepository.findAll();
    }

    public Rental getById(long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rental", id));
    }

    public List<Rental> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new ValidationException("Please enter your email");
        }
        return rentalRepository.findByCustomerEmail(email.trim().toLowerCase());
    }

    /** Checks that a bike can go into a cart (exists, rentable, in stock). */
    public Bike requireAvailable(long bikeId) {
        Bike bike = bikeService.getById(bikeId);
        if (!bike.isRentable()) {
            throw new BusinessRuleException(bike.getBrand() + " (" + bike.getBikeType().getDisplayName()
                    + ") is not available for rent");
        }
        if (bike.getQuantity() < 1) {
            throw new OutOfStockException(bike.getBrand());
        }
        return bike;
    }

    @Transactional
    public Rental create(String name, String email, int hours, Collection<Long> bikeIds) {
        if (bikeIds == null || bikeIds.isEmpty()) {
            throw new ValidationException("Add at least one bike to the cart");
        }
        if (hours < 1 || hours > MAX_HOURS) {
            throw new ValidationException("Rental time must be between 1 and " + MAX_HOURS + " hours");
        }
        Customer customer = customerService.findOrCreate(name, email);

        Set<Long> uniqueIds = new LinkedHashSet<>(bikeIds);
        List<Bike> bikes = new ArrayList<>();
        for (Long bikeId : uniqueIds) {
            Bike bike = bikeService.getById(bikeId);
            if (!bike.isRentable()) {
                throw new BusinessRuleException(bike.getBrand() + " is not available for rent");
            }
            if (!bikeRepository.decreaseStock(bikeId)) {
                throw new OutOfStockException(bike.getBrand());   // transaction rolls back earlier decrements
            }
            bikes.add(bike);
        }

        Rental rental = new Rental();
        rental.setCustomer(customer);
        rental.setHours(hours);
        rental.setStatus(RentalStatus.PENDING);
        rental.setCreatedAt(LocalDateTime.now());
        rental.setBikes(bikes);
        return rentalRepository.save(rental);
    }

    @Transactional
    public Rental updateStatus(long rentalId, RentalStatus newStatus) {
        Rental rental = getById(rentalId);
        if (newStatus == null) {
            throw new ValidationException("Status is required");
        }
        if (!rental.getStatus().canTransitionTo(newStatus)) {
            throw new BusinessRuleException("Cannot change rental #" + rentalId + " from "
                    + rental.getStatus() + " to " + newStatus);
        }
        if (newStatus.releasesStock()) {
            for (Bike bike : rental.getBikes()) {
                bikeRepository.increaseStock(bike.getId());
            }
        }
        rentalRepository.updateStatus(rentalId, newStatus);
        rental.setStatus(newStatus);
        return rental;
    }
}
