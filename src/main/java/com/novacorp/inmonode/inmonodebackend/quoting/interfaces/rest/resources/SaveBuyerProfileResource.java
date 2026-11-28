package com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest.resources;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/**
 * @param documentType     DNI or RUC
 * @param documentNumber   8 digits for a DNI, 11 for a RUC
 * @param fullName         as it appears on the document, up to 200 characters
 * @param phone            7 to 15 digits, optionally after a leading +; spaces and hyphens are ignored
 * @param identityDocument the photo just uploaded; required on the first profile, omit it later to keep the current one
 */
public record SaveBuyerProfileResource(
        @NotBlank String documentType,
        @NotBlank String documentNumber,
        @NotBlank @Size(max = 200) String fullName,
        @NotBlank String phone,
        @Valid @Nullable IdentityDocumentPhotoResource identityDocument) {
}
