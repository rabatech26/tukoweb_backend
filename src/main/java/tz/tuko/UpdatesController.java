package tz.tuko;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/updates")
public class UpdatesController {
    public record UpdateSummary(String slug, String title, String excerpt, String productSlug) {}
    public record UpdateDetail(String slug, String title, String excerpt, String body, String productSlug, String videoPath) {}
    private final UpdateRepository repository;
    public UpdatesController(UpdateRepository repository) { this.repository = repository; }

    @GetMapping
    public List<UpdateSummary> list(@RequestParam(defaultValue = "en") String lang,
                                    @RequestParam(required = false) String product) {
        String language = language(lang);
        List<UpdateArticle> articles = product == null || product.isBlank()
                ? repository.findAllByPublishedTrueOrderBySlugAsc()
                : repository.findAllByProductSlugAndPublishedTrueOrderBySlugAsc(product);
        return articles.stream().map(a -> summary(a, language)).toList();
    }

    @GetMapping("/{slug}")
    public UpdateDetail detail(@PathVariable String slug, @RequestParam(defaultValue = "en") String lang) {
        String language = language(lang);
        UpdateArticle article = repository.findById(slug).filter(UpdateArticle::isPublished)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found", "Update not found."));
        return new UpdateDetail(article.getSlug(), language.equals("sw") ? article.getTitleSw() : article.getTitleEn(),
                language.equals("sw") ? article.getExcerptSw() : article.getExcerptEn(),
                language.equals("sw") ? article.getBodySw() : article.getBodyEn(), article.getProductSlug(), article.getVideoPath());
    }

    private String language(String lang) {
        if (!lang.equals("en") && !lang.equals("sw")) throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_language", "Language must be en or sw.");
        return lang;
    }
    private UpdateSummary summary(UpdateArticle a, String lang) {
        return new UpdateSummary(a.getSlug(), lang.equals("sw") ? a.getTitleSw() : a.getTitleEn(),
                lang.equals("sw") ? a.getExcerptSw() : a.getExcerptEn(), a.getProductSlug());
    }
}
