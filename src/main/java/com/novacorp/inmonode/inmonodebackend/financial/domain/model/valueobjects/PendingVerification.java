package com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects;

import com.novacorp.inmonode.inmonodebackend.financial.domain.model.aggregates.Lot;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.aggregates.Reservation;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.entities.PaymentEvidence;
import com.novacorp.inmonode.inmonodebackend.shared.application.storage.ObjectStorage.PresignedDownload;
import org.jspecify.annotations.Nullable;

/**
 * One entry of the verification queue: a pending evidence with the reservation and the lot it pays for.
 *
 * @param voucherFile      link to view the voucher file the evidence was read from, so the reviewer compares it with
 *                         the data before deciding; {@code null} for an evidence without a file
 * @param identityDocument link to view the photo of the buyer's identity document: the one the field agent attached
 *                         (US-59), or the one the web buyer registered before separating (US-19, Scenario 3);
 *                         {@code null} while it is pending, and for a web buyer who never registered one
 * @param buyer            what the web buyer registered with that photo, to compare them; {@code null} for a field
 *                         reservation and for a web buyer who never registered it
 */
public record PendingVerification(PaymentEvidence evidence, Reservation reservation, Lot lot,
                                  @Nullable PresignedDownload voucherFile,
                                  @Nullable PresignedDownload identityDocument,
                                  @Nullable BuyerIdentification buyer) {
}
