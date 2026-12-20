package com.example.bikeshop.repository;

import com.example.bikeshop.model.Bike;
import com.example.bikeshop.model.BikeType;

import java.util.List;
import java.util.Optional;

public interface BikeRepository {
    List<Bike> findAll();
    List<Bike> findByType(BikeType type);
    Optional<Bike> findById(long id);
    Bike save(Bike bike);
    boolean update(Bike bike);
    boolean deleteById(long id);

    /** Atomically takes one bike from stock; false when quantity is already 0. */
    boolean decreaseStock(long id);
    void increaseStock(long id);
}
