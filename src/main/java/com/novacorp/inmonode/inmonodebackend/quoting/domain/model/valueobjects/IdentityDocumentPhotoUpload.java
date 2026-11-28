package com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects;

import java.net.URI;
import java.time.Instant;
import java.util.Map;

/**
 * Permission to upload the photo of the buyer's identity document straight to the file repository (US-19, Scenario 3).
 *
 * @param uploadUrl presigned URL for a single {@code PUT} of the file
 * @param objectKey where the file will be stored
 * @param expiresAt after this instant the URL is refused and a new one must be requested
 * @param headers   headers the {@code PUT} must carry, exactly as given; the storage rejects any other type or size
 */
public record IdentityDocumentPhotoUpload(URI uploadUrl, String objectKey, Instant expiresAt,
                                          Map<String, String> headers) {

    public IdentityDocumentPhotoUpload {
        headers = Map.copyOf(headers);
    }
}
