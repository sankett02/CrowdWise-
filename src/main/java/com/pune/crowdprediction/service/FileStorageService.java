package com.pune.crowdprediction.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024; // 5 MB
    private static final String URL_PREFIX = "/uploads/crowd-reports/";

    private static final Map<String, String> ALLOWED_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/jpg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    private final Path uploadRoot;

    public FileStorageService(@Value("${app.upload.dir:uploads/crowd-reports}") String uploadDir) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    /**
     * Validates and saves an optional crowd report image, returning its public URL path.
     */
    public String storeReportPhoto(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("Uploaded image exceeds the 5 MB size limit.");
        }

        String contentType = file.getContentType() != null ? file.getContentType().toLowerCase() : "";
        String extension = ALLOWED_TYPES.get(contentType);
        if (extension == null) {
            extension = resolveExtensionFromFilename(file.getOriginalFilename());
        }
        if (extension == null) {
            throw new IllegalArgumentException("Only JPG, PNG, and WebP images are allowed.");
        }

        try {
            Files.createDirectories(uploadRoot);
            String filename = UUID.randomUUID() + extension;
            Path destination = uploadRoot.resolve(filename).normalize();
            if (!destination.startsWith(uploadRoot)) {
                throw new SecurityException("Invalid upload path.");
            }
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            return URL_PREFIX + filename;
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to store uploaded photo. Please try again.", ex);
        }
    }

    public void deletePhotoByUrl(String photoUrl) {
        if (photoUrl == null || !photoUrl.startsWith(URL_PREFIX)) {
            return;
        }
        String filename = photoUrl.substring(URL_PREFIX.length());
        if (filename.contains("/") || filename.contains("\\") || filename.contains("..")) {
            return;
        }
        try {
            Path target = uploadRoot.resolve(filename).normalize();
            if (target.startsWith(uploadRoot)) {
                Files.deleteIfExists(target);
            }
        } catch (IOException ignored) {
            // Best-effort cleanup during moderation
        }
    }

    private String resolveExtensionFromFilename(String originalFilename) {
        if (originalFilename == null) {
            return null;
        }
        String lower = originalFilename.toLowerCase();
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            return ".jpg";
        }
        if (lower.endsWith(".png")) {
            return ".png";
        }
        if (lower.endsWith(".webp")) {
            return ".webp";
        }
        return null;
    }
}
