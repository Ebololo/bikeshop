package com.example.bikeshop.exception;

public class ResourceNotFoundException extends BikeShopException {
    public ResourceNotFoundException(String entity, long id) {
        super(entity + " with id " + id + " was not found");
    }
}
