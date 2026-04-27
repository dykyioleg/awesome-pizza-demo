package com.example.awesome_pizza_demo.service;

import com.example.awesome_pizza_demo.exception.OrderNotFoundException;
import com.example.awesome_pizza_demo.model.Order;
import com.example.awesome_pizza_demo.model.OrderStatus;
import com.example.awesome_pizza_demo.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order createOrder(String customerName, List<String> pizzas) {
        if (customerName == null || customerName.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer name is required");
        }

        if (pizzas == null || pizzas.isEmpty()) {
            throw new IllegalArgumentException("At least one pizza must be ordered");
        }

        Order order = new Order(customerName, pizzas);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrderByCode(String orderCode) {
        return orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with code: " + orderCode));
    }

    @Transactional(readOnly = true)
    public List<Order> getOrderQueue() {
        // Get orders that are pending or being prepared
        return orderRepository.findByStatusInOrderByCreatedAtAsc(
                Arrays.asList(OrderStatus.PENDING, OrderStatus.PREPARING)
        );
    }

    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public Order updateOrderStatus(String orderCode, OrderStatus newStatus) {
        Order order = getOrderByCode(orderCode);

        // Validate status transition
        validateStatusTransition(order.getStatus(), newStatus);

        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        if (currentStatus == newStatus) {
            return;
        }

        // Define valid transitions
        boolean isValid = switch (currentStatus) {
            case PENDING -> newStatus == OrderStatus.PREPARING;
            case PREPARING -> newStatus == OrderStatus.READY;
            case READY -> newStatus == OrderStatus.COMPLETED;
            case COMPLETED -> false; // Cannot change from COMPLETED
        };

        if (!isValid) {
            throw new IllegalStateException(
                    "Invalid status transition from " + currentStatus + " to " + newStatus
            );
        }
    }
}

