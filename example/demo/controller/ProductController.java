package com.example.demo.controller;

import com.example.demo.dao.ProductDao;
import com.example.demo.model.Product;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductController {

    private final ProductDao productDao;

    public ProductController(ProductDao productDao) {
        this.productDao = productDao;
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productDao.getAllProducts();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable("id") int id) {
        Product product = productDao.getProductById(id);
        if (product != null) {
            return ResponseEntity.ok(product);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping("/category/{category}")
    public List<Product> getProductsByCategory(@PathVariable("category") String category) {
        return productDao.getProductsByCategory(category);
    }

    @GetMapping("/filter")
    public List<Product> filterProducts(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "minPrice", required = false) Double minPrice,
            @RequestParam(value = "maxPrice", required = false) Double maxPrice,
            @RequestParam(value = "minRating", required = false) Double minRating,
            @RequestParam(value = "size", required = false) String size,
            @RequestParam(value = "inStock", required = false) Boolean inStock,
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "sort", required = false) String sort) {
        return productDao.getFilteredProducts(category, minPrice, maxPrice, minRating, size, inStock, search, sort);
    }

    @PostMapping
    public ResponseEntity<String> addProduct(@RequestBody Product product) {
        int rows = productDao.insertProduct(product);
        if (rows > 0) {
            return ResponseEntity.status(HttpStatus.CREATED).body("Product added successfully");
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to add product");
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateProduct(@PathVariable("id") int id, @RequestBody Product product) {
        product.setId(id);
        int rows = productDao.updateProduct(product);
        if (rows > 0) {
            return ResponseEntity.ok("Product updated successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
    }

    @PutMapping("/{id}/stock")
    public ResponseEntity<String> updateStock(@PathVariable("id") int id, @RequestBody Map<String, Integer> stockMap) {
        Integer stock = stockMap.get("stock");
        if (stock == null || stock < 0) {
            return ResponseEntity.badRequest().body("Valid stock quantity required");
        }
        int rows = productDao.updateStock(id, stock);
        if (rows > 0) {
            return ResponseEntity.ok("Stock updated successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable("id") int id) {
        int rows = productDao.deleteProduct(id);
        if (rows > 0) {
            return ResponseEntity.ok("Product deleted successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
    }
}
