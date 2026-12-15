package com.returnloop.backend.service;

import com.returnloop.backend.domain.NotFoundException;
import com.returnloop.backend.domain.Product;
import com.returnloop.backend.dto.ProductResponse;
import com.returnloop.backend.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductResponse> list() {
        return productRepository.findAll().stream().map(ProductResponse::from).toList();
    }

    public ProductResponse getByCode(String productCode) {
        return ProductResponse.from(findEntityByCode(productCode));
    }

    Product findEntityByCode(String productCode) {
        return productRepository.findByProductCode(productCode)
                .orElseThrow(() -> new NotFoundException("No product found with code '" + productCode + "'"));
    }
}
