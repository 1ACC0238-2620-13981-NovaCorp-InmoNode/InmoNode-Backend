package com.novacorp.inmonode.inmonodebackend.quoting.infrastructure.persistence.jpa.assemblers;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.aggregates.BuyerProfile;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.BuyerDocument;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.IdentityDocumentPhoto;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.PhoneNumber;
import com.novacorp.inmonode.inmonodebackend.quoting.infrastructure.persistence.jpa.entities.BuyerProfileEntity;

/**
 * Translates between the {@link BuyerProfile} aggregate and its JPA persistence entity.
 */
public final class BuyerProfileEntityAssembler {

    private BuyerProfileEntityAssembler() {}

    public static BuyerProfile toDomain(BuyerProfileEntity entity) {
        return BuyerProfile.restore(entity.getId(), entity.getBuyerId(),
                new BuyerDocument(entity.getDocumentType(), entity.getDocumentNumber()), entity.getFullName(),
                new PhoneNumber(entity.getPhone()),
                new IdentityDocumentPhoto(entity.getIdentityDocumentId(), entity.getIdentityDocumentContentType(),
                        entity.getIdentityDocumentSizeBytes()));
    }

    /** Copies the aggregate state onto the entity; audit columns and id stay untouched. */
    public static BuyerProfileEntity copyToEntity(BuyerProfile profile, BuyerProfileEntity entity) {
        entity.setBuyerId(profile.getBuyerId());
        entity.setDocumentType(profile.getDocument().type());
        entity.setDocumentNumber(profile.getDocument().number());
        entity.setFullName(profile.getFullName());
        entity.setPhone(profile.getPhone().value());
        var photo = profile.getIdentityDocument();
        entity.setIdentityDocumentId(photo.documentId());
        entity.setIdentityDocumentContentType(photo.contentType());
        entity.setIdentityDocumentSizeBytes(photo.sizeBytes());
        return entity;
    }
}
