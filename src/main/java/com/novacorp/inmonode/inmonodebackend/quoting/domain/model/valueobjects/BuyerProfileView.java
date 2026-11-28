package com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.aggregates.BuyerProfile;

import java.net.URI;
import java.time.Instant;

/**
 * The buyer's profile as they see it before separating a lot, with a short-lived link to the photo they registered,
 * so they can check it is the right one.
 *
 * @param identityDocumentUrl          link to view the photo with a plain {@code GET}
 * @param identityDocumentUrlExpiresAt the link is refused after this instant
 */
public record BuyerProfileView(BuyerProfile profile, URI identityDocumentUrl, Instant identityDocumentUrlExpiresAt) {
}
