
package com.nakul.pestsenseai.service;

import com.nakul.pestsenseai.entity.PestDetection;
import com.nakul.pestsenseai.repository.PestDetectionRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.List;

@Service
public class PestDetectionService {

    private final PestDetectionRepository repository;

    public PestDetectionService(PestDetectionRepository repository) {
        this.repository = repository;
    }

    // 1. Upload Image
    public PestDetection uploadImage(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select an image."
            );
        }

        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "Image size must not exceed 10 MB."
            );
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !contentType.startsWith("image/")) {
            throw new IllegalArgumentException(
                    "Only image files are allowed."
            );
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null || originalName.isBlank()) {
            originalName = "uploaded-image";
        }

        originalName = originalName.replace("\\", "/");

        originalName = originalName.substring(
                originalName.lastIndexOf("/") + 1
        );

        String extension = "";

        int dotIndex = originalName.lastIndexOf(".");

        if (dotIndex >= 0) {
            extension = originalName.substring(dotIndex)
                    .toLowerCase();
        }

        if (!extension.matches("\\.[a-z0-9]{1,10}")) {
            extension = "";
        }

        String storedName = UUID.randomUUID() + extension;

        Path uploadDirectory =
                Path.of("uploads").toAbsolutePath();

        Path destination =
                uploadDirectory.resolve(storedName).normalize();

        if (!destination.startsWith(uploadDirectory)) {
            throw new IllegalArgumentException(
                    "Invalid file path."
            );
        }

        try {
            Files.createDirectories(uploadDirectory);

            Files.copy(
                    file.getInputStream(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            PestDetection detection = new PestDetection();

            detection.setOriginalFileName(originalName);
            detection.setStoredFileName(storedName);
            detection.setFilePath(destination.toString());
            detection.setContentType(contentType);
            detection.setFileSize(file.getSize());

            return repository.save(detection);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to save uploaded image.", e
            );
        }
    }

    // 2. Get All Detection History
    public List<PestDetection> getAllDetections() {

        return repository.findAllByOrderByUploadedAtDesc();
    }

    // 3. Save AI Analysis in MySQL
    public PestDetection saveAnalysis(
            Long detectionId,
            String analysis) {

        PestDetection detection = repository.findById(detectionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Detection record not found."
                        )
                );

        detection.setAnalysis(analysis);

        return repository.save(detection);
    }

    // 4. Get Detection by ID
    public PestDetection getDetectionById(Long detectionId) {

        return repository.findById(detectionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Detection record not found."
                        )
                );
    }
}
