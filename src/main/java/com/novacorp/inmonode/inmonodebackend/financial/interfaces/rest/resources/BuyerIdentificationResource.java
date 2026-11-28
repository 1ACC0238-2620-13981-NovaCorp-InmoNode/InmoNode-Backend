package com.novacorp.inmonode.inmonodebackend.financial.interfaces.rest.resources;

/**
 * What a web buyer registered before their first separation (US-19, Scenario 3).
 *
 * @param documentType {@code DNI} or {@code RUC}
 * @param fullName     the name as it reads on the document; for a RUC, the business name
 * @param phone        digits only, with a leading {@code +} when the buyer typed one
 */
public record BuyerIdentificationResource(String documentType, String documentNumber, String fullName,
                                          String phone) {
}
