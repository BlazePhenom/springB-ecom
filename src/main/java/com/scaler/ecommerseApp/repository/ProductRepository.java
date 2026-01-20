package com.scaler.ecommerseApp.repository;

import com.scaler.ecommerseApp.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}

