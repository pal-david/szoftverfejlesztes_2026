package hu.kuponrendszer.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class OfferTest {

    private static Offer offerExpiringOn(LocalDate expiry) {
        return new Offer("20% kedvezmény", "Tavaszi ruhavásár", "TAVASZ20", expiry, "Ruházat", "Urban Wear");
    }

    @Test
    void constructorStoresAllFields() {
        LocalDate expiry = LocalDate.of(2027, 1, 1);

        Offer offer = offerExpiringOn(expiry);

        assertThat(offer.getTitle()).isEqualTo("20% kedvezmény");
        assertThat(offer.getDescription()).isEqualTo("Tavaszi ruhavásár");
        assertThat(offer.getCode()).isEqualTo("TAVASZ20");
        assertThat(offer.getExpiryDate()).isEqualTo(expiry);
        assertThat(offer.getCategory()).isEqualTo("Ruházat");
        assertThat(offer.getBrand()).isEqualTo("Urban Wear");
    }

    @Test
    void newOfferHasNoIdUntilPersisted() {
        assertThat(offerExpiringOn(LocalDate.now().plusDays(1)).getId()).isNull();
    }

    @Test
    void offerExpiringInTheFutureIsActive() {
        assertThat(offerExpiringOn(LocalDate.now().plusDays(1)).isActive()).isTrue();
    }

    @Test
    void offerExpiringTodayIsStillActive() {
        assertThat(offerExpiringOn(LocalDate.now()).isActive()).isTrue();
    }

    @Test
    void offerExpiredYesterdayIsNotActive() {
        assertThat(offerExpiringOn(LocalDate.now().minusDays(1)).isActive()).isFalse();
    }

    @Test
    void updateReplacesEveryField() {
        Offer offer = offerExpiringOn(LocalDate.of(2027, 1, 1));
        LocalDate newExpiry = LocalDate.of(2028, 6, 30);

        offer.update("Ingyenes szállítás", "Diák akció", "FREE", newExpiry, "Szállítás", "BookLab");

        assertThat(offer.getTitle()).isEqualTo("Ingyenes szállítás");
        assertThat(offer.getDescription()).isEqualTo("Diák akció");
        assertThat(offer.getCode()).isEqualTo("FREE");
        assertThat(offer.getExpiryDate()).isEqualTo(newExpiry);
        assertThat(offer.getCategory()).isEqualTo("Szállítás");
        assertThat(offer.getBrand()).isEqualTo("BookLab");
    }

    @Test
    void updateCanReviveAnExpiredOffer() {
        Offer offer = offerExpiringOn(LocalDate.now().minusDays(10));
        assertThat(offer.isActive()).isFalse();

        offer.update(offer.getTitle(), offer.getDescription(), offer.getCode(),
                LocalDate.now().plusDays(10), offer.getCategory(), offer.getBrand());

        assertThat(offer.isActive()).isTrue();
    }
}
