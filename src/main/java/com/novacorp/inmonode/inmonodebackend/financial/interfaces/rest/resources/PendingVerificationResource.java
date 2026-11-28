package com.novacorp.inmonode.inmonodebackend.financial.interfaces.rest.resources;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * One entry of the verification queue: a payment evidence waiting for a decision and what it pays for.
 *
 * @param reference     the voucher id
 * @param late          it arrived after the reservation stopped holding its lot: it can only be rejected
 * @param transactionId id of the reservation shared by every context
 * @param requesterId   the agent (field) or the buyer (web) who made the reservation
 * @param initialAmount    the down payment the evidence must cover, in {@code currency}
 * @param discountAmount   discount on the lot price the field agent agreed (US-58), in {@code currency}; {@code null}
 *                         when none, always for a web reservation
 * @param bonus            bonus the field agent agreed, which does not change the price; {@code null} when none
 * @param negotiationNotes notes of the field negotiation; {@code null} when none
 * @param voucherFileUrl               link to view the voucher file (JPEG, PNG or PDF) with a plain {@code GET}, to
 *                                     compare it with the data read from it before deciding
 * @param voucherFileUrlExpiresAt      the link is refused after this instant; read the queue again for a new one
 * @param identityDocumentPending     a field reservation whose agent has not attached the photo of the buyer's
 *                                     identity document yet, "Documento de identidad pendiente" (US-59); always
 *                                     {@code false} for a web reservation
 * @param identityDocumentUrl          link to view that photo with a plain {@code GET}, or, for a web reservation,
 *                                     the one the buyer registered before separating (US-19, Scenario 3);
 *                                     {@code null} while it is pending and for a web buyer who never registered one
 * @param identityDocumentUrlExpiresAt the link is refused after this instant; read the queue again for a new one
 * @param buyer                        the document, name and phone a web buyer registered with that photo (US-19,
 *                                     Scenario 3), to compare them before approving; {@code null} for a field
 *                                     reservation and for a web buyer who never registered them
 */
public record PendingVerificationResource(Long evidenceId, UUID reference, String source, BigDecimal amount,
                                          String currency, LocalDate operationDate, String operationCode,
                                          boolean manuallyCorrected, boolean late, Instant submittedAt,
                                          Long reservationId, UUID transactionId, String channel, Long requesterId,
                                          String reservationStatus, BigDecimal initialAmount, Long lotId,
                                          String lotCode, BigDecimal discountAmount, String bonus,
                                          String negotiationNotes, String voucherFileUrl,
                                          Instant voucherFileUrlExpiresAt, boolean identityDocumentPending,
                                          String identityDocumentUrl, Instant identityDocumentUrlExpiresAt,
                                          BuyerIdentificationResource buyer) {
}
