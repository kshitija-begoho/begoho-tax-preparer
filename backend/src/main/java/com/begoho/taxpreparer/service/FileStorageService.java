package com.begoho.taxpreparer.service;

import com.begoho.taxpreparer.model.UploadedDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path uploadRoot;

    public FileStorageService(@Value("${begoho.storage.root}") String storageRoot) {
        this.uploadRoot = Path.of(storageRoot).resolve("uploads").normalize();
    }

    public UploadedDocument store(String assessmentYearId, String documentType, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Upload file is required");
        }
        String originalFilename = file.getOriginalFilename() == null ? "uploaded-document" : file.getOriginalFilename();
        String safeName = originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
        String storedFilename = UUID.randomUUID() + "-" + safeName;
        Path targetDirectory = uploadRoot.resolve(assessmentYearId).resolve(documentType).normalize();
        Path targetFile = targetDirectory.resolve(storedFilename).normalize();

        if (!targetFile.startsWith(uploadRoot)) {
            throw new IllegalArgumentException("Invalid upload path");
        }

        try {
            Files.createDirectories(targetDirectory);
            file.transferTo(targetFile);
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to store uploaded file", ex);
        }

        return new UploadedDocument(originalFilename, storedFilename, file.getContentType(), file.getSize(), Instant.now());
    }
}
