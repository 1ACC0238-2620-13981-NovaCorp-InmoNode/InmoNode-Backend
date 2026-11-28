-- The buyer's own data, asked for on their first web separation (US-19, Scenario 3) and reused on the next ones: their
-- identity document (DNI or RUC), full name, phone and a photo of the document. The photo lives in the file repository
-- under buyer-profiles/{buyer_id}/{identity_document_id}.{jpg|png}. One profile per buyer account.
CREATE TABLE quoting_reservation.buyer_profiles (
    id                             BIGSERIAL PRIMARY KEY,
    buyer_id                       BIGINT       NOT NULL,
    document_type                  VARCHAR(3)   NOT NULL,
    document_number                VARCHAR(11)  NOT NULL,
    full_name                      VARCHAR(200) NOT NULL,
    phone                          VARCHAR(16)  NOT NULL,
    identity_document_id           UUID         NOT NULL,
    identity_document_content_type VARCHAR(20)  NOT NULL,
    identity_document_size_bytes   BIGINT       NOT NULL,
    created_at                     TIMESTAMP    NOT NULL,
    updated_at                     TIMESTAMP    NOT NULL,
    CONSTRAINT uq_buyer_profiles_buyer_id UNIQUE (buyer_id),
    CONSTRAINT ck_buyer_profiles_document CHECK (
        (document_type = 'DNI' AND document_number ~ '^[0-9]{8}$')
        OR (document_type = 'RUC' AND document_number ~ '^[0-9]{11}$')),
    CONSTRAINT ck_buyer_profiles_identity_document CHECK (
        identity_document_content_type IN ('image/jpeg', 'image/png')
        AND identity_document_size_bytes BETWEEN 1 AND 5242880)
);
