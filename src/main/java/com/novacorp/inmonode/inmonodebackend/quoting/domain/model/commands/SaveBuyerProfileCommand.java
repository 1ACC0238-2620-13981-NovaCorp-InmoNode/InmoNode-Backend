package com.novacorp.inmonode.inmonodebackend.quoting.domain.model.commands;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.BuyerDocument;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.IdentityDocumentPhoto;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.PhoneNumber;
import org.jspecify.annotations.Nullable;

/**
 * The calling buyer registers or corrects their data before separating a lot (US-19, Scenario 3).
 *
 * @param identityDocument the photo just uploaded; required on the first profile, and when absent later the one
 *                         already registered is kept
 */
public record SaveBuyerProfileCommand(BuyerDocument document, String fullName, PhoneNumber phone,
                                      @Nullable IdentityDocumentPhoto identityDocument) {
}
