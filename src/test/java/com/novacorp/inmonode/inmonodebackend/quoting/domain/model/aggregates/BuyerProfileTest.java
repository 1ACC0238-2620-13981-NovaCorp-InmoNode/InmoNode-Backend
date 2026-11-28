package com.novacorp.inmonode.inmonodebackend.quoting.domain.model.aggregates;

import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.BuyerDocument;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.IdentityDocumentPhoto;
import com.novacorp.inmonode.inmonodebackend.quoting.domain.model.valueobjects.PhoneNumber;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class BuyerProfileTest {

    private static final UUID PHOTO = UUID.fromString("7b1f2c4e-0d3a-4c55-9e61-2f3a4b5c6d7e");

    @Test
    void theFirstProfileKeepsTheDocumentNameAndPhoneAsThePortalWillPrintThem() {
        var profile = BuyerProfile.create(42L, new BuyerDocument(" dni ", " 45678912 "), "  Ana   María  Quispe ",
                new PhoneNumber("+51 987-654-321"), photo("IMAGE/JPEG"));

        assertEquals("DNI", profile.getDocument().type());
        assertEquals("45678912", profile.getDocument().number());
        assertEquals("Ana María Quispe", profile.getFullName());
        assertEquals("+51987654321", profile.getPhone().value());
        assertEquals("image/jpeg", profile.getIdentityDocument().contentType());
        assertEquals("buyer-profiles/42/" + PHOTO + ".jpg", profile.identityDocumentKey());
    }

    @Test
    void aDniHasEightDigitsAndARucEleven() {
        assertDoesNotThrow(() -> new BuyerDocument("RUC", "20123456789"));
        assertThrows(IllegalArgumentException.class, () -> new BuyerDocument("DNI", "4567891"));
        assertThrows(IllegalArgumentException.class, () -> new BuyerDocument("DNI", "4567891A"));
        assertThrows(IllegalArgumentException.class, () -> new BuyerDocument("RUC", "45678912"));
        assertThrows(IllegalArgumentException.class, () -> new BuyerDocument("PASSPORT", "AB123456"));
        assertThrows(IllegalArgumentException.class, () -> new BuyerDocument(null, "45678912"));
    }

    @Test
    void aPhoneHasSevenToFifteenDigits() {
        assertEquals("014567890", new PhoneNumber("(01) 456.7890").value());
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("98765"));
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("9876543210123456"));
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber("98765432a"));
        assertThrows(IllegalArgumentException.class, () -> new PhoneNumber(null));
    }

    @Test
    void thePhotoIsAJpegOrAPngUpToFiveMegabytes() {
        assertEquals("buyer-profiles/7/" + PHOTO + ".png", photo("image/png").objectKey(7L));
        assertThrows(IllegalArgumentException.class, () -> photo("application/pdf"));
        assertThrows(IllegalArgumentException.class,
                () -> new IdentityDocumentPhoto(PHOTO, "image/jpeg", IdentityDocumentPhoto.MAX_SIZE_BYTES + 1));
        assertThrows(IllegalArgumentException.class, () -> new IdentityDocumentPhoto(PHOTO, "image/jpeg", 0));
        assertThrows(IllegalArgumentException.class, () -> new IdentityDocumentPhoto(null, "image/jpeg", 10));
    }

    @Test
    void everyPieceOfDataIsRequiredOnTheFirstProfile() {
        var document = new BuyerDocument("DNI", "45678912");
        var phone = new PhoneNumber("987654321");

        assertThrows(IllegalArgumentException.class, () -> BuyerProfile.create(1L, document, "  ", phone, photo()));
        assertThrows(IllegalArgumentException.class,
                () -> BuyerProfile.create(1L, document, "A".repeat(201), phone, photo()));
        assertThrows(IllegalArgumentException.class, () -> BuyerProfile.create(1L, document, "Ana", phone, null));
        assertThrows(IllegalArgumentException.class, () -> BuyerProfile.create(null, document, "Ana", phone, photo()));
    }

    @Test
    void aCorrectionWithoutANewPhotoKeepsTheRegisteredOne() {
        var profile = BuyerProfile.create(1L, new BuyerDocument("DNI", "45678912"), "Ana Quispe",
                new PhoneNumber("987654321"), photo());

        profile.update(new BuyerDocument("RUC", "10456789121"), "Ana Quispe Rojas", new PhoneNumber("912345678"), null);

        assertEquals(new BuyerDocument("RUC", "10456789121"), profile.getDocument());
        assertEquals("Ana Quispe Rojas", profile.getFullName());
        assertEquals("912345678", profile.getPhone().value());
        assertEquals(PHOTO, profile.getIdentityDocument().documentId());

        var newPhoto = new IdentityDocumentPhoto(UUID.randomUUID(), "image/png", 4096);
        profile.update(profile.getDocument(), profile.getFullName(), profile.getPhone(), newPhoto);
        assertEquals(newPhoto, profile.getIdentityDocument());
    }

    private static IdentityDocumentPhoto photo() {
        return photo("image/jpeg");
    }

    private static IdentityDocumentPhoto photo(String contentType) {
        return new IdentityDocumentPhoto(PHOTO, contentType, 2048);
    }
}
