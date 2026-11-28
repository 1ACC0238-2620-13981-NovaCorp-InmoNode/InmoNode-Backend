package com.novacorp.inmonode.inmonodebackend.quoting.application.acl;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.repositories.BuyerProfileRepository;
import com.novacorp.inmonode.inmonodebackend.quoting.interfaces.acl.BuyerProfileFacade;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class BuyerProfileFacadeImpl implements BuyerProfileFacade {

    private final BuyerProfileRepository buyerProfileRepository;

    public BuyerProfileFacadeImpl(BuyerProfileRepository buyerProfileRepository) {
        this.buyerProfileRepository = buyerProfileRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BuyerData> findByBuyerId(Long buyerId) {
        return buyerProfileRepository.findByBuyerId(buyerId).map(profile -> new BuyerData(
                profile.getDocument().type(), profile.getDocument().number(), profile.getFullName(),
                profile.getPhone().value(), profile.identityDocumentKey()));
    }
}
