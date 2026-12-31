package tz.tuko;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/updates")
public class UpdatesController {
    public record UpdateSummary(String slug, String title, String excerpt) {}
    public record UpdateDetail(String slug, String title, String excerpt, String body) {}
    private final UpdateRepository repository;
    public UpdatesController(UpdateRepository repository) { this.repository = repository; }

    @GetMapping
    public List<UpdateSummary> list(@RequestParam(defaultValue = "en") String lang) {
        String language = language(lang);
        return repository.findAllByOrderBySlugAsc().stream().map(a -> summary(a, language)).toList();
    }
    @GetMapping("/{slug}")
    public UpdateDetail detail(@PathVariable String slug, @RequestParam(defaultValue = "en") String lang) {
        String language = language(lang);
        UpdateArticle article = repository.findById(slug)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found", "Update not found."));
        return new UpdateDetail(article.getSlug(), language.equals("sw") ? article.getTitleSw() : article.getTitleEn(),
                language.equals("sw") ? article.getExcerptSw() : article.getExcerptEn(),
                language.equals("sw") ? article.getBodySw() : article.getBodyEn());
    }
    private String language(String lang) {
        if (!lang.equals("en") && !lang.equals("sw")) throw new ApiException(HttpStatus.BAD_REQUEST, "invalid_language", "Language must be en or sw.");
        return lang;
    }
    private UpdateSummary summary(UpdateArticle a, String lang) {
        return new UpdateSummary(a.getSlug(), lang.equals("sw") ? a.getTitleSw() : a.getTitleEn(),
                lang.equals("sw") ? a.getExcerptSw() : a.getExcerptEn());
    }
}
