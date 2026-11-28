package com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects;

/**
 * Who a web buyer is, as they registered it before their first separation (US-19, Scenario 3): the back office
 * compares it with the photo of the document before approving the payment, and the contract names the buyer by it.
 *
 * @param documentType              {@code DNI} or {@code RUC}
 * @param fullName                  the name as it reads on the document; for a RUC, the business name
 * @param identityDocumentObjectKey where the photo of the identity document lives in the file repository
 */
public record BuyerIdentification(String documentType, String documentNumber, String fullName, String phone,
                                  String identityDocumentObjectKey) {

    /** How the documents name the buyer, e.g. {@code Ana Quispe, con DNI N.° 45678912}. */
    public String describe() {
        return fullName + ", con " + documentType + " N.° " + documentNumber;
    }
}
