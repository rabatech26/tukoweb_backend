package tz.tuko;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfiguration implements WebMvcConfigurer {
    private final String[] allowedOrigins;
    public WebConfiguration(@Value("${app.cors.allowed-origins:http://localhost:5173}") String allowedOrigins) {
        this.allowedOrigins = allowedOrigins.split(",");
        for (int i = 0; i < this.allowedOrigins.length; i++) this.allowedOrigins[i] = this.allowedOrigins[i].trim();
    }
    @Override public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**").allowedOriginPatterns(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Content-Type", "X-Admin-Key").maxAge(3600);
        registry.addMapping("/product-images/**").allowedOriginPatterns(allowedOrigins)
                .allowedMethods("GET", "OPTIONS").allowedHeaders("Content-Type").maxAge(3600);
    }
}
