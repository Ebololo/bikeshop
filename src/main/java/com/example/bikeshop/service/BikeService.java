package com.example.bikeshop.service;

import com.example.bikeshop.exception.BusinessRuleException;
import com.example.bikeshop.exception.ResourceNotFoundException;
import com.example.bikeshop.exception.ValidationException;
import com.example.bikeshop.model.Bike;
import com.example.bikeshop.model.BikeType;
import com.example.bikeshop.repository.BikeRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BikeService {

    private final BikeRepository bikeRepository;

    public BikeService(BikeRepository bikeRepository) {
        this.bikeRepository = bikeRepository;
    }

    public List<Bike> findAll(BikeType type) {
        return type == null ? bikeRepository.findAll() : bikeRepository.findByType(type);
    }

    public Bike getById(long id) {
        return bikeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bike", id));
    }

    public Bike create(Bike bike) {
        validate(bike);
        bike.setId(null);
        return bikeRepository.save(bike);
    }

    public Bike update(long id, Bike bike) {
        getById(id);                 // 404 if missing
        validate(bike);
        bike.setId(id);
        bikeRepository.update(bike);
        return bike;
    }

    public void delete(long id) {
        Bike bike = getById(id);
        try {
            bikeRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new BusinessRuleException(
                    bike.getBrand() + " is used in existing rentals and cannot be deleted");
        }
    }

    private void validate(Bike bike) {
        if (bike == null) {
            throw new ValidationException("Bike data is required");
        }
        if (bike.getBrand() == null || bike.getBrand().isBlank()) {
            throw new ValidationException("Brand must not be empty");
        }
        if (bike.getBikeType() == null) {
            throw new ValidationException("Bike type is required");
        }
        if (bike.getPrice() < 0) {
            throw new ValidationException("Price cannot be negative");
        }
        if (bike.getGears() < 1) {
            throw new ValidationException("A bike must have at least 1 gear");
        }
        if (bike.getQuantity() < 0) {
            throw new ValidationException("Quantity cannot be negative");
        }
        if (bike.getHourlyRate() < 0) {
            throw new ValidationException("Hourly rate cannot be negative");
        }
        if (bike.getBikeType().isRentable() && bike.getHourlyRate() <= 0) {
            throw new ValidationException("Rentable bikes need an hourly rate above 0");
        }
        if (!bike.getBikeType().isRentable()) {
            bike.setHourlyRate(0);
        }
        bike.setBrand(bike.getBrand().trim());
    }
}
