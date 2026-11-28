package com.novacorp.inmonode.inmonodebackend.quoting.domain.model.aggregates;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.BuyerDocument;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.IdentityDocumentPhoto;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.PhoneNumber;
import org.jspecify.annotations.Nullable;

/**
 * The buyer's own data (US-19, Scenario 3): asked for before their first web separation blocks a lot, and offered
 * again, already filled, on the next ones. One per buyer account, which it refers to by id only.
 */
public class BuyerProfile {

    public static final int MAX_FULL_NAME_LENGTH = 200;

    private final @Nullable Long id;
    private final Long buyerId;
    private BuyerDocument document;
    private String fullName;
    private PhoneNumber phone;
    private IdentityDocumentPhoto identityDocument;

    private BuyerProfile(@Nullable Long id, Long buyerId, BuyerDocument document, String fullName, PhoneNumber phone,
                         IdentityDocumentPhoto identityDocument) {
        if (buyerId == null || document == null || phone == null || identityDocument == null) {
            throw new IllegalArgumentException(
                    "a buyer profile needs its buyer, document, phone and the photo of the document");
        }
        this.id = id;
        this.buyerId = buyerId;
        this.document = document;
        this.fullName = validName(fullName);
        this.phone = phone;
        this.identityDocument = identityDocument;
    }

    /** The buyer's first profile: every piece of data is required, the photo of the document too. */
    public static BuyerProfile create(Long buyerId, BuyerDocument document, String fullName, PhoneNumber phone,
                                      IdentityDocumentPhoto identityDocument) {
        return new BuyerProfile(null, buyerId, document, fullName, phone, identityDocument);
    }

    /** Rebuilds an already persisted profile. */
    public static BuyerProfile restore(Long id, Long buyerId, BuyerDocument document, String fullName,
                                       PhoneNumber phone, IdentityDocumentPhoto identityDocument) {
        return new BuyerProfile(id, buyerId, document, fullName, phone, identityDocument);
    }

    /**
     * The buyer corrects their data before a later separation. Without a new photo, the one already registered is
     * kept.
     */
    public void update(BuyerDocument document, String fullName, PhoneNumber phone,
                       @Nullable IdentityDocumentPhoto identityDocument) {
        if (document == null || phone == null) {
            throw new IllegalArgumentException("a buyer profile needs its document and phone");
        }
        this.fullName = validName(fullName);
        this.document = document;
        this.phone = phone;
        if (identityDocument != null) this.identityDocument = identityDocument;
    }

    /** Where the photo of the document lives in the file repository. */
    public String identityDocumentKey() {
        return identityDocument.objectKey(buyerId);
    }

    /** The name with its inner spaces collapsed, as it will be printed on the buyer's documents. */
    private static String validName(@Nullable String fullName) {
        var name = fullName == null ? "" : fullName.strip().replaceAll("\\s+", " ");
        if (name.isEmpty() || name.length() > MAX_FULL_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "fullName is required and must have at most %d characters".formatted(MAX_FULL_NAME_LENGTH));
        }
        return name;
    }

    public @Nullable Long getId() { return id; }
    public Long getBuyerId() { return buyerId; }
    public BuyerDocument getDocument() { return document; }
    public String getFullName() { return fullName; }
    public PhoneNumber getPhone() { return phone; }
    public IdentityDocumentPhoto getIdentityDocument() { return identityDocument; }
}
