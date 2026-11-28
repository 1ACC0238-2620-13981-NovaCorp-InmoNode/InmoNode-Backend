package com.novacorp.inmonode.inmonodebackend.quoting.interfaces.rest;

import com.jayway.jsonpath.JsonPath;
import com.novacorp.inmonode.inmonodebackend.S3TestcontainersConfiguration;
import com.novacorp.inmonode.inmonodebackend.TestcontainersConfiguration;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.aggregates.Lot;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.aggregates.Project;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.FinancingRules;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.LotBoundary;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.LotDimensions;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.LotStatus;
import com.novacorp.inmonode.inmonodebackend.financial.domain.model.valueobjects.Money;
import com.novacorp.inmonode.inmonodebackend.financial.domain.repositories.LotRepository;
import com.novacorp.inmonode.inmonodebackend.financial.domain.repositories.ProjectRepository;
import com.novacorp.inmonode.inmonodebackend.iam.application.internal.outboundservices.tokens.TokenService;
import com.novacorp.inmonode.inmonodebackend.iam.domain.model.aggregates.User;
import com.novacorp.inmonode.inmonodebackend.iam.domain.model.valueobjects.Role;
import com.novacorp.inmonode.inmonodebackend.iam.domain.model.valueobjects.UserStatus;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.repositories.BuyerProfileRepository;
import com.novacorp.inmonode.inmonodebackend.quoting.infrastructure.persistence.jpa.repositories.SeparationRequestJpaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The buyer's data on their first web separation (US-19, Scenario 3), against a real PostgreSQL and a real
 * S3-compatible storage: the lot is not blocked until the buyer registers their document, name, phone and the photo of
 * their document, and the next separations find it already filled. Each test uses its own buyer and lot.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, S3TestcontainersConfiguration.class})
class BuyerProfileIntegrationTest {

    private static final AtomicLong BUYERS = new AtomicLong(19_300);

    private final HttpClient http = HttpClient.newHttpClient();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private LotRepository lotRepository;

    @Autowired
    private BuyerProfileRepository buyerProfileRepository;

    @Autowired
    private SeparationRequestJpaRepository separationRequestJpaRepository;

    @Test
    void aBuyerWithoutDataCannotSeparateUntilTheyRegisterThemWithThePhotoOfTheirDocument() throws Exception {
        var buyer = BUYERS.incrementAndGet();
        var lot = lot();
        var quotation = quote(buyer, lot);

        as(buyer, get("/api/v1/buyer-profile"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("BUYER_PROFILE_NOT_FOUND"));
        as(buyer, post("/api/v1/lots/{lotId}/separation-requests", lot.getId())
                        .header(HttpHeaders.ACCEPT_LANGUAGE, "es"), "{\"quotationId\": %d}".formatted(quotation))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code").value("BUYER_PROFILE_REQUIRED"))
                .andExpect(jsonPath("$.message").value(containsString("foto de tu documento de identidad")));
        assertEquals(LotStatus.AVAILABLE, reload(lot).getStatus(), "the lot is not blocked without the data");
        assertTrue(separationRequestJpaRepository.findAll().stream().noneMatch(r -> r.getBuyerId() == buyer));

        var photo = UUID.randomUUID();
        uploadPhoto(buyer, photo, "image/jpeg", 2048);
        as(buyer, put("/api/v1/buyer-profile"), profileBody("DNI", "45678912", " Ana  Quispe ", "987 654 321",
                photoBody(photo, "image/jpeg", 2048)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentType").value("DNI"))
                .andExpect(jsonPath("$.documentNumber").value("45678912"))
                .andExpect(jsonPath("$.fullName").value("Ana Quispe"))
                .andExpect(jsonPath("$.phone").value("987654321"))
                .andExpect(jsonPath("$.identityDocument.documentId").value(photo.toString()));

        separate(buyer, lot, quotation)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("BLOCKED"));
        assertEquals(LotStatus.BLOCKED, reload(lot).getStatus());
    }

    @Test
    void theNextSeparationFindsTheDataAlreadyFilledAndTheBuyerCanCorrectThem() throws Exception {
        var buyer = BUYERS.incrementAndGet();
        var photo = UUID.randomUUID();
        uploadPhoto(buyer, photo, "image/png", 4096);
        as(buyer, put("/api/v1/buyer-profile"), profileBody("DNI", "45678912", "Ana Quispe", "987654321",
                photoBody(photo, "image/png", 4096)))
                .andExpect(status().isOk());

        var answer = as(buyer, get("/api/v1/buyer-profile"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ana Quispe"))
                .andExpect(jsonPath("$.identityDocument.contentType").value("image/png"))
                .andExpect(jsonPath("$.identityDocument.sizeBytes").value(4096))
                .andReturn().getResponse().getContentAsString();
        var view = http.send(HttpRequest.newBuilder(URI.create(JsonPath.read(answer, "$.identityDocument.url")))
                .GET().build(), HttpResponse.BodyHandlers.ofByteArray());
        assertEquals(200, view.statusCode(), "the buyer can look at the photo they registered");
        assertEquals(4096, view.body().length);

        // Without a new photo, the registered one is kept.
        as(buyer, put("/api/v1/buyer-profile"), profileBody("RUC", "10456789121", "Ana Quispe Rojas",
                "+51 912 345 678", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.documentType").value("RUC"))
                .andExpect(jsonPath("$.phone").value("+51912345678"))
                .andExpect(jsonPath("$.identityDocument.documentId").value(photo.toString()));
        var stored = buyerProfileRepository.findByBuyerId(buyer).orElseThrow();
        assertEquals("Ana Quispe Rojas", stored.getFullName());
        assertEquals(photo, stored.getIdentityDocument().documentId());

        var lot = lot();
        separate(buyer, lot, quote(buyer, lot)).andExpect(status().isCreated());
    }

    @Test
    void theFirstProfileNeedsAPhotoThatIsReallyInTheRepository() throws Exception {
        var buyer = BUYERS.incrementAndGet();
        var photo = UUID.randomUUID();

        as(buyer, put("/api/v1/buyer-profile"), profileBody("DNI", "45678912", "Ana Quispe", "987654321", null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details").value(containsString("identityDocument")));
        as(buyer, put("/api/v1/buyer-profile"), profileBody("DNI", "45678912", "Ana Quispe", "987654321",
                photoBody(photo, "image/jpeg", 2048)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("IDENTITY_DOCUMENT_FILE_NOT_UPLOADED"));
        uploadPhoto(buyer, photo, "image/jpeg", 2048);
        as(buyer, put("/api/v1/buyer-profile"), profileBody("DNI", "45678912", "Ana Quispe", "987654321",
                photoBody(photo, "image/jpeg", 4096)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("IDENTITY_DOCUMENT_FILE_NOT_UPLOADED"));

        assertTrue(buyerProfileRepository.findByBuyerId(buyer).isEmpty());
    }

    @Test
    void theDocumentPhoneAndPhotoFollowTheirRules() throws Exception {
        var buyer = BUYERS.incrementAndGet();
        var photo = photoBody(UUID.randomUUID(), "image/jpeg", 2048);

        for (var body : List.of(
                profileBody("DNI", "4567891", "Ana Quispe", "987654321", photo),
                profileBody("RUC", "45678912", "Ana Quispe", "987654321", photo),
                profileBody("CE", "45678912", "Ana Quispe", "987654321", photo),
                profileBody("DNI", "45678912", "Ana Quispe", "98765", photo),
                profileBody("DNI", "45678912", " ", "987654321", photo),
                profileBody("DNI", "45678912", "Ana Quispe", "987654321",
                        photoBody(UUID.randomUUID(), "application/pdf", 2048)))) {
            as(buyer, put("/api/v1/buyer-profile"), body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
        }
        as(buyer, post("/api/v1/buyer-profile/identity-document/upload-url"),
                photoBody(UUID.randomUUID(), "image/jpeg", 5 * 1024 * 1024 + 1))
                .andExpect(status().isBadRequest());
        assertTrue(buyerProfileRepository.findByBuyerId(buyer).isEmpty());
    }

    @Test
    void onlyBuyersHaveABuyerProfile() throws Exception {
        var body = profileBody("DNI", "45678912", "Ana Quispe", "987654321",
                photoBody(UUID.randomUUID(), "image/jpeg", 2048));

        mockMvc.perform(get("/api/v1/buyer-profile").header(HttpHeaders.AUTHORIZATION, bearer(Role.FINANCE_ADMIN, 5L)))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/v1/buyer-profile").header(HttpHeaders.AUTHORIZATION, bearer(Role.FIELD_AGENT, 5L))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/v1/buyer-profile"))
                .andExpect(status().isUnauthorized());
    }

    /** Asks for the upload URL and PUTs the photo, as the portal does. */
    private void uploadPhoto(long buyer, UUID photo, String contentType, int sizeBytes) throws Exception {
        var answer = as(buyer, post("/api/v1/buyer-profile/identity-document/upload-url"),
                photoBody(photo, contentType, sizeBytes))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.objectKey").value("buyer-profiles/%d/%s.%s".formatted(buyer, photo,
                        contentType.equals("image/png") ? "png" : "jpg")))
                .andExpect(jsonPath("$.headers['Content-Type']").value(contentType))
                .andReturn().getResponse().getContentAsString();
        var upload = http.send(HttpRequest.newBuilder(URI.create(JsonPath.read(answer, "$.uploadUrl")))
                        .header("Content-Type", contentType)
                        .PUT(HttpRequest.BodyPublishers.ofByteArray(new byte[sizeBytes]))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        assertEquals(200, upload.statusCode(), upload.body());
    }

    private static String profileBody(String type, String number, String name, String phone, String photo) {
        return """
                {"documentType": "%s", "documentNumber": "%s", "fullName": "%s", "phone": "%s", "identityDocument": %s}"""
                .formatted(type, number, name, phone, photo == null ? "null" : photo);
    }

    private static String photoBody(UUID photo, String contentType, long sizeBytes) {
        return """
                {"documentId": "%s", "contentType": "%s", "sizeBytes": %d}""".formatted(photo, contentType, sizeBytes);
    }

    /** Simulates 9 000 down and 12 months, as the portal does before separating. */
    private long quote(long buyer, Lot lot) throws Exception {
        var response = as(buyer, post("/api/v1/lots/{lotId}/quotations", lot.getId()),
                "{\"initialPayment\": 9000, \"termMonths\": 12}")
                .andReturn().getResponse();
        assertEquals(201, response.getStatus(), response.getContentAsString());
        return JsonPath.<Integer>read(response.getContentAsString(), "$.id").longValue();
    }

    private ResultActions separate(long buyer, Lot lot, long quotation) throws Exception {
        return as(buyer, post("/api/v1/lots/{lotId}/separation-requests", lot.getId()),
                "{\"quotationId\": %d}".formatted(quotation));
    }

    private ResultActions as(long buyer, MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request.header(HttpHeaders.AUTHORIZATION, bearer(Role.BUYER, buyer)));
    }

    private ResultActions as(long buyer, MockHttpServletRequestBuilder request, String body) throws Exception {
        return as(buyer, request.contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private Lot reload(Lot lot) {
        return lotRepository.findByProjectId(lot.getProjectId()).getFirst();
    }

    /** A lot of its own published project, with a 20 % minimum down payment, 12 % a year and up to 120 months. */
    private Lot lot() {
        var rules = new FinancingRules(new BigDecimal("20"), new BigDecimal("12"), 120, BigDecimal.ONE);
        var project = Project.create("Datos del comprador", "Chilca", null, null, rules);
        project.publish(1);
        var projectId = projectRepository.save(project).getId();
        var boundary = LotBoundary.fromPolygonRings(List.of(List.of(
                List.of(0.0, 0.0), List.of(0.001, 0.0), List.of(0.001, 0.001), List.of(0.0, 0.0))));
        return lotRepository.saveAll(List.of(Lot.register(projectId, "B-01",
                new LotDimensions(new BigDecimal("120"), null, null), Money.of(new BigDecimal("45000")), boundary)))
                .getFirst();
    }

    private String bearer(Role role, long userId) {
        var user = User.restore(userId, role.name().toLowerCase() + userId + "@mail.com", "hash", role,
                UserStatus.ACTIVE, null, null, 0, null);
        return "Bearer " + tokenService.generateToken(user);
    }
}
