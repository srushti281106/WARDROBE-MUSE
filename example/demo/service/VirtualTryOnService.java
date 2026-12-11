package com.example.demo.service;

import com.example.demo.dao.RecommendationDao;
import com.example.demo.model.Product;
import com.example.demo.model.VirtualTryOn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Local Virtual Try-On Service.
 * Operates strictly locally (photo + product preview) with no external AI providers,
 * no external API keys, and no outbound network connections.
 */
@Service
public class VirtualTryOnService {

    private static final Logger log = LoggerFactory.getLogger(VirtualTryOnService.class);

    private final RecommendationDao recommendationDao;

    public VirtualTryOnService(RecommendationDao recommendationDao) {
        this.recommendationDao = recommendationDao;
    }

    public boolean isExternalApiRequired() {
        return false;
    }

    /**
     * Builds a local photo + product preview response strictly in memory.
     * Does not contact any external server or persist files to disk automatically.
     */
    public Map<String, Object> createLocalPreview(Product product) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mode", "local_preview");
        response.put("externalApiRequired", false);
        response.put("saved", false);
        response.put("product", product);
        response.put("status", "Local Preview Ready");
        response.put("message", "Your photo and selected outfit preview is ready locally.");
        return response;
    }

    /**
     * Optional local save: stores the user's selected portrait and chosen product
     * in local static uploads and MySQL virtual_try_on history.
     */
    public Map<String, Object> saveLocalTryOn(
            int userId,
            Product product,
            byte[] portraitBytes,
            String portraitExtension) throws Exception {

        Path staticUploadsDir = Paths.get("src", "main", "resources", "static", "images", "uploads");
        if (!Files.exists(staticUploadsDir)) {
            Files.createDirectories(staticUploadsDir);
        }

        long timestamp = System.currentTimeMillis();
        String safeExt = (portraitExtension != null && portraitExtension.matches("\\.(jpg|jpeg|png|webp)"))
                ? portraitExtension
                : ".jpg";
        String portraitFilename = "tryon_user_" + userId + "_" + timestamp + safeExt;

        Files.write(staticUploadsDir.resolve(portraitFilename), portraitBytes);

        // Mirror into compiled target/classes/static if present so live server serves it immediately
        try {
            Path targetStatic = Paths.get("target", "classes", "static");
            if (Files.exists(targetStatic)) {
                Path targetUploads = targetStatic.resolve(Paths.get("images", "uploads"));
                if (!Files.exists(targetUploads)) {
                    Files.createDirectories(targetUploads);
                }
                Files.write(targetUploads.resolve(portraitFilename), portraitBytes);
            }
        } catch (Exception e) {
            log.debug("Skipped mirroring upload to target/classes/static: {}", e.getMessage());
        }

        String inputPath = "images/uploads/" + portraitFilename;
        String productImgPath = product.getImage() != null ? product.getImage() : "images/gown.jpg";

        VirtualTryOn tryOn = new VirtualTryOn();
        tryOn.setUserId(userId);
        tryOn.setProductId(product.getProductId());
        tryOn.setInputImagePath(inputPath);
        tryOn.setResultImagePath(productImgPath);
        tryOn.setStatus("Local Preview Saved");

        int tryOnId = recommendationDao.saveVirtualTryOn(tryOn);
        tryOn.setTryOnId(tryOnId);

        Map<String, Object> out = new HashMap<>();
        out.put("success", true);
        out.put("saved", true);
        out.put("tryOnId", tryOnId);
        out.put("inputImage", inputPath);
        out.put("productImage", productImgPath);
        out.put("tryOn", tryOn);
        out.put("message", "Preview saved locally to your Try-On history.");
        return out;
    }

    public boolean deleteUserPortrait(String photoPath, int userId) {
        if (photoPath == null) {
            return false;
        }
        if (!photoPath.startsWith("images/uploads/")) {
            return false;
        }
        if (photoPath.contains("..") || photoPath.contains("//")) {
            return false;
        }

        try {
            boolean anyDeleted = false;
            Path p = Paths.get(photoPath);
            if (Files.deleteIfExists(p)) {
                anyDeleted = true;
            }
            Path staticP = Paths.get("src", "main", "resources", "static", photoPath);
            if (Files.deleteIfExists(staticP)) {
                anyDeleted = true;
            }
            Path targetP = Paths.get("target", "classes", "static", photoPath);
            if (Files.deleteIfExists(targetP)) {
                anyDeleted = true;
            }
            return anyDeleted;
        } catch (Exception e) {
            log.error("Failed to delete user portrait photo for user {}: {}", userId, e.getMessage());
            return false;
        }
    }
}
