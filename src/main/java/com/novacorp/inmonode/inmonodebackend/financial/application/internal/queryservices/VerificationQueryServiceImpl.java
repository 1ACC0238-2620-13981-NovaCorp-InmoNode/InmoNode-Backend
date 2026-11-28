package com.novacorp.inmonode.inmonodebackend.financial.application.internal.queryservices;

import com.novacorp.inmonode.inmonodebackend.financial.application.internal.outboundservices.acl.ExternalBuyerProfileService;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.aggregates.Lot;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.aggregates.Reservation;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.entities.PaymentEvidence;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.queries.GetPendingVerificationsQuery;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.BuyerIdentification;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.PendingVerification;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.ReservationChannel;
import com.novacorp.inmonode.inmonodebackend.financial.domain.repositories.LotRepository;
import com.novacorp.inmonode.inmonodebackend.financial.domain.repositories.ReservationRepository;
import com.novacorp.inmonode.inmonodebackend.financial.domain.services.VerificationQueryService;
import com.novacorp.inmonode.inmonodebackend.shared.application.storage.ObjectStorage;
import com.novacorp.inmonode.inmonodebackend.shared.application.storage.ObjectStorage.PresignedDownload;
import com.novacorp.inmonode.inmonodebackend.shared.domain.model.valueobjects.PageResult;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.HashMap;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class VerificationQueryServiceImpl implements VerificationQueryService {

    /** Like the other downloads: the links to the voucher and to the identity document photo last 10 minutes. */
    static final Duration DOWNLOAD_URL_VALIDITY = Duration.ofMinutes(10);

    private final ReservationRepository reservationRepository;
    private final LotRepository lotRepository;
    private final ObjectStorage objectStorage;
    private final ExternalBuyerProfileService externalBuyerProfileService;

    public VerificationQueryServiceImpl(ReservationRepository reservationRepository, LotRepository lotRepository,
                                        ObjectStorage objectStorage,
                                        ExternalBuyerProfileService externalBuyerProfileService) {
        this.reservationRepository = reservationRepository;
        this.lotRepository = lotRepository;
        this.objectStorage = objectStorage;
        this.externalBuyerProfileService = externalBuyerProfileService;
    }

    @Override
    public PageResult<PendingVerification> handle(GetPendingVerificationsQuery query) {
        var page = reservationRepository.findPendingEvidences(query.pagination());
        var lots = new HashMap<Long, Lot>();
        var identityDocuments = new HashMap<Long, Optional<PresignedDownload>>();
        var buyers = new HashMap<Long, Optional<BuyerIdentification>>();
        var items = page.items().stream()
                .map(found -> {
                    var reservation = found.reservation();
                    var buyer = reservation.getChannel() == ReservationChannel.WEB
                            ? buyers.computeIfAbsent(reservation.getRequesterId(),
                                    externalBuyerProfileService::identificationOf).orElse(null)
                            : null;
                    return new PendingVerification(found.evidence(), reservation,
                            lots.computeIfAbsent(reservation.getLotId(),
                                    lotId -> lotRepository.findById(lotId).orElseThrow()),
                            voucherFileLink(found.evidence()),
                            identityDocuments.computeIfAbsent(reservation.getId(),
                                    id -> Optional.ofNullable(identityDocumentLink(reservation, buyer))).orElse(null),
                            buyer);
                })
                .toList();
        return new PageResult<>(items, page.totalCount(), page.page(), page.limit());
    }

    /** The reviewer looks at the voucher itself, not only at the data read from it, before deciding. */
    private @Nullable PresignedDownload voucherFileLink(PaymentEvidence evidence) {
        var objectKey = evidence.getObjectKey();
        return objectKey == null ? null : objectStorage.presignDownload(objectKey, DOWNLOAD_URL_VALIDITY);
    }

    /**
     * The reviewer compares the photo with the buyer's data before approving the payment: the photo the field agent
     * attached (US-59), or the one the web buyer registered before separating (US-19, Scenario 3).
     */
    private @Nullable PresignedDownload identityDocumentLink(Reservation reservation,
                                                             @Nullable BuyerIdentification buyer) {
        var document = reservation.getIdentityDocument();
        var objectKey = document != null ? document.objectKey()
                : buyer != null ? buyer.identityDocumentObjectKey() : null;
        return objectKey == null ? null : objectStorage.presignDownload(objectKey, DOWNLOAD_URL_VALIDITY);
    }
}
