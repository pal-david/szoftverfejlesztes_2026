package hu.kuponrendszer.controller;

import hu.kuponrendszer.model.Activation;
import hu.kuponrendszer.model.AppUser;
import hu.kuponrendszer.model.Offer;
import hu.kuponrendszer.repository.ActivationRepository;
import hu.kuponrendszer.repository.OfferRepository;
import hu.kuponrendszer.repository.UserRepository;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CouponControllerTest {

    private static final String EMAIL = "demo@kupon.hu";

    @Mock
    UserRepository users;
    @Mock
    OfferRepository offers;
    @Mock
    ActivationRepository activations;

    CouponController controller;
    final Authentication auth = new UsernamePasswordAuthenticationToken(EMAIL, "x");

    @BeforeEach
    void setUp() {
        controller = new CouponController(users, offers, activations);
    }

    private static AppUser user() {
        AppUser user = new AppUser("Teszt Elek", EMAIL, "hash");
        ReflectionTestUtils.setField(user, "id", 1L);
        return user;
    }

    private static Offer offer(long id, LocalDate expiry) {
        Offer offer = new Offer("Ajánlat " + id, "Leírás", "KOD" + id, expiry, "Sport", "Márka");
        ReflectionTestUtils.setField(offer, "id", id);
        return offer;
    }

    private static void assertStatus(ThrowingCallable call, int expectedStatus) {
        assertThatThrownBy(call).isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode().value()).isEqualTo(expectedStatus));
    }

    // ---------------------------------------------------------------- GET /coupons

    @Test
    void availableShowsActiveOffersAndMarksAlreadyActivatedOnes() {
        AppUser user = user();
        Offer taken = offer(10, LocalDate.now().plusDays(5));
        Offer free = offer(11, LocalDate.now().plusDays(9));
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(activations.findByUserIdOrderByActivatedAtDesc(1L)).thenReturn(List.of(new Activation(user, taken)));
        when(offers.findByExpiryDateGreaterThanEqualOrderByExpiryDateAsc(any(LocalDate.class)))
                .thenReturn(List.of(taken, free));
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.available(auth, model);

        assertThat(view).isEqualTo("offers");
        assertThat(model.get("name")).isEqualTo("Teszt Elek");
        assertThat(model.get("offers")).isEqualTo(List.of(taken, free));
        assertThat(model.get("takenIds")).isEqualTo(Set.of(10L));
        assertThat(model.get("activatedCount")).isEqualTo(1);
        assertThat(model.get("selectedTab")).isEqualTo("available");
    }

    @Test
    void availableWithoutActivationsHasEmptyTakenSet() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(activations.findByUserIdOrderByActivatedAtDesc(1L)).thenReturn(List.of());
        when(offers.findByExpiryDateGreaterThanEqualOrderByExpiryDateAsc(any(LocalDate.class))).thenReturn(List.of());
        ExtendedModelMap model = new ExtendedModelMap();

        controller.available(auth, model);

        assertThat(model.get("takenIds")).isEqualTo(Set.of());
        assertThat(model.get("activatedCount")).isEqualTo(0);
        assertThat(model.get("offers")).isEqualTo(List.of());
    }

    @Test
    void availableAsksOnlyForOffersNotExpiredBeforeToday() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(activations.findByUserIdOrderByActivatedAtDesc(1L)).thenReturn(List.of());
        when(offers.findByExpiryDateGreaterThanEqualOrderByExpiryDateAsc(any(LocalDate.class))).thenReturn(List.of());
        LocalDate before = LocalDate.now();

        controller.available(auth, new ExtendedModelMap());

        ArgumentCaptor<LocalDate> date = ArgumentCaptor.forClass(LocalDate.class);
        verify(offers).findByExpiryDateGreaterThanEqualOrderByExpiryDateAsc(date.capture());
        assertThat(date.getValue()).isBetween(before, LocalDate.now());
    }

    @Test
    void availableRejectsUnknownPrincipalWith401() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertStatus(() -> controller.available(auth, new ExtendedModelMap()), 401);
        verifyNoInteractions(offers, activations);
    }

    // ------------------------------------------------------ GET /coupons/activated

    @Test
    void activatedShowsOnlyTheUsersOwnActivations() {
        AppUser user = user();
        Activation activation = new Activation(user, offer(10, LocalDate.now().plusDays(3)));
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(activations.findByUserIdOrderByActivatedAtDesc(1L)).thenReturn(List.of(activation));
        when(activations.countByUserId(1L)).thenReturn(1L);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.activated(auth, model);

        assertThat(view).isEqualTo("offers");
        assertThat(model.get("name")).isEqualTo("Teszt Elek");
        assertThat(model.get("activations")).isEqualTo(List.of(activation));
        assertThat(model.get("activatedCount")).isEqualTo(1L);
        assertThat(model.get("selectedTab")).isEqualTo("activated");
    }

    @Test
    void activatedRejectsUnknownPrincipalWith401() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertStatus(() -> controller.activated(auth, new ExtendedModelMap()), 401);
        verifyNoInteractions(activations);
    }

    // ------------------------------------------------ POST /coupons/{id}/activate

    @Test
    void activateCreatesActivationAndRedirectsToActivatedTab() {
        AppUser user = user();
        Offer offer = offer(10, LocalDate.now().plusDays(5));
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(offers.findById(10L)).thenReturn(Optional.of(offer));
        when(activations.existsByUserIdAndOfferId(1L, 10L)).thenReturn(false);

        String view = controller.activate(10L, auth);

        assertThat(view).isEqualTo("redirect:/coupons/activated?success");
        ArgumentCaptor<Activation> saved = ArgumentCaptor.forClass(Activation.class);
        verify(activations).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getUser()).isSameAs(user);
        assertThat(saved.getValue().getOffer()).isSameAs(offer);
    }

    @Test
    void activateOfferExpiringTodayIsAllowed() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(offers.findById(10L)).thenReturn(Optional.of(offer(10, LocalDate.now())));
        when(activations.existsByUserIdAndOfferId(1L, 10L)).thenReturn(false);

        String view = controller.activate(10L, auth);

        assertThat(view).isEqualTo("redirect:/coupons/activated?success");
        verify(activations).saveAndFlush(any(Activation.class));
    }

    @Test
    void activateTwiceDoesNotCreateSecondActivation() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(offers.findById(10L)).thenReturn(Optional.of(offer(10, LocalDate.now().plusDays(5))));
        when(activations.existsByUserIdAndOfferId(1L, 10L)).thenReturn(true);

        String view = controller.activate(10L, auth);

        assertThat(view).isEqualTo("redirect:/coupons/activated?success");
        verify(activations, never()).saveAndFlush(any(Activation.class));
    }

    @Test
    void concurrentDuplicateClickIsSwallowedAndStillRedirects() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(offers.findById(10L)).thenReturn(Optional.of(offer(10, LocalDate.now().plusDays(5))));
        when(activations.existsByUserIdAndOfferId(1L, 10L)).thenReturn(false);
        when(activations.saveAndFlush(any(Activation.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        String view = controller.activate(10L, auth);

        assertThat(view).isEqualTo("redirect:/coupons/activated?success");
    }

    @Test
    void activateExpiredOfferIsRejectedWith400() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(offers.findById(10L)).thenReturn(Optional.of(offer(10, LocalDate.now().minusDays(1))));

        assertThatThrownBy(() -> controller.activate(10L, auth))
                .isInstanceOfSatisfying(ResponseStatusException.class, e -> {
                    assertThat(e.getStatusCode().value()).isEqualTo(400);
                    assertThat(e.getReason()).isEqualTo("A kupon lejárt.");
                });
        verify(activations, never()).saveAndFlush(any(Activation.class));
    }

    @Test
    void activateUnknownOfferReturns404() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user()));
        when(offers.findById(99L)).thenReturn(Optional.empty());

        assertStatus(() -> controller.activate(99L, auth), 404);
        verifyNoInteractions(activations);
    }

    @Test
    void activateRejectsUnknownPrincipalWith401BeforeTouchingOffers() {
        when(users.findByEmail(EMAIL)).thenReturn(Optional.empty());

        assertStatus(() -> controller.activate(10L, auth), 401);
        verifyNoInteractions(offers, activations);
    }
}
