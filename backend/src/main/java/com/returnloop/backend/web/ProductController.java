package com.returnloop.backend.web;

import com.returnloop.backend.dto.ProductResponse;
import com.returnloop.backend.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> list() {
        return productService.list();
    }

    @GetMapping("/{productCode}")
    public ProductResponse getByCode(@PathVariable String productCode) {
        return productService.getByCode(productCode);
    }
}
