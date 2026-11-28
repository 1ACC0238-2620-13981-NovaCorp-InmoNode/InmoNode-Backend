package com.novacorp.inmonode.inmonodebackend.financial.application.internal.queryservices;

import com.novacorp.inmonode.inmonodebackend.financial.application.internal.outboundservices.acl.ExternalBuyerProfileService;
import com.novacorp.inmonode.inmonodebackend.financial.application.internal.outboundservices.acl.ExternalIamService;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.aggregates.Lot;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.aggregates.Project;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.aggregates.Reservation;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.queries.GetContractsToIssueQuery;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.queries.GetReservationContractQuery;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.BuyerIdentification;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.ContractAvailability;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.ContractToIssue;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.ReservationContract;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.ReservationStatus;
import com.novacorp.inmonode.inmonodebackend.financial.domain.repositories.ContractRepository;
import com.novacorp.inmonode.inmonodebackend.financial.domain.repositories.LotRepository;
import com.novacorp.inmonode.inmonodebackend.financial.domain.repositories.ProjectRepository;
import com.novacorp.inmonode.inmonodebackend.financial.domain.repositories.ReservationRepository;
import com.novacorp.inmonode.inmonodebackend.financial.domain.services.ContractQueryService;
import com.novacorp.inmonode.inmonodebackend.shared.application.result.ApplicationError;
import com.novacorp.inmonode.inmonodebackend.shared.application.result.Result;
import com.novacorp.inmonode.inmonodebackend.shared.application.storage.ObjectStorage;
import com.novacorp.inmonode.inmonodebackend.shared.domain.model.valueobjects.PageResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ContractQueryServiceImpl implements ContractQueryService {

    /** A download link works for 10 minutes, like every other link to a file. */
    static final Duration DOWNLOAD_URL_VALIDITY = Duration.ofMinutes(10);

    private final ReservationRepository reservationRepository;
    private final ContractRepository contractRepository;
    private final LotRepository lotRepository;
    private final ProjectRepository projectRepository;
    private final ObjectStorage objectStorage;
    private final ExternalIamService externalIamService;
    private final ExternalBuyerProfileService externalBuyerProfileService;

    public ContractQueryServiceImpl(ReservationRepository reservationRepository,
                                    ContractRepository contractRepository, LotRepository lotRepository,
                                    ProjectRepository projectRepository, ObjectStorage objectStorage,
                                    ExternalIamService externalIamService,
                                    ExternalBuyerProfileService externalBuyerProfileService) {
        this.reservationRepository = reservationRepository;
        this.contractRepository = contractRepository;
        this.lotRepository = lotRepository;
        this.projectRepository = projectRepository;
        this.objectStorage = objectStorage;
        this.externalIamService = externalIamService;
        this.externalBuyerProfileService = externalBuyerProfileService;
    }

    /** Lots, projects and buyers repeat across a page, so each one is read once. */
    @Override
    public PageResult<ContractToIssue> handle(GetContractsToIssueQuery query) {
        var page = reservationRepository.findAwaitingContract(query.pagination());
        var lots = new HashMap<Long, Lot>();
        var projects = new HashMap<Long, Project>();
        var buyerEmails = new HashMap<Long, Optional<String>>();
        var buyers = new HashMap<Long, Optional<BuyerIdentification>>();
        var items = page.items().stream()
                .map(reservation -> {
                    var lot = lots.computeIfAbsent(reservation.getLotId(),
                            lotId -> lotRepository.findById(lotId).orElseThrow());
                    var project = projects.computeIfAbsent(lot.getProjectId(),
                            projectId -> projectRepository.findById(projectId).orElseThrow());
                    var buyerEmail = buyerEmails.computeIfAbsent(reservation.getRequesterId(),
                            externalIamService::emailOf).orElse(null);
                    var buyer = buyers.computeIfAbsent(reservation.getRequesterId(),
                            externalBuyerProfileService::identificationOf).orElse(null);
                    return new ContractToIssue(reservation, lot, project, buyerEmail, buyer);
                })
                .toList();
        return new PageResult<>(items, page.totalCount(), page.page(), page.limit());
    }

    @Override
    public Result<ReservationContract, ApplicationError> handle(GetReservationContractQuery query) {
        var buyerId = externalIamService.currentUserId().orElse(null);
        if (buyerId == null) {
            return Result.failure(new ApplicationError("UNAUTHORIZED", "The buyer is not authenticated"));
        }
        var reservation = reservationRepository.findBySourceEventId(query.transactionId())
                .filter(found -> found.getRequesterId().equals(buyerId))
                .orElse(null);
        if (reservation == null) {
            return Result.failure(ApplicationError.notFound("reservation", query.transactionId().toString()));
        }
        var contract = contractRepository.findByReservationId(Objects.requireNonNull(reservation.getId()));
        if (contract.isEmpty()) {
            return Result.success(new ReservationContract(reservation, availabilityWithoutContract(reservation),
                    null, null, null));
        }
        var download = objectStorage.presignDownload(contract.get().getObjectKey(), DOWNLOAD_URL_VALIDITY);
        var signed = contract.get().getSignedDocument() == null ? null
                : objectStorage.presignDownload(contract.get().getSignedDocument().objectKey(), DOWNLOAD_URL_VALIDITY);
        return Result.success(new ReservationContract(reservation, ContractAvailability.ISSUED, contract.get(),
                download.url(), download.expiresAt(), signed == null ? null : signed.url(),
                signed == null ? null : signed.expiresAt()));
    }

    /** US-21, Scenario 2: once the payment arrived, the contract is on its way. */
    private static ContractAvailability availabilityWithoutContract(Reservation reservation) {
        var paid = reservation.getStatus() == ReservationStatus.PENDING_VERIFICATION
                || reservation.getStatus() == ReservationStatus.VERIFIED;
        return paid ? ContractAvailability.IN_PREPARATION : ContractAvailability.NOT_AVAILABLE;
    }
}
