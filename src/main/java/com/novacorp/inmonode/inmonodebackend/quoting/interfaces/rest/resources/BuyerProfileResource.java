package com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest.resources;

import java.time.Instant;
import java.util.UUID;

/**
 * The buyer's data, used to fill the separation form after the first one (US-19, Scenario 3).
 *
 * @param identityDocument the registered photo, with a link to view it that lasts 10 minutes
 */
public record BuyerProfileResource(String documentType, String documentNumber, String fullName, String phone,
                                   IdentityDocument identityDocument) {

    /**
     * @param url          view the photo with a plain {@code GET}
     * @param urlExpiresAt the link is refused after this instant; read the profile again for a new one
     */
    public record IdentityDocument(UUID documentId, String contentType, long sizeBytes, String url,
                                   Instant urlExpiresAt) {
    }
}
