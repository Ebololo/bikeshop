package com.example.bikeshop.model;

import java.util.Comparator;
import java.util.Objects;

/**
 * Bike entity. The SIW1 class hierarchy (Mountainbike, Roadbike, ...) is flattened into
 * one JavaBean with a {@link BikeType}, so that it maps to a single table.
 */
public class Bike implements Comparable<Bike> {

    private static final Comparator<Bike> NATURAL_ORDER = Comparator
            .comparing(Bike::getBrand, Comparator.nullsFirst(String.CASE_INSENSITIVE_ORDER))
            .thenComparing(Bike::getId, Comparator.nullsFirst(Comparator.naturalOrder()));

    private Long id;
    private String brand;
    private BikeType bikeType;
    private double price;
    private int gears = 1;
    private int quantity;
    private double hourlyRate;

    public Bike() {
    }

    public Bike(String brand, BikeType bikeType, double price, int gears, int quantity, double hourlyRate) {
        this.brand = brand;
        this.bikeType = bikeType;
        this.price = price;
        this.gears = gears;
        this.quantity = quantity;
        this.hourlyRate = hourlyRate;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public BikeType getBikeType() { return bikeType; }
    public void setBikeType(BikeType bikeType) { this.bikeType = bikeType; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getGears() { return gears; }
    public void setGears(int gears) { this.gears = gears; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }

    public boolean isRentable() {
        return bikeType != null && bikeType.isRentable();
    }

    /** Same rule as SIW1: kids bike 20.0, other rentable bikes 20% of the price. */
    public double getDeposit() {
        if (!isRentable()) {
            return 0;
        }
        return bikeType == BikeType.KIDS ? 20.0 : price * 0.2;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Bike other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public int compareTo(Bike other) {
        return NATURAL_ORDER.compare(this, other);
    }

    @Override
    public String toString() {
        return "Bike{id=" + id + ", brand='" + brand + "', type=" + bikeType + ", price=" + price
                + ", gears=" + gears + ", quantity=" + quantity + ", hourlyRate=" + hourlyRate + '}';
    }
}
