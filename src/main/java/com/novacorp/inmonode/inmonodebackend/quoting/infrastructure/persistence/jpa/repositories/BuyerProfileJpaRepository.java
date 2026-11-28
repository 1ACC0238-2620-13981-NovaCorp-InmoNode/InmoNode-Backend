package com.novacorp.inmonode.inmonodebackend.quoting.infrastructure.persistence.jpa.repositories;

import com.novacorp.inmonode.inmonodebackend.quoting.infrastructure.persistence.jpa.entities.BuyerProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BuyerProfileJpaRepository extends JpaRepository<BuyerProfileEntity, Long> {

    Optional<BuyerProfileEntity> findByBuyerId(Long buyerId);
}
