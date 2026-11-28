package com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest.transform;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.commands.SaveBuyerProfileCommand;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.BuyerDocument;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.BuyerProfileView;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.IdentityDocumentPhoto;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.IdentityDocumentPhotoUpload;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.PhoneNumber;
import com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest.resources.BuyerProfileResource;
import com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest.resources.IdentityDocumentPhotoResource;
import com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest.resources.IdentityDocumentPhotoUploadResource;
import com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest.resources.SaveBuyerProfileResource;

public final class BuyerProfileResourceAssembler {

    private BuyerProfileResourceAssembler() {}

    /** @throws IllegalArgumentException for a document, phone or photo out of the rules, answered as 400 */
    public static SaveBuyerProfileCommand toCommand(SaveBuyerProfileResource resource) {
        var photo = resource.identityDocument();
        return new SaveBuyerProfileCommand(new BuyerDocument(resource.documentType(), resource.documentNumber()),
                resource.fullName(), new PhoneNumber(resource.phone()), photo == null ? null : toPhoto(photo));
    }

    /** @throws IllegalArgumentException for another type or a size out of range, answered as 400 */
    public static IdentityDocumentPhoto toPhoto(IdentityDocumentPhotoResource resource) {
        return new IdentityDocumentPhoto(resource.documentId(), resource.contentType(), resource.sizeBytes());
    }

    public static BuyerProfileResource toResourceFromView(BuyerProfileView view) {
        var profile = view.profile();
        var photo = profile.getIdentityDocument();
        return new BuyerProfileResource(profile.getDocument().type(), profile.getDocument().number(),
                profile.getFullName(), profile.getPhone().value(),
                new BuyerProfileResource.IdentityDocument(photo.documentId(), photo.contentType(), photo.sizeBytes(),
                        view.identityDocumentUrl().toString(), view.identityDocumentUrlExpiresAt()));
    }

    public static IdentityDocumentPhotoUploadResource toResourceFromUpload(IdentityDocumentPhotoUpload upload) {
        return new IdentityDocumentPhotoUploadResource(upload.uploadUrl().toString(), upload.objectKey(),
                upload.expiresAt(), upload.headers());
    }
}
