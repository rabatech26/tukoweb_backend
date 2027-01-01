package tz.tuko;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@RestController
public class UpdateVideosController {
    private static final long MAX_VIDEO_BYTES = 100L * 1024 * 1024;
    private final String adminApiKey;
    private final Path mediaDirectory;

    public UpdateVideosController(@Value("${app.admin.api-key:}") String adminApiKey,
                                  @Value("${app.products.image-dir:uploads/products}") String mediaDirectory) {
        this.adminApiKey = adminApiKey;
        this.mediaDirectory = Path.of(mediaDirectory).toAbsolutePath().normalize();
    }

    @PostMapping(value = "/api/admin/update-videos", consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> upload(@RequestHeader(value = "X-Admin-Key", required = false) String suppliedKey,
                                      @RequestPart("file") MultipartFile file) throws IOException {
        requireAdmin(suppliedKey);
        if (file.isEmpty() || file.getSize() > MAX_VIDEO_BYTES)
            throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_video", "Choose a video no larger than 100 MB.");
        String extension = extensionFor(file.getContentType());
        if (extension == null) throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_video", "Use an MP4, WebM, or Ogg video.");
        Files.createDirectories(mediaDirectory);
        String filename = UUID.randomUUID() + extension;
        Path target = mediaDirectory.resolve(filename).normalize();
        if (!target.startsWith(mediaDirectory)) throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_video", "The video file name is invalid.");
        try (var input = file.getInputStream()) {
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return Map.of("videoPath", "/product-images/" + filename);
    }

    private void requireAdmin(String suppliedKey) {
        if (adminApiKey.isBlank()) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "admin_unavailable", "Content administration is not configured.");
        if (suppliedKey == null || !MessageDigest.isEqual(adminApiKey.getBytes(StandardCharsets.UTF_8), suppliedKey.getBytes(StandardCharsets.UTF_8)))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "The admin key is invalid.");
    }

    private String extensionFor(String contentType) {
        if (contentType == null) return null;
        return switch (contentType.toLowerCase(Locale.ROOT)) {
            case "video/mp4" -> ".mp4";
            case "video/webm" -> ".webm";
            case "video/ogg" -> ".ogv";
            default -> null;
        };
    }
}
