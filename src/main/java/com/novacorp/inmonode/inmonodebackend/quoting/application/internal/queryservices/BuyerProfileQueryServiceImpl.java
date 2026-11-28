package com.novacorp.inmonode.inmonodebackend.quoting.application.internal.queryservices;

import com.novacorp.inmonode.inmonodebackend.quoting.application.internal.outboundservices.acl.ExternalIamService;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.queries.GetMyBuyerProfileQuery;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.BuyerProfileView;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.repositories.BuyerProfileRepository;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.services.BuyerProfileQueryService;
import com.novacorp.inmonode.inmonodebackend.shared.application.result.ApplicationError;
import com.novacorp.inmonode.inmonodebackend.shared.application.result.Result;
import com.novacorp.inmonode.inmonodebackend.shared.application.storage.ObjectStorage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

@Service
@Transactional(readOnly = true)
public class BuyerProfileQueryServiceImpl implements BuyerProfileQueryService {

    /** Like the other downloads: the link to the photo lasts 10 minutes. */
    static final Duration DOWNLOAD_URL_VALIDITY = Duration.ofMinutes(10);

    private final BuyerProfileRepository buyerProfileRepository;
    private final ObjectStorage objectStorage;
    private final ExternalIamService externalIamService;

    public BuyerProfileQueryServiceImpl(BuyerProfileRepository buyerProfileRepository, ObjectStorage objectStorage,
                                        ExternalIamService externalIamService) {
        this.buyerProfileRepository = buyerProfileRepository;
        this.objectStorage = objectStorage;
        this.externalIamService = externalIamService;
    }

    @Override
    public Result<BuyerProfileView, ApplicationError> handle(GetMyBuyerProfileQuery query) {
        var buyerId = externalIamService.currentBuyerId().orElse(null);
        if (buyerId == null) {
            return Result.failure(new ApplicationError("UNAUTHORIZED", "The buyer is not authenticated"));
        }
        return buyerProfileRepository.findByBuyerId(buyerId)
                .map(profile -> {
                    var link = objectStorage.presignDownload(profile.identityDocumentKey(), DOWNLOAD_URL_VALIDITY);
                    return Result.<BuyerProfileView, ApplicationError>success(
                            new BuyerProfileView(profile, link.url(), link.expiresAt()));
                })
                .orElseGet(() -> Result.failure(ApplicationError.notFound("buyer_profile", "buyer " + buyerId)));
    }
}
