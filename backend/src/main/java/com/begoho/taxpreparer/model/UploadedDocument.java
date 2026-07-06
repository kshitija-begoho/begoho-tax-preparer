package com.begoho.taxpreparer.model;

import java.time.Instant;

public record UploadedDocument(
        String originalFilename,
        String storedFilename,
        String contentType,
        long sizeBytes,
        Instant uploadedAt
) {
}
