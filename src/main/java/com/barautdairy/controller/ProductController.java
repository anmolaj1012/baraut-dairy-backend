package com.barautdairy.controller;

import com.barautdairy.dto.ProductDTO;
import com.barautdairy.service.ProductService;
import com.barautdairy.util.ResponseHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<Object> getAllProducts() {
        List<ProductDTO> products = productService.getAllProducts();
        return ResponseHandler.generateResponse("Products fetched successfully", HttpStatus.OK, products);
    }

    @GetMapping("/search")
    public ResponseEntity<Object> searchProducts(@RequestParam(required = false) String keyword) {
        List<ProductDTO> products = productService.searchProducts(keyword);
        return ResponseHandler.generateResponse("Products searched successfully", HttpStatus.OK, products);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Object> getProductsByCategory(@PathVariable Long categoryId) {
        List<ProductDTO> products = productService.getProductsByCategory(categoryId);
        return ResponseHandler.generateResponse("Products fetched successfully", HttpStatus.OK, products);
    }

    @GetMapping("/available")
    public ResponseEntity<Object> getAvailableProducts() {
        List<ProductDTO> products = productService.getAvailableProducts();
        return ResponseHandler.generateResponse("Available products fetched successfully", HttpStatus.OK, products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getProductById(@PathVariable Long id) {
        ProductDTO product = productService.getProductById(id);
        return ResponseHandler.generateResponse("Product fetched successfully", HttpStatus.OK, product);
    }

    @PostMapping
    public ResponseEntity<Object> addProduct(@RequestBody ProductDTO productDTO) {
        ProductDTO saved = productService.saveProduct(productDTO);
        return ResponseHandler.generateResponse("Product added successfully", HttpStatus.CREATED, saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Object> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        ProductDTO updated = productService.updateProduct(id, productDTO);
        return ResponseHandler.generateResponse("Product updated successfully", HttpStatus.OK, updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseHandler.generateResponse("Product deleted successfully", HttpStatus.OK, null);
    }
}
