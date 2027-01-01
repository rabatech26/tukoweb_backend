package tz.tuko;

import jakarta.persistence.*;

@Entity
@Table(name = "updates")
public class UpdateArticle {
    @Id private String slug;
    @Column(name = "title_en", nullable = false) private String titleEn;
    @Column(name = "title_sw", nullable = false) private String titleSw;
    @Column(name = "excerpt_en", nullable = false, columnDefinition = "text") private String excerptEn;
    @Column(name = "excerpt_sw", nullable = false, columnDefinition = "text") private String excerptSw;
    @Column(name = "body_en", nullable = false, columnDefinition = "text") private String bodyEn;
    @Column(name = "body_sw", nullable = false, columnDefinition = "text") private String bodySw;
    @Column(name = "product_slug", length = 180) private String productSlug;
    @Column(name = "video_path", length = 500) private String videoPath;
    @Column(nullable = false) private boolean published = true;
    protected UpdateArticle() {}
    public UpdateArticle(String slug, String titleEn, String titleSw, String excerptEn, String excerptSw, String bodyEn, String bodySw) {
        this.slug = slug; this.titleEn = titleEn; this.titleSw = titleSw; this.excerptEn = excerptEn;
        this.excerptSw = excerptSw; this.bodyEn = bodyEn; this.bodySw = bodySw;
    }
    public UpdateArticle(String slug, String titleEn, String titleSw, String excerptEn, String excerptSw,
                         String bodyEn, String bodySw, String productSlug, String videoPath, boolean published) {
        this(slug, titleEn, titleSw, excerptEn, excerptSw, bodyEn, bodySw);
        this.productSlug = productSlug; this.videoPath = videoPath; this.published = published;
    }
    public String getSlug() { return slug; }
    public String getTitleEn() { return titleEn; }
    public String getTitleSw() { return titleSw; }
    public String getExcerptEn() { return excerptEn; }
    public String getExcerptSw() { return excerptSw; }
    public String getBodyEn() { return bodyEn; }
    public String getBodySw() { return bodySw; }
    public String getProductSlug() { return productSlug; }
    public String getVideoPath() { return videoPath; }
    public boolean isPublished() { return published; }
    public void update(String titleEn, String titleSw, String excerptEn, String excerptSw,
                       String bodyEn, String bodySw, String productSlug, String videoPath, boolean published) {
        this.titleEn = titleEn; this.titleSw = titleSw; this.excerptEn = excerptEn; this.excerptSw = excerptSw;
        this.bodyEn = bodyEn; this.bodySw = bodySw; this.productSlug = productSlug; this.videoPath = videoPath; this.published = published;
    }
}
