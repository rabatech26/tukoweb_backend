package tz.tuko;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@RestController
public class ProductsController {
    public record ProductView(String slug, String name, String description, String imagePath) {}
    public record AdminProductView(String slug, String nameEn, String nameSw, String descriptionEn,
                                   String descriptionSw, String imagePath, boolean published) {}
    public record CreateProductRequest(
            @NotBlank @Size(max = 160) String nameEn,
            @NotBlank @Size(max = 160) String nameSw,
            @NotBlank @Size(max = 3000) String descriptionEn,
            @NotBlank @Size(max = 3000) String descriptionSw,
            @Pattern(regexp = "^$|^/(images|product-images)/[A-Za-z0-9._-]+$") @Size(max = 500) String imagePath,
            boolean published) {}

    private final ProductRepository repository;
    private final String adminApiKey;
    public ProductsController(ProductRepository repository, @Value("${app.admin.api-key:}") String adminApiKey) {
        this.repository = repository; this.adminApiKey = adminApiKey;
    }

    @GetMapping("/api/products")
    public List<ProductView> list(@RequestParam(defaultValue = "en") String lang) {
        if (!lang.equals("en") && !lang.equals("sw")) throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_language", "Language must be en or sw.");
        return repository.findAllByPublishedTrueOrderByNameEnAsc().stream().map(p -> view(p, lang)).toList();
    }

    @PostMapping("/api/admin/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductView create(@RequestHeader(value = "X-Admin-Key", required = false) String suppliedKey,
                              @Valid @RequestBody CreateProductRequest request) {
        requireAdmin(suppliedKey);
        String slug = slug(request.nameEn());
        if (repository.existsById(slug)) throw new ApiException(HttpStatus.CONFLICT, "product_exists", "A product with this name already exists.");
        ProductEntry product = repository.save(new ProductEntry(slug, request.nameEn().trim(), request.nameSw().trim(),
                request.descriptionEn().trim(), request.descriptionSw().trim(), blankToNull(request.imagePath()), request.published()));
        return view(product, "en");
    }

    @GetMapping("/api/admin/products")
    public List<AdminProductView> listAdmin(@RequestHeader(value = "X-Admin-Key", required = false) String suppliedKey) {
        requireAdmin(suppliedKey);
        return repository.findAllByOrderByNameEnAsc().stream().map(this::adminView).toList();
    }

    @PutMapping("/api/admin/products/{slug}")
    public AdminProductView update(@RequestHeader(value = "X-Admin-Key", required = false) String suppliedKey,
                              @PathVariable String slug, @Valid @RequestBody CreateProductRequest request) {
        requireAdmin(suppliedKey);
        ProductEntry product = repository.findById(slug)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found", "Product not found."));
        product.update(request.nameEn().trim(), request.nameSw().trim(), request.descriptionEn().trim(),
                request.descriptionSw().trim(), blankToNull(request.imagePath()), request.published());
        return adminView(repository.save(product));
    }

    @DeleteMapping("/api/admin/products/{slug}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader(value = "X-Admin-Key", required = false) String suppliedKey, @PathVariable String slug) {
        requireAdmin(suppliedKey);
        if (!repository.existsById(slug)) throw new ApiException(HttpStatus.NOT_FOUND, "not_found", "Product not found.");
        repository.deleteById(slug);
    }

    private void requireAdmin(String suppliedKey) {
        if (adminApiKey.isBlank()) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "admin_unavailable", "Product administration is not configured.");
        if (suppliedKey == null || !MessageDigest.isEqual(adminApiKey.getBytes(StandardCharsets.UTF_8), suppliedKey.getBytes(StandardCharsets.UTF_8)))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "The admin key is invalid.");
    }

    private ProductView view(ProductEntry p, String lang) {
        return new ProductView(p.getSlug(), lang.equals("sw") ? p.getNameSw() : p.getNameEn(),
                lang.equals("sw") ? p.getDescriptionSw() : p.getDescriptionEn(), p.getImagePath());
    }
    private AdminProductView adminView(ProductEntry p) {
        return new AdminProductView(p.getSlug(), p.getNameEn(), p.getNameSw(), p.getDescriptionEn(),
                p.getDescriptionSw(), p.getImagePath(), p.isPublished());
    }
    private String blankToNull(String value) { return value == null || value.isBlank() ? null : value.trim(); }
    private String slug(String value) {
        String normalized = Normalizer.normalize(value.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String result = normalized.replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        if (result.isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_name", "The English name must contain letters or numbers.");
        return result.length() > 180 ? result.substring(0, 180).replaceAll("-$", "") : result;
    }
}
