package com.novacorp.inmonode.inmonodebackend.quoting.application.internal.commandservices;

import com.novacorp.inmonode.inmonodebackend.quoting.application.internal.outboundservices.acl.ExternalIamService;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.aggregates.BuyerProfile;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.commands.RequestIdentityDocumentPhotoUploadCommand;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.commands.SaveBuyerProfileCommand;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.BuyerProfileView;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.IdentityDocumentPhoto;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.IdentityDocumentPhotoUpload;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.repositories.BuyerProfileRepository;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.services.BuyerProfileCommandService;
import com.novacorp.inmonode.inmonodebackend.shared.application.result.ApplicationError;
import com.novacorp.inmonode.inmonodebackend.shared.application.result.Result;
import com.novacorp.inmonode.inmonodebackend.shared.application.storage.ObjectStorage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
public class BuyerProfileCommandServiceImpl implements BuyerProfileCommandService {

    /** Like the voucher uploads: the presigned URLs are valid for 10 minutes. */
    static final Duration URL_VALIDITY = Duration.ofMinutes(10);

    private final BuyerProfileRepository buyerProfileRepository;
    private final ObjectStorage objectStorage;
    private final ExternalIamService externalIamService;

    public BuyerProfileCommandServiceImpl(BuyerProfileRepository buyerProfileRepository, ObjectStorage objectStorage,
                                          ExternalIamService externalIamService) {
        this.buyerProfileRepository = buyerProfileRepository;
        this.objectStorage = objectStorage;
        this.externalIamService = externalIamService;
    }

    @Override
    public Result<IdentityDocumentPhotoUpload, ApplicationError> handle(
            RequestIdentityDocumentPhotoUploadCommand command) {
        var buyerId = externalIamService.currentBuyerId().orElse(null);
        if (buyerId == null) return Result.failure(unauthorized());
        var photo = command.photo();
        var key = photo.objectKey(buyerId);
        var signed = objectStorage.presignUpload(key, photo.contentType(), photo.sizeBytes(), URL_VALIDITY);
        return Result.success(new IdentityDocumentPhotoUpload(signed.url(), key, signed.expiresAt(), signed.headers()));
    }

    @Override
    @Transactional
    public Result<BuyerProfileView, ApplicationError> handle(SaveBuyerProfileCommand command) {
        var buyerId = externalIamService.currentBuyerId().orElse(null);
        if (buyerId == null) return Result.failure(unauthorized());
        var photo = command.identityDocument();
        if (photo != null && !isUploaded(buyerId, photo)) {
            return Result.failure(new ApplicationError("IDENTITY_DOCUMENT_FILE_NOT_UPLOADED",
                    "The identity document photo is not in the file repository",
                    "no %s file of %d bytes at %s; upload it with a new URL and save the profile again"
                            .formatted(photo.contentType(), photo.sizeBytes(), photo.objectKey(buyerId))));
        }
        var existing = buyerProfileRepository.findByBuyerId(buyerId);
        BuyerProfile profile;
        if (existing.isPresent()) {
            profile = existing.get();
            profile.update(command.document(), command.fullName(), command.phone(), photo);
        } else if (photo == null) {
            return Result.failure(ApplicationError.validationError("identityDocument",
                    "identityDocument: the photo of the identity document is required on the first separation"));
        } else {
            profile = BuyerProfile.create(buyerId, command.document(), command.fullName(), command.phone(), photo);
        }
        var saved = buyerProfileRepository.save(profile);
        var link = objectStorage.presignDownload(saved.identityDocumentKey(), URL_VALIDITY);
        return Result.success(new BuyerProfileView(saved, link.url(), link.expiresAt()));
    }

    /** The signature fixes type and size, but the client declares them again here, so both are checked. */
    private boolean isUploaded(Long buyerId, IdentityDocumentPhoto photo) {
        return objectStorage.describe(photo.objectKey(buyerId))
                .filter(stored -> stored.sizeBytes() == photo.sizeBytes())
                .map(ObjectStorage.StoredObject::contentType)
                .filter(contentType -> contentType.strip().equalsIgnoreCase(photo.contentType()))
                .isPresent();
    }

    private static ApplicationError unauthorized() {
        return new ApplicationError("UNAUTHORIZED", "The buyer is not authenticated");
    }
}
