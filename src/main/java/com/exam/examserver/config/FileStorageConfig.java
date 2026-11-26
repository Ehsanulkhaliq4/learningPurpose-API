package com.exam.examserver.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class FileStorageConfig implements WebMvcConfigurer {

    public static final String URL_PREFIX = "/uploads/profiles/";
    public static final String RESOURCE_HANDLER = URL_PREFIX + "**";
    public static final Path DIRECTORY = Paths.get("uploads", "profiles").toAbsolutePath().normalize();

    static {
        try {
            Files.createDirectories(DIRECTORY);
        } catch (IOException e) {
            throw new IllegalStateException("Could not create the profile image directory", e);
        }
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(RESOURCE_HANDLER)
                .addResourceLocations(DIRECTORY.toUri().toString());
    }
}
