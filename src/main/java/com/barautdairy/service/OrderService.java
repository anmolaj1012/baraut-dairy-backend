package com.barautdairy.service;

import com.barautdairy.dto.*;
import com.barautdairy.entity.*;
import com.barautdairy.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    // Create new order
    public OrderDTO createOrder(CreateOrderRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = new Order();
        order.setUser(user);

        List<OrderItem> items = request.getItems().stream().map(i -> {
            Product product = productRepository.findById(i.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (product.getQuantity() < i.getQuantity()) {
                throw new RuntimeException("Not enough stock for product: " + product.getName());
            }

            product.setQuantity(product.getQuantity() - i.getQuantity()); // reduce stock
            productRepository.save(product);

            return OrderItem.builder()
                    .product(product)
                    .quantity(i.getQuantity())
                    .price(product.getPrice())
                    .order(order)
                    .build();
        }).collect(Collectors.toList());

        order.setOrderItems(items);
        double total = items.stream().mapToDouble(it -> it.getPrice() * it.getQuantity()).sum();
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);
        return mapToDTO(saved);
    }

    // Get all orders
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // Get orders by user
    public List<OrderDTO> getOrdersByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUser(user).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // Update order status
    public OrderDTO updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!isValidStatus(status)) {
            throw new RuntimeException("Invalid status. Valid statuses are: PENDING, DELIVERED, CANCELED");
        }

        order.setStatus(status);
        Order updated = orderRepository.save(order);
        return mapToDTO(updated);
    }

    // Cancel order and restore stock
    public OrderDTO cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if ("DELIVERED".equals(order.getStatus())) {
            throw new RuntimeException("Cannot cancel a delivered order");
        }

        if ("CANCELED".equals(order.getStatus())) {
            throw new RuntimeException("Order is already canceled");
        }

        // Restore stock
        order.getOrderItems().forEach(item -> {
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() + item.getQuantity());
            productRepository.save(product);
        });

        order.setStatus("CANCELED");
        Order updated = orderRepository.save(order);
        return mapToDTO(updated);
    }

    // Get order by ID
    public OrderDTO getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return mapToDTO(order);
    }

    private boolean isValidStatus(String status) {
        return "PENDING".equals(status) || "DELIVERED".equals(status) || "CANCELED".equals(status);
    }

    // ---------- Mapper ----------
    private OrderDTO mapToDTO(Order order) {
        List<OrderItemDTO> itemDTOs = order.getOrderItems().stream()
                .map(it -> OrderItemDTO.builder()
                        .productId(it.getProduct().getId())
                        .productName(it.getProduct().getName())
                        .quantity(it.getQuantity())
                        .price(it.getPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderDTO.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userName(order.getUser().getName())
                .orderItems(itemDTOs)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }
}
