package com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects;

import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * The photo of the buyer's identity document (US-19, Scenario 3), uploaded straight to the file repository: a JPEG or
 * a PNG up to 5 MB. This context's own copy of the rules for photos, since no domain code is shared between contexts.
 *
 * @param documentId  id the client generated for the photo; a retry sends the same one, so it writes the same object
 * @param contentType {@code image/jpeg} or {@code image/png}, in lower case
 * @param sizeBytes   exact size of the file, up to 5 MB
 */
public record IdentityDocumentPhoto(UUID documentId, String contentType, long sizeBytes) {

    public static final long MAX_SIZE_BYTES = 5L * 1024 * 1024;
    private static final Map<String, String> EXTENSIONS = Map.of("image/jpeg", "jpg", "image/png", "png");

    public IdentityDocumentPhoto {
        if (documentId == null) {
            throw new IllegalArgumentException("documentId is required");
        }
        contentType = normalized(contentType);
        if (!EXTENSIONS.containsKey(contentType)) {
            throw new IllegalArgumentException("contentType must be image/jpeg or image/png");
        }
        if (sizeBytes < 1 || sizeBytes > MAX_SIZE_BYTES) {
            throw new IllegalArgumentException("sizeBytes must be between 1 and %d (5 MB)".formatted(MAX_SIZE_BYTES));
        }
    }

    /** Where the photo of the buyer lives: {@code buyer-profiles/{buyerId}/{documentId}.{jpg|png}}. */
    public String objectKey(Long buyerId) {
        return "buyer-profiles/%d/%s.%s".formatted(buyerId, documentId, EXTENSIONS.get(contentType));
    }

    private static String normalized(@Nullable String contentType) {
        return contentType == null ? "" : contentType.strip().toLowerCase(Locale.ROOT);
    }
}
