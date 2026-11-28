package com.novacorp.inmonode.inmonodebackend.quoting.domain.services;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.queries.GetMyBuyerProfileQuery;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.BuyerProfileView;
import com.novacorp.inmonode.inmonodebackend.shared.application.result.ApplicationError;
import com.novacorp.inmonode.inmonodebackend.shared.application.result.Result;

/**
 * Query side of the buyer's profile (US-19, Scenario 3).
 */
public interface BuyerProfileQueryService {

    /** The calling buyer's profile; {@code BUYER_PROFILE_NOT_FOUND} until their first separation registers it. */
    Result<BuyerProfileView, ApplicationError> handle(GetMyBuyerProfileQuery query);
}
