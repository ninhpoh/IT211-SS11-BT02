package com.medisoft.bt02.service;

import com.medisoft.bt02.entity.Product;
import com.medisoft.bt02.repository.ProductRepository;

import java.util.Optional;

public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public int updateStock(String productId,
                           int quantityChange) {

        Optional<Product> productOpt =
                productRepository.findById(productId);

        // Kiểm tra sản phẩm tồn tại
        if (productOpt.isEmpty()) {

            throw new IllegalArgumentException(
                    "Không tìm thấy sản phẩm với ID: "
                            + productId);
        }

        Product product = productOpt.get();

        int currentStock =
                product.getStockQuantity();

        int newStock =
                currentStock + quantityChange;

        // Không cho phép tồn kho âm
        if (newStock < 0) {

            throw new IllegalArgumentException(
                    "Số lượng tồn kho không được nhỏ hơn 0");
        }

        // Cập nhật tồn kho
        product.setStockQuantity(newStock);

        // Lưu vào database
        productRepository.save(product);

        return newStock;
    }
}