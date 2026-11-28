package com.novacorp.inmonode.inmonodebackend.quoting.interfaces.acl;

import java.util.Optional;

/**
 * Internal read of the data a web buyer registered before their first separation (US-19, Scenario 3), for the
 * contexts that verify their payments and write their documents.
 */
public interface BuyerProfileFacade {

    /** The buyer's data as they stand now; empty when the buyer never registered them. */
    Optional<BuyerData> findByBuyerId(Long buyerId);

    /**
     * @param documentType              {@code DNI} or {@code RUC}
     * @param phone                     digits only, with a leading {@code +} when the buyer typed one
     * @param identityDocumentObjectKey where the photo of the identity document lives in the file repository
     */
    record BuyerData(String documentType, String documentNumber, String fullName, String phone,
                     String identityDocumentObjectKey) {
    }
}
