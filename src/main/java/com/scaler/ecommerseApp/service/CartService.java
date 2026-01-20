package com.scaler.ecommerseApp.service;

import com.scaler.ecommerseApp.dto.AddToCartRequest;
import com.scaler.ecommerseApp.model.CartItem;
import com.scaler.ecommerseApp.model.Product;
import com.scaler.ecommerseApp.repository.CartItemRepository;
import com.scaler.ecommerseApp.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }

    public CartItem addToCart(AddToCartRequest request) {
        Assert.notNull(request.getUserId(), "userId is required");
        Assert.notNull(request.getProductId(), "productId is required");
        Assert.notNull(request.getQuantity(), "quantity is required");

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        if (product.getStock() == null || product.getStock() < request.getQuantity()) {
            throw new IllegalStateException("Insufficient stock");
        }

        List<CartItem> userCart = cartItemRepository.findByUserId(request.getUserId());
        Optional<CartItem> existingItemOpt = userCart.stream()
                .filter(ci -> ci.getProductId().equals(request.getProductId()))
                .findFirst();

        CartItem item;
        if (existingItemOpt.isPresent()) {
            item = existingItemOpt.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
        } else {
            item = CartItem.builder()
                    .userId(request.getUserId())
                    .productId(request.getProductId())
                    .quantity(request.getQuantity())
                    .build();
        }

        return cartItemRepository.save(item);
    }

    public List<CartItem> getCart(Long userId) {
        List<CartItem> items = cartItemRepository.findByUserId(userId);
        // attach product details
        items.forEach(item -> productRepository.findById(item.getProductId())
                .ifPresent(item::setProduct));
        return items;
    }

    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}

