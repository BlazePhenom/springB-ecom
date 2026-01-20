package com.scaler.ecommerseApp.service;

import com.scaler.ecommerseApp.dto.CreateOrderRequest;
import com.scaler.ecommerseApp.model.CartItem;
import com.scaler.ecommerseApp.model.Order;
import com.scaler.ecommerseApp.model.OrderItem;
import com.scaler.ecommerseApp.model.Payment;
import com.scaler.ecommerseApp.model.Product;
import com.scaler.ecommerseApp.repository.CartItemRepository;
import com.scaler.ecommerseApp.repository.OrderItemRepository;
import com.scaler.ecommerseApp.repository.OrderRepository;
import com.scaler.ecommerseApp.repository.PaymentRepository;
import com.scaler.ecommerseApp.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;

    public OrderService(CartItemRepository cartItemRepository,
                        ProductRepository productRepository,
                        OrderRepository orderRepository,
                        OrderItemRepository orderItemRepository,
                        PaymentRepository paymentRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
    }

    public Map<String, Object> createOrderFromCart(CreateOrderRequest request) {
        Long userId = request.getUserId();
        List<CartItem> cartItems = cartItemRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        double total = 0.0;
        // validate stock and compute total
        for (CartItem cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + cartItem.getProductId()));
            if (product.getStock() == null || product.getStock() < cartItem.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for product: " + product.getName());
            }
            total += product.getPrice() * cartItem.getQuantity();
        }

        Order order = Order.builder()
                .userId(userId)
                .totalAmount(total)
                .status("CREATED")
                .createdAt(Instant.now())
                .build();
        order = orderRepository.save(order);

        // create order items and update product stock
        for (CartItem cartItem : cartItems) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + cartItem.getProductId()));

            OrderItem orderItem = OrderItem.builder()
                    .orderId(order.getId())
                    .productId(product.getId())
                    .quantity(cartItem.getQuantity())
                    .price(product.getPrice())
                    .build();
            orderItemRepository.save(orderItem);

            product.setStock(product.getStock() - cartItem.getQuantity());
            productRepository.save(product);
        }

        // clear cart
        cartItemRepository.deleteByUserId(userId);

        // build response with embedded items
        Map<String, Object> response = new HashMap<>();
        response.put("id", order.getId());
        response.put("userId", order.getUserId());
        response.put("totalAmount", order.getTotalAmount());
        response.put("status", order.getStatus());
        response.put("items", orderItemRepository.findByOrderId(order.getId()));
        return response;
    }

    public Map<String, Object> getOrderDetails(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);

        Map<String, Object> response = new HashMap<>();
        response.put("id", order.getId());
        response.put("userId", order.getUserId());
        response.put("totalAmount", order.getTotalAmount());
        response.put("status", order.getStatus());
        response.put("items", items);
        response.put("payment", payment);
        return response;
    }
}

