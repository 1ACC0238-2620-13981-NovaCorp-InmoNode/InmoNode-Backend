package com.novacorp.inmonode.inmonodebackend.quoting.domain.services;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.commands.RequestIdentityDocumentPhotoUploadCommand;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.commands.SaveBuyerProfileCommand;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.BuyerProfileView;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.IdentityDocumentPhotoUpload;
import com.novacorp.inmonode.inmonodebackend.shared.application.result.ApplicationError;
import com.novacorp.inmonode.inmonodebackend.shared.application.result.Result;

/**
 * Command side of the buyer's profile (US-19, Scenario 3).
 */
public interface BuyerProfileCommandService {

    /** A presigned URL, valid for 10 minutes, to upload the photo of the buyer's identity document. */
    Result<IdentityDocumentPhotoUpload, ApplicationError> handle(RequestIdentityDocumentPhotoUploadCommand command);

    /**
     * Registers the buyer's first profile or corrects it. Fails with {@code VALIDATION_ERROR} when a first profile
     * comes without the photo, and with {@code IDENTITY_DOCUMENT_FILE_NOT_UPLOADED} when the photo is not in the file
     * repository or differs from the declared type or size.
     */
    Result<BuyerProfileView, ApplicationError> handle(SaveBuyerProfileCommand command);
}
