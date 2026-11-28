package com.novacorp.inmonode.inmonodebackend.financial.application.internal.outboundservices.acl;

import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.BuyerIdentification;
import com.novacorp.inmonode.inmonodebackend.quoting.interfaces.acl.BuyerProfileFacade;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Anti-corruption layer towards quoting: the data a web buyer registered before their first separation (US-19,
 * Scenario 3), in this context's terms.
 */
@Service
public class ExternalBuyerProfileService {

    private final BuyerProfileFacade buyerProfileFacade;

    public ExternalBuyerProfileService(BuyerProfileFacade buyerProfileFacade) {
        this.buyerProfileFacade = buyerProfileFacade;
    }

    /** Empty for a buyer who never registered their data, e.g. one who separated before they were asked for. */
    public Optional<BuyerIdentification> identificationOf(Long buyerId) {
        return buyerProfileFacade.findByBuyerId(buyerId).map(data -> new BuyerIdentification(data.documentType(),
                data.documentNumber(), data.fullName(), data.phone(), data.identityDocumentObjectKey()));
    }
}
