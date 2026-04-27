package com.example.awesome_pizza_demo.model;

public enum OrderStatus {
    PENDING,      // Order received, waiting to be processed
    PREPARING,    // Chef is preparing the pizza
    READY,        // Pizza is ready
    COMPLETED     // Order fulfilled
}

