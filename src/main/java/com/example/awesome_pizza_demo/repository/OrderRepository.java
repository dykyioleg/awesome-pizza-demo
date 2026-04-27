package com.example.awesome_pizza_demo.repository;

import com.example.awesome_pizza_demo.model.Order;
import com.example.awesome_pizza_demo.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderCode(String orderCode);

    List<Order> findByStatusInOrderByCreatedAtAsc(List<OrderStatus> statuses);
}

