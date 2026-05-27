package com.medisoft.bt02.repository;

import com.medisoft.bt02.entity.Product;

import java.util.Optional;

public interface ProductRepository {

    Optional<Product> findById(String id);

    Product save(Product product);
}