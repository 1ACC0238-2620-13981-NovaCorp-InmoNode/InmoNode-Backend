package com.novacorp.inmonode.inmonodebackend.quoting.infrastructure.persistence.jpa.entities;

import com.novacorp.inmonode.inmonodebackend.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * The buyer account is referenced by id, not by association: it belongs to another context.
 */
@Getter
@Setter
@Entity
@Table(name = "buyer_profiles", schema = "quoting_reservation")
public class BuyerProfileEntity extends AuditableAbstractPersistenceEntity {

    @Column(nullable = false, unique = true)
    private Long buyerId;

    @Column(nullable = false, length = 3)
    private String documentType;

    @Column(nullable = false, length = 11)
    private String documentNumber;

    @Column(nullable = false, length = 200)
    private String fullName;

    @Column(nullable = false, length = 16)
    private String phone;

    @Column(nullable = false)
    private UUID identityDocumentId;

    @Column(nullable = false, length = 20)
    private String identityDocumentContentType;

    @Column(nullable = false)
    private Long identityDocumentSizeBytes;
}
