package com.novacorp.inmonode.inmonodebackend.quoting.infrastructure.persistence.jpa.adapters;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.aggregates.BuyerProfile;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.repositories.BuyerProfileRepository;
import com.novacorp.inmonode.inmonodebackend.quoting.infrastructure.persistence.jpa.assemblers.BuyerProfileEntityAssembler;
import com.novacorp.inmonode.inmonodebackend.quoting.infrastructure.persistence.jpa.entities.BuyerProfileEntity;
import com.novacorp.inmonode.inmonodebackend.quoting.infrastructure.persistence.jpa.repositories.BuyerProfileJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class BuyerProfileRepositoryImpl implements BuyerProfileRepository {

    private final BuyerProfileJpaRepository jpaRepository;

    public BuyerProfileRepositoryImpl(BuyerProfileJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public BuyerProfile save(BuyerProfile profile) {
        var entity = profile.getId() == null
                ? new BuyerProfileEntity()
                : jpaRepository.findById(profile.getId()).orElseGet(BuyerProfileEntity::new);
        var saved = jpaRepository.save(BuyerProfileEntityAssembler.copyToEntity(profile, entity));
        return BuyerProfileEntityAssembler.toDomain(saved);
    }

    @Override
    public Optional<BuyerProfile> findByBuyerId(Long buyerId) {
        return jpaRepository.findByBuyerId(buyerId).map(BuyerProfileEntityAssembler::toDomain);
    }
}
