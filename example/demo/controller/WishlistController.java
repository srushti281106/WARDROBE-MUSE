package com.example.demo.controller;

import com.example.demo.dao.WishlistDao;
import com.example.demo.model.WishlistItem;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
@CrossOrigin(origins = "*")
public class WishlistController {

    private final WishlistDao wishlistDao;

    public WishlistController(WishlistDao wishlistDao) {
        this.wishlistDao = wishlistDao;
    }

    @GetMapping
    public List<WishlistItem> getWishlist(@RequestParam(value = "userId", defaultValue = "1") int userId) {
        return wishlistDao.getWishlistByUserId(userId);
    }

    @GetMapping("/check")
    public ResponseEntity<Map<String, Boolean>> checkWishlist(
            @RequestParam(value = "userId", defaultValue = "1") int userId,
            @RequestParam("productId") int productId) {
        Map<String, Boolean> response = new HashMap<>();
        response.put("inWishlist", wishlistDao.isInWishlist(userId, productId));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/toggle")
    public ResponseEntity<Map<String, Object>> toggleWishlist(
            @RequestParam(value = "userId", defaultValue = "1") int userId,
            @RequestParam("productId") int productId) {
        Map<String, Object> response = new HashMap<>();
        boolean isAdded = wishlistDao.toggleWishlist(userId, productId);
        response.put("success", true);
        response.put("saved", isAdded);
        response.put("message", isAdded ? "Saved to wishlist ❤️" : "Removed from wishlist");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addWishlistItem(
            @RequestParam(value = "userId", defaultValue = "1") int userId,
            @RequestParam("productId") int productId) {
        Map<String, Object> response = new HashMap<>();
        int rows = wishlistDao.addWishlistItem(userId, productId);
        response.put("success", rows > 0);
        response.put("message", rows > 0 ? "Product added to wishlist" : "Already in wishlist");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Map<String, Object>> removeWishlistItem(
            @PathVariable("productId") int productId,
            @RequestParam(value = "userId", defaultValue = "1") int userId) {
        Map<String, Object> response = new HashMap<>();
        int rows = wishlistDao.removeWishlistItem(userId, productId);
        response.put("success", rows > 0);
        response.put("message", rows > 0 ? "Product removed from wishlist" : "Item not found in wishlist");
        return ResponseEntity.ok(response);
    }
}
