package com.barautdairy.controller;

import com.barautdairy.dto.CreateOrderRequest;
import com.barautdairy.dto.OrderDTO;
import com.barautdairy.service.OrderService;
import com.barautdairy.util.ResponseHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Object> createOrder(@RequestBody CreateOrderRequest request) {
        OrderDTO order = orderService.createOrder(request);
        return ResponseHandler.generateResponse("Order created successfully", HttpStatus.CREATED, order);
    }

    @GetMapping
    public ResponseEntity<Object> getAllOrders() {
        List<OrderDTO> orders = orderService.getAllOrders();
        return ResponseHandler.generateResponse("Orders fetched successfully", HttpStatus.OK, orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getOrderById(@PathVariable Long id) {
        OrderDTO order = orderService.getOrderById(id);
        return ResponseHandler.generateResponse("Order fetched successfully", HttpStatus.OK, order);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Object> getOrdersByUser(@PathVariable Long userId) {
        List<OrderDTO> orders = orderService.getOrdersByUser(userId);
        return ResponseHandler.generateResponse("Orders fetched successfully", HttpStatus.OK, orders);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Object> updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        OrderDTO order = orderService.updateOrderStatus(id, status);
        return ResponseHandler.generateResponse("Order status updated successfully", HttpStatus.OK, order);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Object> cancelOrder(@PathVariable Long id) {
        OrderDTO order = orderService.cancelOrder(id);
        return ResponseHandler.generateResponse("Order canceled successfully", HttpStatus.OK, order);
    }
}
