package com.example.qaapp.config;

import org.springframework.context.annotation.Configuration;
import jakarta.annotation.PostConstruct;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

@Configuration
public class EnvironmentConfig {

    @PostConstruct
    public void loadEnvironmentVariables() {
        try {
            // Try to load .env file from the current directory (backend)
            String envFile = ".env";
            if (Files.exists(Paths.get(envFile))) {
                Properties props = new Properties();
                props.load(new FileInputStream(envFile));
                
                // Set environment variables as system properties
                props.forEach((key, value) -> {
                    String keyStr = key.toString().trim();
                    String valueStr = value.toString().trim();
                    
                    // Remove quotes if present
                    if (valueStr.startsWith("\"") && valueStr.endsWith("\"")) {
                        valueStr = valueStr.substring(1, valueStr.length() - 1);
                    }
                    
                    // Only set if not already set as environment variable
                    if (System.getProperty(keyStr) == null && System.getenv(keyStr) == null) {
                        System.setProperty(keyStr, valueStr);
                        System.out.println("Loaded from .env: " + keyStr + "=***");
                    }
                });
                
                System.out.println("✅ Successfully loaded .env file");
            } else {
                System.out.println("⚠️ No .env file found, using environment variables only");
            }
        } catch (IOException e) {
            System.err.println("❌ Error loading .env file: " + e.getMessage());
        }
    }
}
