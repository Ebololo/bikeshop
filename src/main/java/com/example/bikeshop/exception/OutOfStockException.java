package com.example.bikeshop.exception;

public class OutOfStockException extends BusinessRuleException {
    public OutOfStockException(String brand) {
        super("No " + brand + " bikes left in stock");
    }
}
