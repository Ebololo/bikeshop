package com.example.bikeshop.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** A rental order: belongs to one customer (N:1) and contains many bikes (N:M). */
public class Rental {

    private Long id;
    private Customer customer;
    private int hours;
    private RentalStatus status = RentalStatus.PENDING;
    private LocalDateTime createdAt;
    private List<Bike> bikes = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public int getHours() { return hours; }
    public void setHours(int hours) { this.hours = hours; }

    public RentalStatus getStatus() { return status; }
    public void setStatus(RentalStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<Bike> getBikes() { return Collections.unmodifiableList(bikes); }
    public void setBikes(List<Bike> bikes) { this.bikes = new ArrayList<>(bikes); }

    public double getHourlyTotal() {
        return bikes.stream().mapToDouble(Bike::getHourlyRate).sum();
    }

    public double getTotalPrice() {
        return getHourlyTotal() * hours;
    }

    public double getTotalDeposit() {
        return bikes.stream().mapToDouble(Bike::getDeposit).sum();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Rental other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "Rental{id=" + id + ", hours=" + hours + ", status=" + status + ", bikes=" + bikes.size() + '}';
    }
}
