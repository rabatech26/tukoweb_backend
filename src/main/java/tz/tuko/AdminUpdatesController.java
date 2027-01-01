package tz.tuko;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/api/admin/updates")
public class AdminUpdatesController {
    public record UpdateView(String slug, String titleEn, String titleSw, String excerptEn, String excerptSw,
                             String bodyEn, String bodySw, String productSlug, String videoPath, boolean published) {}
    public record UpdateRequest(@NotBlank @Size(max = 300) String titleEn,
                                @NotBlank @Size(max = 300) String titleSw,
                                @NotBlank @Size(max = 12000) String excerptEn,
                                @NotBlank @Size(max = 12000) String excerptSw,
                                @NotBlank @Size(max = 50000) String bodyEn,
                                @NotBlank @Size(max = 50000) String bodySw,
                                @Size(max = 180) String productSlug,
                                @Size(max = 500) String videoPath,
                                boolean published) {}

    private final UpdateRepository repository;
    private final ProductRepository products;
    private final String adminApiKey;

    public AdminUpdatesController(UpdateRepository repository, ProductRepository products,
                                  @Value("${app.admin.api-key:}") String adminApiKey) {
        this.repository = repository;
        this.products = products;
        this.adminApiKey = adminApiKey;
    }

    @GetMapping
    public List<UpdateView> list(@RequestHeader(value = "X-Admin-Key", required = false) String suppliedKey) {
        requireAdmin(suppliedKey);
        return repository.findAllByOrderBySlugAsc().stream().map(this::view).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UpdateView create(@RequestHeader(value = "X-Admin-Key", required = false) String suppliedKey,
                             @Valid @RequestBody UpdateRequest request) {
        requireAdmin(suppliedKey);
        String slug = slug(request.titleEn());
        if (repository.existsById(slug)) throw new ApiException(HttpStatus.CONFLICT, "update_exists", "An update with this title already exists.");
        UpdateArticle article = new UpdateArticle(slug, request.titleEn().trim(), request.titleSw().trim(),
                request.excerptEn().trim(), request.excerptSw().trim(), request.bodyEn().trim(), request.bodySw().trim(),
                productSlug(request.productSlug()), videoPath(request.videoPath()), request.published());
        return view(repository.save(article));
    }

    @PutMapping("/{slug}")
    public UpdateView update(@RequestHeader(value = "X-Admin-Key", required = false) String suppliedKey,
                             @PathVariable String slug, @Valid @RequestBody UpdateRequest request) {
        requireAdmin(suppliedKey);
        UpdateArticle article = repository.findById(slug)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found", "Update not found."));
        article.update(request.titleEn().trim(), request.titleSw().trim(), request.excerptEn().trim(), request.excerptSw().trim(),
                request.bodyEn().trim(), request.bodySw().trim(), productSlug(request.productSlug()), videoPath(request.videoPath()), request.published());
        return view(repository.save(article));
    }

    @DeleteMapping("/{slug}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestHeader(value = "X-Admin-Key", required = false) String suppliedKey, @PathVariable String slug) {
        requireAdmin(suppliedKey);
        if (!repository.existsById(slug)) throw new ApiException(HttpStatus.NOT_FOUND, "not_found", "Update not found.");
        repository.deleteById(slug);
    }

    private UpdateView view(UpdateArticle article) {
        return new UpdateView(article.getSlug(), article.getTitleEn(), article.getTitleSw(), article.getExcerptEn(),
                article.getExcerptSw(), article.getBodyEn(), article.getBodySw(), article.getProductSlug(), article.getVideoPath(), article.isPublished());
    }
    private void requireAdmin(String suppliedKey) {
        if (adminApiKey.isBlank()) throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "admin_unavailable", "Update administration is not configured.");
        if (suppliedKey == null || !MessageDigest.isEqual(adminApiKey.getBytes(StandardCharsets.UTF_8), suppliedKey.getBytes(StandardCharsets.UTF_8)))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "unauthorized", "The admin key is invalid.");
    }
    private String productSlug(String input) {
        if (input == null || input.isBlank()) return null;
        String value = input.trim();
        if (!products.existsById(value)) throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_product", "The selected product does not exist.");
        return value;
    }
    private String videoPath(String input) {
        if (input == null || input.isBlank()) return null;
        String value = input.trim();
        if (!value.matches("^/product-images/[A-Za-z0-9._-]+\\.(mp4|webm|ogv)$"))
            throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_video", "Upload an MP4, WebM, or Ogg video first.");
        return value;
    }
    private String slug(String title) {
        String normalized = Normalizer.normalize(title.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String result = normalized.replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        if (result.isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_title", "The English title must contain letters or numbers.");
        return result.length() > 180 ? result.substring(0, 180).replaceAll("-$", "") : result;
    }
}
