package com.quizsystem.store;

import com.quizsystem.model.FileAsset;
import com.quizsystem.model.Role;
import com.quizsystem.model.User;
import com.quizsystem.security.InputSanitizer;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class FileStorageService {
    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "image/png",
            "image/jpeg",
            "image/webp",
            "application/pdf",
            "application/zip",
            "text/plain",
            "audio/mpeg");

    private final Path uploadRoot;
    private final Map<String, FileAsset> assets = new ConcurrentHashMap<>();

    public FileStorageService(String uploadRoot) {
        this.uploadRoot = Path.of(uploadRoot).toAbsolutePath().normalize();
    }

    public FileAsset registerMetadata(User owner, String category, String originalName, String mimeType) {
        String safeMimeType = InputSanitizer.clean(mimeType, 120);
        if (!ALLOWED_MIME_TYPES.contains(safeMimeType)) {
            throw new IllegalArgumentException("Unsupported file type");
        }
        String extension = extensionOf(originalName);
        String storedName = UUID.randomUUID() + extension;
        FileAsset asset = new FileAsset(
                UUID.randomUUID().toString(),
                owner.id(),
                InputSanitizer.clean(category, 80),
                InputSanitizer.clean(originalName, 180),
                storedName,
                safeMimeType,
                uploadRoot.resolve(storedName).toString(),
                Instant.now());
        assets.put(asset.id(), asset);
        return asset;
    }

    public boolean canAccess(User user, FileAsset asset, boolean activeQuizWindow) {
        if (user.role() == Role.ADMIN) {
            return true;
        }
        if (user.role() == Role.TEACHER) {
            return asset.ownerUserId().equals(user.id());
        }
        return activeQuizWindow && "quiz-asset".equals(asset.category());
    }

    public Map<String, FileAsset> assets() {
        return Map.copyOf(assets);
    }

    private static String extensionOf(String originalName) {
        String safe = InputSanitizer.clean(originalName, 180);
        int dot = safe.lastIndexOf('.');
        if (dot < 0 || dot == safe.length() - 1) {
            return "";
        }
        String extension = safe.substring(dot).toLowerCase();
        return extension.length() > 12 ? "" : extension;
    }
}
