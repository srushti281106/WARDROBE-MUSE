package com.example.demo.controller;

import com.example.demo.dao.ProductDao;
import com.example.demo.dao.RecommendationDao;
import com.example.demo.model.Product;
import com.example.demo.model.VirtualTryOn;
import com.example.demo.service.VirtualTryOnService;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple Local Virtual Try-On Controller.
 * Supports local photo + product preview without any external AI services or API keys.
 */
@RestController
@RequestMapping("/api/try-on")
@CrossOrigin(origins = "*")
public class TryOnController {

    private static final int MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10 MB

    private final RecommendationDao recommendationDao;
    private final ProductDao productDao;
    private final VirtualTryOnService virtualTryOnService;

    public TryOnController(RecommendationDao recommendationDao, ProductDao productDao, VirtualTryOnService virtualTryOnService) {
        this.recommendationDao = recommendationDao;
        this.productDao = productDao;
        this.virtualTryOnService = virtualTryOnService;
    }

    @GetMapping("/config")
    public ResponseEntity<Map<String, Object>> getTryOnConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("mode", "local_preview");
        config.put("externalApiRequired", virtualTryOnService.isExternalApiRequired());
        config.put("maxFileSizeBytes", MAX_FILE_SIZE_BYTES);
        config.put("allowedMimeTypes", List.of("image/jpeg", "image/png", "image/webp"));
        return ResponseEntity.ok(config);
    }

    @PostMapping(value = {"/submit", "/generate"}, consumes = {MediaType.MULTIPART_FORM_DATA_VALUE, MediaType.APPLICATION_OCTET_STREAM_VALUE})
    public ResponseEntity<Map<String, Object>> submitTryOnMultipart(
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "userId", required = false, defaultValue = "1") Integer userId,
            @RequestParam(value = "productId", required = false, defaultValue = "1") Integer productId,
            @RequestParam(value = "photoData", required = false) String photoData) {

        Map<String, Object> response = new HashMap<>();
        try {
            if ((file == null || file.isEmpty()) && (photoData == null || photoData.trim().isEmpty())) {
                response.put("success", false);
                response.put("message", "Please upload a photo or capture a selfie first.");
                return ResponseEntity.badRequest().body(response);
            }

            Product product = productDao.getProductById(productId);
            if (product == null) {
                response.put("success", false);
                response.put("message", "Selected product not found (Product ID #" + productId + ").");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            DecodedUpload upload = extractAndValidateImage(file, photoData);
            if (upload.errorMessage != null) {
                response.put("success", false);
                response.put("message", upload.errorMessage);
                return ResponseEntity.badRequest().body(response);
            }

            return ResponseEntity.ok(virtualTryOnService.createLocalPreview(product));
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Could not prepare local preview: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping(value = {"/submit", "/generate"}, consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> submitTryOnJson(@RequestBody Map<String, Object> payload) {
        Integer userId = parseIntegerOrDefault(payload.get("userId"), 1);
        Object pid = payload.get("productId") != null ? payload.get("productId") : payload.get("garmentId");
        Integer productId = parseIntegerOrDefault(pid, 1);
        String photoData = payload.get("photoData") != null ? payload.get("photoData").toString() : null;
        return submitTryOnMultipart(null, userId, productId, photoData);
    }

    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> saveTryOnLook(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        try {
            int userId = parseIntegerOrDefault(payload.get("userId"), 1);
            int productId = parseIntegerOrDefault(payload.get("productId"), 1);

            Product product = productDao.getProductById(productId);
            if (product == null) {
                response.put("success", false);
                response.put("message", "Selected product not found.");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            DecodedUpload portrait = extractAndValidateImage(null, (String) payload.get("portraitData"));
            if (portrait.errorMessage != null) {
                response.put("success", false);
                response.put("message", "Portrait image invalid: " + portrait.errorMessage);
                return ResponseEntity.badRequest().body(response);
            }

            Map<String, Object> saved = virtualTryOnService.saveLocalTryOn(
                    userId, product, portrait.bytes, portrait.extension);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Could not save preview locally: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/photo")
    public ResponseEntity<Map<String, Object>> deletePhoto(
            @RequestParam("path") String photoPath,
            @RequestParam(value = "userId", required = false, defaultValue = "1") int userId) {
        Map<String, Object> response = new HashMap<>();
        boolean deleted = virtualTryOnService.deleteUserPortrait(photoPath, userId);
        try {
            recommendationDao.deleteVirtualTryOn(userId, photoPath);
        } catch (DataAccessException ignored) {
        }
        if (deleted) {
            response.put("success", true);
            response.put("message", "Saved photo removed.");
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("message", "Photo not found or invalid path.");
        return ResponseEntity.badRequest().body(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<VirtualTryOn>> getTryOnHistory(
            @RequestParam(value = "userId", defaultValue = "1") int userId) {
        return ResponseEntity.ok(recommendationDao.getTryOnsByUser(userId));
    }

    private Integer parseIntegerOrDefault(Object value, int fallback) {
        if (value == null) {
            return fallback;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.valueOf(value.toString().trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private DecodedUpload extractAndValidateImage(MultipartFile file, String photoData) throws Exception {
        byte[] imageBytes;
        String extension = ".jpg";

        if (file != null && !file.isEmpty()) {
            String originalFilename = file.getOriginalFilename();
            String contentType = file.getContentType();

            if (contentType != null
                    && !contentType.equalsIgnoreCase("image/jpeg")
                    && !contentType.equalsIgnoreCase("image/jpg")
                    && !contentType.equalsIgnoreCase("image/png")
                    && !contentType.equalsIgnoreCase("image/webp")) {
                return DecodedUpload.error("Invalid image format. Supported formats: JPG, JPEG, PNG, WEBP.");
            }

            if (originalFilename != null) {
                String lower = originalFilename.toLowerCase();
                if (lower.endsWith(".png")) {
                    extension = ".png";
                } else if (lower.endsWith(".webp")) {
                    extension = ".webp";
                } else if (lower.endsWith(".jpeg") || lower.endsWith(".jpg")) {
                    extension = ".jpg";
                }
            }
            imageBytes = file.getBytes();
        } else if (photoData != null && !photoData.trim().isEmpty()) {
            String base64Content = photoData.trim();
            if (base64Content.contains(",")) {
                String header = base64Content.substring(0, base64Content.indexOf(",")).toLowerCase();
                base64Content = base64Content.substring(base64Content.indexOf(",") + 1);
                if (header.contains("png")) {
                    extension = ".png";
                } else if (header.contains("webp")) {
                    extension = ".webp";
                } else if (header.contains("jpeg") || header.contains("jpg")) {
                    extension = ".jpg";
                } else {
                    return DecodedUpload.error("Invalid photo format. Supported formats: JPG, JPEG, PNG, WEBP.");
                }
            }
            try {
                imageBytes = Base64.getDecoder().decode(base64Content.replaceAll("\\s+", ""));
            } catch (IllegalArgumentException ex) {
                return DecodedUpload.error("Malformed image data.");
            }
        } else {
            return DecodedUpload.error("Image data is required.");
        }

        if (imageBytes.length == 0) {
            return DecodedUpload.error("Uploaded image is empty.");
        }
        if (imageBytes.length > MAX_FILE_SIZE_BYTES) {
            return DecodedUpload.error("Uploaded photo exceeds 10MB limit. Please select a smaller photo.");
        }
        return DecodedUpload.ok(imageBytes, extension);
    }

    private static class DecodedUpload {
        final byte[] bytes;
        final String extension;
        final String errorMessage;

        private DecodedUpload(byte[] bytes, String extension, String errorMessage) {
            this.bytes = bytes;
            this.extension = extension;
            this.errorMessage = errorMessage;
        }

        static DecodedUpload ok(byte[] bytes, String ext) {
            return new DecodedUpload(bytes, ext, null);
        }

        static DecodedUpload error(String msg) {
            return new DecodedUpload(null, null, msg);
        }
    }
}
