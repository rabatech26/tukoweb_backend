package tz.tuko;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.nio.file.Path;

@Configuration
public class ProductImageConfiguration implements WebMvcConfigurer {
    private final String imageLocation;
    public ProductImageConfiguration(@Value("${app.products.image-dir:uploads/products}") String imageDirectory) {
        String location = Path.of(imageDirectory).toAbsolutePath().normalize().toUri().toString();
        this.imageLocation = location.endsWith("/") ? location : location + "/";
    }
    @Override public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/product-images/**").addResourceLocations(imageLocation);
    }
}
