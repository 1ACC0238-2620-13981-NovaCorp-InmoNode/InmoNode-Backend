package com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.commands.RequestIdentityDocumentPhotoUploadCommand;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.queries.GetMyBuyerProfileQuery;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.services.BuyerProfileCommandService;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.services.BuyerProfileQueryService;
import com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest.resources.IdentityDocumentPhotoResource;
import com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest.resources.SaveBuyerProfileResource;
import com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest.transform.BuyerProfileResourceAssembler;
import com.novacorp.inmonode.inmonodebackend.shared.interfaces.rest.transform.ResponseEntityAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/buyer-profile")
@Tag(name = "Separation requests", description = "Separation of lots from the web portal")
public class BuyerProfileController {

    private final BuyerProfileCommandService buyerProfileCommandService;
    private final BuyerProfileQueryService buyerProfileQueryService;

    public BuyerProfileController(BuyerProfileCommandService buyerProfileCommandService,
                                  BuyerProfileQueryService buyerProfileQueryService) {
        this.buyerProfileCommandService = buyerProfileCommandService;
        this.buyerProfileQueryService = buyerProfileQueryService;
    }

    @GetMapping
    @PreAuthorize("hasRole('BUYER')")
    @Operation(summary = "Get my buyer data (US-19, Scenario 3)",
            description = "Buyers only (BUYER). The document, full name, phone and identity document photo registered "
                    + "on the first separation, to fill the form of the next ones; identityDocument.url shows the "
                    + "photo for 10 minutes. Answers 404 BUYER_PROFILE_NOT_FOUND until they are registered.")
    public ResponseEntity<?> get() {
        return ResponseEntityAssembler.toResponseEntityFromResult(
                buyerProfileQueryService.handle(new GetMyBuyerProfileQuery()),
                BuyerProfileResourceAssembler::toResourceFromView, HttpStatus.OK);
    }

    @PostMapping("/identity-document/upload-url")
    @PreAuthorize("hasRole('BUYER')")
    @Operation(summary = "Get a presigned URL to upload the photo of my identity document (US-19, Scenario 3)",
            description = "Buyers only (BUYER). Upload the photo with a single PUT to uploadUrl, sending the returned "
                    + "headers exactly as given; the URL is valid for 10 minutes and the storage answers 403 to any "
                    + "other type or size. Accepts image/jpeg and image/png up to 5 MB (400 otherwise). Then save the "
                    + "profile with the same documentId, contentType and sizeBytes.")
    public ResponseEntity<?> requestUploadUrl(@Valid @RequestBody IdentityDocumentPhotoResource resource) {
        var command = new RequestIdentityDocumentPhotoUploadCommand(BuyerProfileResourceAssembler.toPhoto(resource));
        return ResponseEntityAssembler.toResponseEntityFromResult(buyerProfileCommandService.handle(command),
                BuyerProfileResourceAssembler::toResourceFromUpload, HttpStatus.OK);
    }

    @PutMapping
    @PreAuthorize("hasRole('BUYER')")
    @Operation(summary = "Register or correct my buyer data (US-19, Scenario 3)",
            description = "Buyers only (BUYER). Required before the first separation: without it, separating a lot "
                    + "answers 422 BUYER_PROFILE_REQUIRED and the lot is not blocked. documentType is DNI (8 digits) "
                    + "or RUC (11 digits); phone has 7 to 15 digits, optionally after a leading +. The first time, "
                    + "identityDocument is required (400 VALIDATION_ERROR otherwise); later, omit it to keep the "
                    + "registered photo. Answers 200 with the saved data, and 400 IDENTITY_DOCUMENT_FILE_NOT_UPLOADED "
                    + "when the photo is not in the file repository or differs from the declared type or size.")
    public ResponseEntity<?> save(@Valid @RequestBody SaveBuyerProfileResource resource) {
        return ResponseEntityAssembler.toResponseEntityFromResult(
                buyerProfileCommandService.handle(BuyerProfileResourceAssembler.toCommand(resource)),
                BuyerProfileResourceAssembler::toResourceFromView, HttpStatus.OK);
    }
}
