package com.returnloop.backend.web;

import com.returnloop.backend.dto.ProductResponse;
import com.returnloop.backend.dto.ReturnResponse;
import com.returnloop.backend.service.ProductService;
import com.returnloop.backend.service.ReturnService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;
    private final ReturnService returnService;

    public ProductController(ProductService productService, ReturnService returnService) {
        this.productService = productService;
        this.returnService = returnService;
    }

    @GetMapping
    public List<ProductResponse> list() {
        return productService.list();
    }

    @GetMapping("/{productCode}")
    public ProductResponse getByCode(@PathVariable String productCode) {
        return productService.getByCode(productCode);
    }

    @GetMapping("/{productCode}/returns")
    public List<ReturnResponse> returnsForProduct(@PathVariable String productCode) {
        return returnService.listForProduct(productCode);
    }
}
