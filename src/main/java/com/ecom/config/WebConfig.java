package com.ecom.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Map the external directory to a URL path
        registry.addResourceHandler("/uploads/images/**")
                .addResourceLocations("file:/home/ubuntu/uploads/images/");
        // Serve static resources like CSS files
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/");
        // Serve static resources like CSS files
        registry.addResourceHandler("/assets/**")
        .addResourceLocations("classpath:/static/assets/");
    }
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("https://stylingwithmuskan.com", "http://stylingwithmuskan.com")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowCredentials(true);
    }
}
