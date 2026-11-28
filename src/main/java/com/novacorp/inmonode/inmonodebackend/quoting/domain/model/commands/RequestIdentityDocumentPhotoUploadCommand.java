package com.novacorp.inmonode.inmonodebackend.quoting.domain.model.commands;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.IdentityDocumentPhoto;

/**
 * The calling buyer asks where to upload the photo of their identity document (US-19, Scenario 3).
 */
public record RequestIdentityDocumentPhotoUploadCommand(IdentityDocumentPhoto photo) {
}
