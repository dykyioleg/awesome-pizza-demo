package com.example.awesome_pizza_demo.dto;

import java.util.List;

public class CreateOrderRequest {
    
    private String customerName;
    private List<String> pizzas;
    
    public CreateOrderRequest() {
    }
    
    public CreateOrderRequest(String customerName, List<String> pizzas) {
        this.customerName = customerName;
        this.pizzas = pizzas;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public List<String> getPizzas() {
        return pizzas;
    }

    public void setPizzas(List<String> pizzas) {
        this.pizzas = pizzas;
    }
}

