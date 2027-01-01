
package com.pazzar.controller;

import com.pazzar.dto.ProductResponse;
import com.pazzar.entities.Product;
import com.pazzar.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> getAllProducts() {
        return productService.getAllProducts()
                .stream()
                .map(ProductResponse::new)
                .toList();
    }

    @GetMapping("/{id}")
    public ProductResponse getProductById(@PathVariable Integer id) {
        Product product = productService.getProductById(id);
        return new ProductResponse(product);
    }

    @PostMapping
    public ProductResponse createProduct(@Valid @RequestBody Product product) {
        return new ProductResponse(productService.createProduct(product));
    }

    @PutMapping("/{id}")
    public ProductResponse updateProduct(
            @PathVariable Integer id,
            @Valid @RequestBody Product product) {
        return new ProductResponse(productService.updateProduct(id, product));
    }

    @DeleteMapping("/{id}")
    public void deleteProduct(@PathVariable Integer id) {
        productService.deleteProduct(id);
    }
}
