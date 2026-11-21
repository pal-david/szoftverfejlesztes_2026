package hu.kuponrendszer.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ActivationTest {

    private final AppUser user = new AppUser("Teszt", "teszt@kupon.hu", "hash");
    private final Offer offer = new Offer("Cím", "Leírás", "KOD", LocalDate.now().plusDays(5), "Sport", "FitClub");

    @Test
    void constructorLinksUserAndOffer() {
        Activation activation = new Activation(user, offer);

        assertThat(activation.getUser()).isSameAs(user);
        assertThat(activation.getOffer()).isSameAs(offer);
        assertThat(activation.getId()).isNull();
    }

    @Test
    void constructorStampsTheCurrentTime() {
        LocalDateTime before = LocalDateTime.now();

        Activation activation = new Activation(user, offer);

        LocalDateTime after = LocalDateTime.now();
        assertThat(activation.getActivatedAt()).isBetween(before, after);
    }

    @Test
    void defaultConstructorLeavesEverythingEmpty() {
        Activation activation = new Activation();

        assertThat(activation.getUser()).isNull();
        assertThat(activation.getOffer()).isNull();
        assertThat(activation.getActivatedAt()).isNull();
    }
}
