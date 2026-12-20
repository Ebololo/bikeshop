package com.example.bikeshop.dto;

import java.util.List;

/** JSON body for POST /api/rentals. */
public record RentalRequest(String name, String email, int hours, List<Long> bikeIds) {
}
