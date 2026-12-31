package tz.tuko;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@RestController
public class ProductImagesController {
    private static final long MAX_IMAGE_BYTES = 8L * 1024 * 1024;
    private final String adminApiKey;
    private final Path imageDirectory;

    public ProductImagesController(@Value("${app.admin.api-key:}") String adminApiKey,
                                   @Value("${app.products.image-dir:uploads/products}") String imageDirectory) {
        this.adminApiKey = adminApiKey;
        this.imageDirectory = Path.of(imageDirectory).toAbsolutePath().normalize();
    }

    @PostMapping(value = "/api/admin/product-images", consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> upload(@RequestHeader(value = "X-Admin-Key", required = false) String suppliedKey,
                                      @RequestPart("file") MultipartFile file) throws IOException {
        requireAdmin(suppliedKey);
        if (file.isEmpty() || file.getSize() > MAX_IMAGE_BYTES)
            throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_image", "Choose an image no larger than 8 MB.");
        String extension = extensionFor(file.getContentType());
        if (extension == null) throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_image", "Use a PNG, JPEG, WebP, or AVIF image.");
        Files.createDirectories(imageDirectory);
        String filename = UUID.randomUUID() + extension;
        Path target = imageDirectory.resolve(filename).normalize();
        if (!target.startsWith(imageDirectory)) throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_image", "The image file name is invalid.");
        try (var input = file.getInputStream()) {
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return Map.of("imagePath", "/product-images/" + filename);
    }

    private void requireAdmin(String suppliedKey) {
        if (adminApiKey.isBlank()) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "admin_unavailable", "Product administration is not configured.");
        if (suppliedKey == null || !MessageDigest.isEqual(adminApiKey.getBytes(StandardCharsets.UTF_8), suppliedKey.getBytes(StandardCharsets.UTF_8)))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "The admin key is invalid.");
    }

    private String extensionFor(String contentType) {
        if (contentType == null) return null;
        return switch (contentType.toLowerCase(Locale.ROOT)) {
            case "image/png" -> ".png";
            case "image/jpeg" -> ".jpg";
            case "image/webp" -> ".webp";
            case "image/avif" -> ".avif";
            default -> null;
        };
    }
}
