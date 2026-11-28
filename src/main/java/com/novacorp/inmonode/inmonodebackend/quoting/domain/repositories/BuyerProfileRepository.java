package com.novacorp.inmonode.inmonodebackend.quoting.domain.repositories;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.aggregates.BuyerProfile;

import java.util.Optional;

/**
 * Persistence abstraction for the {@link BuyerProfile} aggregate.
 */
public interface BuyerProfileRepository {

    /**
     * @return the persisted profile, with its generated id
     */
    BuyerProfile save(BuyerProfile profile);

    Optional<BuyerProfile> findByBuyerId(Long buyerId);
}
