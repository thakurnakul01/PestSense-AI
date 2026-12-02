
package com.nakul.pestsenseai.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiConfig {

    public String getApiKey() {
        String apiKey = System.getenv("GEMINI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                "GEMINI_API_KEY environment variable is not configured."
            );
        }

        return apiKey;
    }
}
