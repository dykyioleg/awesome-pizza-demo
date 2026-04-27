package com.example.awesome_pizza_demo.controller;

import com.example.awesome_pizza_demo.dto.CreateOrderRequest;
import com.example.awesome_pizza_demo.dto.OrderResponse;
import com.example.awesome_pizza_demo.dto.UpdateOrderStatusRequest;
import com.example.awesome_pizza_demo.model.Order;
import com.example.awesome_pizza_demo.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
    @RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Create a new pizza order
     * POST /api/orders
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody CreateOrderRequest request) {
        Order order = orderService.createOrder(request.getCustomerName(), request.getPizzas());
        return ResponseEntity.status(HttpStatus.CREATED).body(new OrderResponse(order));
    }

    /**
     * Get order status by order code
     * GET /api/orders/{orderCode}
     */
    @GetMapping("/{orderCode}")
    public ResponseEntity<OrderResponse> getOrderStatus(@PathVariable String orderCode) {
        Order order = orderService.getOrderByCode(orderCode);
        return ResponseEntity.ok(new OrderResponse(order));
    }

    /**
     * Get order queue for the chef (pending and preparing orders)
     * GET /api/orders/queue
     */
    @GetMapping("/queue")
    public ResponseEntity<List<OrderResponse>> getOrderQueue() {
        List<Order> orders = orderService.getOrderQueue();
        List<OrderResponse> response = orders.stream()
                .map(OrderResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    /**
     * Get all orders
     * GET /api/orders
     */
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        List<OrderResponse> response = orders.stream()
                .map(OrderResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    /**
     * Update order status (for chef)
     * PATCH /api/orders/{orderCode}/status
     */
    @PatchMapping("/{orderCode}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable String orderCode,
            @RequestBody UpdateOrderStatusRequest request) {
        Order order = orderService.updateOrderStatus(orderCode, request.getStatus());
        return ResponseEntity.ok(new OrderResponse(order));
    }
}

