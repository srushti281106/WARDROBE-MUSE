package com.example.demo.controller;

import com.example.demo.dao.CartDao;
import com.example.demo.model.CartItem;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    private final CartDao cartDao;

    public CartController(CartDao cartDao) {
        this.cartDao = cartDao;
    }

    @GetMapping
    public List<CartItem> getCart(@RequestParam(value = "userId", defaultValue = "1") int userId) {
        return cartDao.getCartByUserId(userId);
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addToCart(@RequestBody CartItem item) {
        Map<String, Object> response = new HashMap<>();
        int rows = cartDao.addToCart(item);
        if (rows > 0) {
            response.put("success", true);
            response.put("message", "Item added to bag successfully!");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }
        response.put("success", false);
        response.put("message", "Failed to add item to bag.");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @PutMapping("/{id}/quantity")
    public ResponseEntity<Map<String, Object>> updateQuantity(
            @PathVariable("id") int cartItemId,
            @RequestParam("delta") int delta) {
        Map<String, Object> response = new HashMap<>();
        int rows = cartDao.updateQuantity(cartItemId, delta);
        if (rows > 0) {
            response.put("success", true);
            response.put("message", "Quantity updated successfully!");
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("message", "Cart item not found or could not update.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> removeCartItem(@PathVariable("id") int cartItemId) {
        Map<String, Object> response = new HashMap<>();
        int rows = cartDao.removeCartItem(cartItemId);
        if (rows > 0) {
            response.put("success", true);
            response.put("message", "Item removed from bag.");
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("message", "Cart item not found.");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearCart(@RequestParam(value = "userId", defaultValue = "1") int userId) {
        Map<String, Object> response = new HashMap<>();
        cartDao.clearCart(userId);
        response.put("success", true);
        response.put("message", "Cart cleared successfully.");
        return ResponseEntity.ok(response);
    }
}
