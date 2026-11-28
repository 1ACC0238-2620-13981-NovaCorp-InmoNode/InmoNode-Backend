package com.novacorp.inmonode.inmonodebackend.quoting;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.aggregates.BuyerProfile;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.BuyerDocument;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.IdentityDocumentPhoto;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.PhoneNumber;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.repositories.BuyerProfileRepository;

import java.util.UUID;

/**
 * Gives a test buyer the data their first web separation asks for (US-19, Scenario 3), as if they had filled the
 * form, so tests about what comes after the separation start from a buyer who can separate.
 */
public final class BuyerProfiles {

    private BuyerProfiles() {}

    /** Registers a profile for {@code buyerId} unless it already has one. */
    public static void registerFor(BuyerProfileRepository repository, long buyerId) {
        if (repository.findByBuyerId(buyerId).isPresent()) return;
        repository.save(BuyerProfile.create(buyerId, new BuyerDocument("DNI", "45678912"), "Comprador de Prueba",
                new PhoneNumber("987654321"), new IdentityDocumentPhoto(UUID.randomUUID(), "image/jpeg", 2048)));
    }
}
