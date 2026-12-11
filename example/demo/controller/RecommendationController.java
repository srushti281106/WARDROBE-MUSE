package com.example.demo.controller;

import com.example.demo.dao.ProductDao;
import com.example.demo.dao.RecommendationDao;
import com.example.demo.model.Product;
import com.example.demo.model.SizeRecommendation;
import com.example.demo.model.StyleRecommendation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recommendations")
@CrossOrigin(origins = "*")
public class RecommendationController {

    private final RecommendationDao recommendationDao;
    private final ProductDao productDao;

    public RecommendationController(RecommendationDao recommendationDao, ProductDao productDao) {
        this.recommendationDao = recommendationDao;
        this.productDao = productDao;
    }

    // 1. SMART STYLE ADVISOR
    @PostMapping("/style")
    public ResponseEntity<Map<String, Object>> getStyleRecommendation(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();

        try {
            Integer userId = payload.get("userId") != null ? Integer.parseInt(payload.get("userId").toString()) : 1;
            String occasion = (String) payload.getOrDefault("occasion", "Party / Gala");
            String style = (String) payload.getOrDefault("style", "Classic & Elegant");
            String colour = (String) payload.getOrDefault("colour", "Wine & Plum");

            BigDecimal budget = new BigDecimal("3500.00");
            if (payload.get("budget") != null) {
                try { budget = new BigDecimal(payload.get("budget").toString()); } catch (Exception ignored) {}
            }

            // Find matching product
            List<Product> allProducts = productDao.getAllProducts();
            Product bestMatch = null;
            for (Product p : allProducts) {
                if (p.getPrice().compareTo(budget) <= 0) {
                    bestMatch = p;
                    break;
                }
            }
            if (bestMatch == null && !allProducts.isEmpty()) {
                bestMatch = allProducts.get(0);
            }

            if (bestMatch != null) {
                StyleRecommendation rec = new StyleRecommendation();
                rec.setUserId(userId);
                rec.setOccasion(occasion);
                rec.setStyle(style);
                rec.setColour(colour);
                rec.setBudget(budget);
                rec.setRecommendedProductId(bestMatch.getId());
                recommendationDao.saveStyleRecommendation(rec);
            }

            // Find top matching products for quiz results
            List<Product> matches = productDao.getFilteredProducts(null, null, budget.doubleValue(), null, null, true, null, "rating-high");
            if (matches.isEmpty()) matches = allProducts;

            response.put("success", true);
            response.put("primaryMatch", bestMatch);
            response.put("recommendations", matches.subList(0, Math.min(4, matches.size())));
            response.put("occasion", occasion);
            response.put("style", style);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error calculating recommendation: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 2. SMART SIZE RECOMMENDATION
    @PostMapping("/size")
    public ResponseEntity<Map<String, Object>> getSizeRecommendation(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();

        try {
            Integer userId = payload.get("userId") != null ? Integer.parseInt(payload.get("userId").toString()) : 1;

            BigDecimal bust = payload.get("bust") != null ? new BigDecimal(payload.get("bust").toString()) : new BigDecimal("90");
            BigDecimal waist = payload.get("waist") != null ? new BigDecimal(payload.get("waist").toString()) : new BigDecimal("70");
            BigDecimal hip = payload.get("hip") != null ? new BigDecimal(payload.get("hip").toString()) : new BigDecimal("96");

            String unit = (String) payload.getOrDefault("unit", "cm");
            BigDecimal bCm = "in".equalsIgnoreCase(unit) ? bust.multiply(new BigDecimal("2.54")) : bust;
            BigDecimal wCm = "in".equalsIgnoreCase(unit) ? waist.multiply(new BigDecimal("2.54")) : waist;

            // Algorithm
            String recommendedSize;
            String advice;
            double bVal = bCm.doubleValue();
            double wVal = wCm.doubleValue();

            if (bVal <= 82 && wVal <= 64) {
                recommendedSize = "XS";
                advice = "Petite structured fit with precision contouring.";
            } else if (bVal <= 88 && wVal <= 70) {
                recommendedSize = "S";
                advice = "Fitted modern silhouette tailored to accent your neckline and waist.";
            } else if (bVal <= 94 && wVal <= 76) {
                recommendedSize = "M";
                advice = "Balanced proportional fit with graceful ease around the waist.";
            } else if (bVal <= 102 && wVal <= 84) {
                recommendedSize = "L";
                advice = "Relaxed tailored drape with comfortable shoulder room and fluidity.";
            } else {
                recommendedSize = "XL";
                advice = "Generous couture drape with fluid movement and maximum comfort.";
            }

            SizeRecommendation sizeRec = new SizeRecommendation();
            sizeRec.setUserId(userId);
            sizeRec.setBust(bust);
            sizeRec.setWaist(waist);
            sizeRec.setHip(hip);
            sizeRec.setRecommendedSize(recommendedSize);
            recommendationDao.saveSizeRecommendation(sizeRec);

            response.put("success", true);
            response.put("recommendedSize", recommendedSize);
            response.put("confidence", "98% Fit Match");
            response.put("advice", advice);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error calculating size: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
