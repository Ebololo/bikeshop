package com.example.bikeshop.exception;

/** Base type for all expected (business) errors. */
public abstract class BikeShopException extends RuntimeException {
    protected BikeShopException(String message) {
        super(message);
    }
}
