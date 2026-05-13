package com.quizsystem.model;

import java.time.Instant;

public record FileAsset(
        String id,
        String ownerUserId,
        String category,
        String originalName,
        String storedName,
        String mimeType,
        String storagePath,
        Instant createdAt) {
}
