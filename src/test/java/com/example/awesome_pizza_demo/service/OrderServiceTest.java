package com.example.awesome_pizza_demo.service;

import com.example.awesome_pizza_demo.exception.OrderNotFoundException;
import com.example.awesome_pizza_demo.model.Order;
import com.example.awesome_pizza_demo.model.OrderStatus;
import com.example.awesome_pizza_demo.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    
    @Mock
    private OrderRepository orderRepository;
    
    @InjectMocks
    private OrderService orderService;
    
    private Order testOrder;
    
    @BeforeEach
    void setUp() {
        testOrder = new Order("John Doe", Arrays.asList("Margherita", "Pepperoni"));
        testOrder.setId(1L);
        testOrder.setOrderCode("TEST1234");
    }
    
    @Test
    void testCreateOrder_Success() {
        // Arrange
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        // Act
        Order result = orderService.createOrder("John Doe", Arrays.asList("Margherita", "Pepperoni"));
        
        // Assert
        assertNotNull(result);
        assertEquals("John Doe", result.getCustomerName());
        assertEquals(2, result.getPizzas().size());
        verify(orderRepository, times(1)).save(any(Order.class));
    }
    
    @Test
    void testCreateOrder_NullCustomerName_ThrowsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(null, Arrays.asList("Margherita"));
        });
        
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testCreateOrder_EmptyCustomerName_ThrowsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder("   ", Arrays.asList("Margherita"));
        });
        
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testCreateOrder_NullPizzaList_ThrowsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder("John Doe", null);
        });
        
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testCreateOrder_EmptyPizzaList_ThrowsException() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder("John Doe", Arrays.asList());
        });
        
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testGetOrderByCode_Success() {
        // Arrange
        when(orderRepository.findByOrderCode("TEST1234")).thenReturn(Optional.of(testOrder));
        
        // Act
        Order result = orderService.getOrderByCode("TEST1234");
        
        // Assert
        assertNotNull(result);
        assertEquals("TEST1234", result.getOrderCode());
        assertEquals("John Doe", result.getCustomerName());
        verify(orderRepository, times(1)).findByOrderCode("TEST1234");
    }
    
    @Test
    void testGetOrderByCode_NotFound_ThrowsException() {
        // Arrange
        when(orderRepository.findByOrderCode("INVALID")).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(OrderNotFoundException.class, () -> {
            orderService.getOrderByCode("INVALID");
        });
        
        verify(orderRepository, times(1)).findByOrderCode("INVALID");
    }
    
    @Test
    void testGetOrderQueue_ReturnsMultipleOrders() {
        // Arrange
        Order order1 = new Order("Customer 1", Arrays.asList("Margherita"));
        order1.setStatus(OrderStatus.PENDING);
        
        Order order2 = new Order("Customer 2", Arrays.asList("Pepperoni"));
        order2.setStatus(OrderStatus.PREPARING);
        
        List<Order> expectedOrders = Arrays.asList(order1, order2);
        
        when(orderRepository.findByStatusInOrderByCreatedAtAsc(anyList()))
                .thenReturn(expectedOrders);
        
        // Act
        List<Order> result = orderService.getOrderQueue();
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(orderRepository, times(1)).findByStatusInOrderByCreatedAtAsc(anyList());
    }
    
    @Test
    void testUpdateOrderStatus_PendingToPreparing_Success() {
        // Arrange
        testOrder.setStatus(OrderStatus.PENDING);
        when(orderRepository.findByOrderCode("TEST1234")).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        // Act
        Order result = orderService.updateOrderStatus("TEST1234", OrderStatus.PREPARING);
        
        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.PREPARING, result.getStatus());
        verify(orderRepository, times(1)).save(testOrder);
    }
    
    @Test
    void testUpdateOrderStatus_PreparingToReady_Success() {
        // Arrange
        testOrder.setStatus(OrderStatus.PREPARING);
        when(orderRepository.findByOrderCode("TEST1234")).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        // Act
        Order result = orderService.updateOrderStatus("TEST1234", OrderStatus.READY);
        
        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.READY, result.getStatus());
        verify(orderRepository, times(1)).save(testOrder);
    }
    
    @Test
    void testUpdateOrderStatus_ReadyToCompleted_Success() {
        // Arrange
        testOrder.setStatus(OrderStatus.READY);
        when(orderRepository.findByOrderCode("TEST1234")).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        
        // Act
        Order result = orderService.updateOrderStatus("TEST1234", OrderStatus.COMPLETED);
        
        // Assert
        assertNotNull(result);
        assertEquals(OrderStatus.COMPLETED, result.getStatus());
        verify(orderRepository, times(1)).save(testOrder);
    }
    
    @Test
    void testUpdateOrderStatus_InvalidTransition_ThrowsException() {
        // Arrange
        testOrder.setStatus(OrderStatus.PENDING);
        when(orderRepository.findByOrderCode("TEST1234")).thenReturn(Optional.of(testOrder));
        
        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            orderService.updateOrderStatus("TEST1234", OrderStatus.READY);
        });
        
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testUpdateOrderStatus_FromCompleted_ThrowsException() {
        // Arrange
        testOrder.setStatus(OrderStatus.COMPLETED);
        when(orderRepository.findByOrderCode("TEST1234")).thenReturn(Optional.of(testOrder));
        
        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            orderService.updateOrderStatus("TEST1234", OrderStatus.PREPARING);
        });
        
        verify(orderRepository, never()).save(any(Order.class));
    }
    
    @Test
    void testGetAllOrders_Success() {
        // Arrange
        List<Order> expectedOrders = Arrays.asList(testOrder);
        when(orderRepository.findAll()).thenReturn(expectedOrders);
        
        // Act
        List<Order> result = orderService.getAllOrders();
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(orderRepository, times(1)).findAll();
    }
}

