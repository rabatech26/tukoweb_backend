package tz.tuko;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class ProductEntry {
    @Id
    @Column(length = 180)
    private String slug;
    @Column(name = "name_en", nullable = false, length = 160) private String nameEn;
    @Column(name = "name_sw", nullable = false, length = 160) private String nameSw;
    @Column(name = "description_en", nullable = false, columnDefinition = "text") private String descriptionEn;
    @Column(name = "description_sw", nullable = false, columnDefinition = "text") private String descriptionSw;
    @Column(name = "image_path", length = 500) private String imagePath;
    @Column(nullable = false) private boolean published;

    protected ProductEntry() {}
    public ProductEntry(String slug, String nameEn, String nameSw, String descriptionEn, String descriptionSw, String imagePath, boolean published) {
        this.slug = slug; this.nameEn = nameEn; this.nameSw = nameSw; this.descriptionEn = descriptionEn;
        this.descriptionSw = descriptionSw; this.imagePath = imagePath; this.published = published;
    }
    public String getSlug() { return slug; }
    public String getNameEn() { return nameEn; }
    public String getNameSw() { return nameSw; }
    public String getDescriptionEn() { return descriptionEn; }
    public String getDescriptionSw() { return descriptionSw; }
    public String getImagePath() { return imagePath; }
    public boolean isPublished() { return published; }
    public void update(String nameEn, String nameSw, String descriptionEn, String descriptionSw, String imagePath, boolean published) {
        this.nameEn = nameEn; this.nameSw = nameSw; this.descriptionEn = descriptionEn;
        this.descriptionSw = descriptionSw; this.imagePath = imagePath; this.published = published;
    }
}
