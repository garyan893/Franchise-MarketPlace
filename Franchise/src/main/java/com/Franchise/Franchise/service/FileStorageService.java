package com.Franchise.Franchise.service;

import com.Franchise.Franchise.dto.ImageUploadResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
public class FileStorageService {

    private static final String UPLOAD_DIR = "uploads";
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    public ImageUploadResponseDTO storeImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Image file is required");
        }

        String contentType = image.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Only JPG, PNG, WEBP, and GIF images are allowed");
        }

        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String originalFilename = image.getOriginalFilename() == null ? "image" : image.getOriginalFilename();
            String safeFilename = originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
            String filename = UUID.randomUUID() + "_" + safeFilename;
            Path filePath = uploadPath.resolve(filename);

            Files.write(filePath, image.getBytes());
            String imageUrl = "/uploads/" + filename;
            log.info("Stored image at {}", imageUrl);
            return ImageUploadResponseDTO.builder().imageUrl(imageUrl).build();
        } catch (IOException ex) {
            log.error("Failed to store image", ex);
            throw new IllegalStateException("Failed to upload image");
        }
    }
}
