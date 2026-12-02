
package com.nakul.pestsenseai.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.nakul.pestsenseai.config.GeminiConfig;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;
import java.util.Map;

@Service
public class GeminiService {

    private final GeminiConfig geminiConfig;
    private final ObjectMapper objectMapper;

    private final HttpClient httpClient =
            HttpClient.newHttpClient();

    public GeminiService(
            GeminiConfig geminiConfig,
            ObjectMapper objectMapper) {

        this.geminiConfig = geminiConfig;
        this.objectMapper = objectMapper;
    }

    public String analyzeImage(MultipartFile file) throws Exception {

        String apiKey = geminiConfig.getApiKey();

        String mimeType = file.getContentType();

        if (mimeType == null || !mimeType.startsWith("image/")) {
            throw new IllegalArgumentException(
                    "Please upload a valid image."
            );
        }

        String base64Image = Base64.getEncoder()
                .encodeToString(file.getBytes());

        String prompt = """
                You are an expert agricultural pest identification assistant.

                Analyze the uploaded image carefully.

                Provide the following information:

                1. Pest name
                2. Scientific name, if identifiable
                3. Physical identification details
                4. Possible damage caused
                5. Recommended pest control methods
                6. Prevention methods
                7. Safety precautions

                If the image does not clearly show a pest,
                clearly mention that identification is uncertain.

                Do not invent identification when evidence is insufficient.
                Respond in simple English with clear headings.
                """;

        Map<String, Object> imagePart = Map.of(
                "inline_data",
                Map.of(
                        "mime_type", mimeType,
                        "data", base64Image
                )
        );

        Map<String, Object> textPart = Map.of(
                "text", prompt
        );

        Map<String, Object> requestBody = Map.of(
                "contents",
                new Object[]{
                        Map.of(
                                "parts",
                                new Object[]{imagePart, textPart}
                        )
                }
        );

        String jsonBody = objectMapper.writeValueAsString(
                requestBody
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(
                         "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"
                ))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new RuntimeException(
                    "Gemini API Error: " + response.body()
            );
        }

        JsonNode root = objectMapper.readTree(response.body());

        JsonNode result = root.path("candidates")
                .path(0)
                .path("content")
                .path("parts")
                .path(0)
                .path("text");

        if (result.isMissingNode() || result.isNull()) {
            throw new RuntimeException(
                    "Gemini returned an empty response."
            );
        }

        return result.asText();
    }
}
