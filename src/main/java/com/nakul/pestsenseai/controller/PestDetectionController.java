
package com.nakul.pestsenseai.controller;

import com.nakul.pestsenseai.entity.PestDetection;
import com.nakul.pestsenseai.service.PestDetectionService;
import com.nakul.pestsenseai.service.GeminiService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/detections")
public class PestDetectionController {

    private final PestDetectionService service;
    private final GeminiService geminiService;

    public PestDetectionController(
            PestDetectionService service,
            GeminiService geminiService) {

        this.service = service;
        this.geminiService = geminiService;
    }

    // 1. Upload Image
    @PostMapping(
        value = "/upload",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadImage(
            @RequestParam("file") MultipartFile file) {

        try {
            PestDetection detection = service.uploadImage(file);

            return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                    "success", true,
                    "message", "Image uploaded successfully.",
                    "id", detection.getId(),
                    "fileName", detection.getOriginalFileName(),
                    "uploadedAt", detection.getUploadedAt().toString()
                )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                Map.of(
                    "success", false,
                    "message", e.getMessage()
                )
            );

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.status(
                HttpStatus.INTERNAL_SERVER_ERROR
            ).body(
                Map.of(
                    "success", false,
                    "message", "Image upload failed."
                )
            );
        }
    }

    // 2. Detection History
    @GetMapping("/history")
    public ResponseEntity<?> getDetectionHistory() {

        List<Map<String, Object>> history =
            service.getAllDetections()
                .stream()
                .map(detection -> Map.<String, Object>of(
                    "id", detection.getId(),
                    "fileName", detection.getOriginalFileName(),
                    "contentType", detection.getContentType(),
                    "fileSize", detection.getFileSize(),
                    "uploadedAt", detection.getUploadedAt().toString()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(
            Map.of(
                "success", true,
                "totalRecords", history.size(),
                "history", history
            )
        );
    }

    // 3. Previously Saved AI Report
    @GetMapping("/{id}/report")
    public ResponseEntity<?> getAIReport(
            @PathVariable("id") Long id) {

        try {
            PestDetection detection = service.getDetectionById(id);

            if (detection.getAnalysis() == null ||
                    detection.getAnalysis().isBlank()) {

                return ResponseEntity.status(
                    HttpStatus.NOT_FOUND
                ).body(
                    Map.of(
                        "success", false,
                        "message",
                        "AI report is not available for this detection."
                    )
                );
            }

            return ResponseEntity.ok(
                Map.of(
                    "success", true,
                    "detectionId", detection.getId(),
                    "fileName", detection.getOriginalFileName(),
                    "analysis", detection.getAnalysis(),
                    "message", "AI report retrieved successfully."
                )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(
                HttpStatus.NOT_FOUND
            ).body(
                Map.of(
                    "success", false,
                    "message", e.getMessage()
                )
            );
        }
    }

    // 4. Analyze Image Using Gemini AI
    @PostMapping(
        value = "/analyze",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> analyzePest(
            @RequestParam("file") MultipartFile file,
            @RequestParam("detectionId") Long detectionId) {

        try {
            String analysis = geminiService.analyzeImage(file);

            PestDetection detection =
                service.saveAnalysis(detectionId, analysis);

            return ResponseEntity.ok(
                Map.of(
                    "success", true,
                    "detectionId", detection.getId(),
                    "analysis", detection.getAnalysis(),
                    "message", "AI analysis saved successfully."
                )
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                Map.of(
                    "success", false,
                    "message", e.getMessage()
                )
            );

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity.status(
                HttpStatus.INTERNAL_SERVER_ERROR
            ).body(
                Map.of(
                    "success", false,
                    "message",
                    "AI analysis failed. Please try again."
                )
            );
        }
    }
}
