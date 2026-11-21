package hu.kuponrendszer.controller;

import hu.kuponrendszer.dto.OfferForm;
import hu.kuponrendszer.model.Offer;
import hu.kuponrendszer.repository.OfferRepository;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminCouponControllerTest {

    @Mock
    OfferRepository offers;

    AdminCouponController controller;

    @BeforeEach
    void setUp() {
        controller = new AdminCouponController(offers);
    }

    private static Offer existingOffer(long id) {
        Offer offer = new Offer("Régi cím", "Régi leírás", "REGI1", LocalDate.of(2027, 1, 1), "Ruházat", "Régi márka");
        ReflectionTestUtils.setField(offer, "id", id);
        return offer;
    }

    /**
     * Szándékosan szóközös értékekkel: a vezérlőnek trimmelnie kell.
     */
    private static OfferForm paddedForm() {
        OfferForm form = new OfferForm();
        form.setTitle("  Új cím  ");
        form.setDescription(" Új leírás ");
        form.setCode(" UJ20 ");
        form.setBrand(" Új márka ");
        form.setExpiryDate(LocalDate.of(2027, 5, 1));
        form.setCategory("Sport");
        return form;
    }

    private static BindingResult bindingResultFor(OfferForm form) {
        return new BeanPropertyBindingResult(form, "offerForm");
    }

    private static void assertNotFound(ThrowingCallable call) {
        assertThatThrownBy(call).isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode().value()).isEqualTo(404));
    }

    // ----------------------------------------------------------------- Lista

    @Test
    void indexListsAllOffersOrderedByExpiry() {
        List<Offer> all = List.of(existingOffer(1), existingOffer(2));
        when(offers.findAllByOrderByExpiryDateAsc()).thenReturn(all);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.index(model);

        assertThat(view).isEqualTo("admin-offers");
        assertThat(model.get("offers")).isEqualTo(all);
    }

    // ------------------------------------------------------------ Létrehozás

    @Test
    void newPageProvidesEmptyFormInCreateMode() {
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.newPage(model);

        assertThat(view).isEqualTo("coupon-form");
        assertThat(model.get("offerForm")).isInstanceOf(OfferForm.class);
        assertThat(model.get("editing")).isEqualTo(false);
        assertThat(model.get("couponId")).isNull();
    }

    @Test
    void createSavesTrimmedOfferAndRedirects() {
        OfferForm form = paddedForm();

        String view = controller.create(form, bindingResultFor(form), new ExtendedModelMap());

        assertThat(view).isEqualTo("redirect:/admin/coupons?added");
        ArgumentCaptor<Offer> saved = ArgumentCaptor.forClass(Offer.class);
        verify(offers).save(saved.capture());
        assertThat(saved.getValue().getTitle()).isEqualTo("Új cím");
        assertThat(saved.getValue().getDescription()).isEqualTo("Új leírás");
        assertThat(saved.getValue().getCode()).isEqualTo("UJ20");
        assertThat(saved.getValue().getBrand()).isEqualTo("Új márka");
        assertThat(saved.getValue().getExpiryDate()).isEqualTo(LocalDate.of(2027, 5, 1));
        assertThat(saved.getValue().getCategory()).isEqualTo("Sport");
    }

    @Test
    void createWithValidationErrorsReturnsFormAndDoesNotSave() {
        OfferForm form = paddedForm();
        BindingResult errors = bindingResultFor(form);
        errors.rejectValue("title", "NotBlank");
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.create(form, errors, model);

        assertThat(view).isEqualTo("coupon-form");
        assertThat(model.get("editing")).isEqualTo(false);
        assertThat(model.get("couponId")).isNull();
        verify(offers, never()).save(any(Offer.class));
    }

    // ---------------------------------------------------------- Szerkesztés

    @Test
    void editPageIsPrefilledFromTheStoredOffer() {
        Offer offer = existingOffer(5);
        when(offers.findById(5L)).thenReturn(Optional.of(offer));
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.editPage(5L, model);

        assertThat(view).isEqualTo("coupon-form");
        assertThat(model.get("editing")).isEqualTo(true);
        assertThat(model.get("couponId")).isEqualTo(5L);
        OfferForm form = (OfferForm) model.get("offerForm");
        assertThat(form.getTitle()).isEqualTo("Régi cím");
        assertThat(form.getDescription()).isEqualTo("Régi leírás");
        assertThat(form.getCode()).isEqualTo("REGI1");
        assertThat(form.getBrand()).isEqualTo("Régi márka");
        assertThat(form.getCategory()).isEqualTo("Ruházat");
        assertThat(form.getExpiryDate()).isEqualTo(LocalDate.of(2027, 1, 1));
    }

    @Test
    void editPageForUnknownOfferReturns404() {
        when(offers.findById(7L)).thenReturn(Optional.empty());

        assertNotFound(() -> controller.editPage(7L, new ExtendedModelMap()));
    }

    @Test
    void editUpdatesTrimmedValuesAndRedirects() {
        Offer offer = existingOffer(5);
        when(offers.findById(5L)).thenReturn(Optional.of(offer));
        OfferForm form = paddedForm();

        String view = controller.edit(5L, form, bindingResultFor(form), new ExtendedModelMap());

        assertThat(view).isEqualTo("redirect:/admin/coupons?updated");
        assertThat(offer.getTitle()).isEqualTo("Új cím");
        assertThat(offer.getDescription()).isEqualTo("Új leírás");
        assertThat(offer.getCode()).isEqualTo("UJ20");
        assertThat(offer.getBrand()).isEqualTo("Új márka");
        assertThat(offer.getCategory()).isEqualTo("Sport");
        assertThat(offer.getExpiryDate()).isEqualTo(LocalDate.of(2027, 5, 1));
        verify(offers).save(offer);
    }

    @Test
    void editWithValidationErrorsKeepsOfferUntouched() {
        Offer offer = existingOffer(5);
        when(offers.findById(5L)).thenReturn(Optional.of(offer));
        OfferForm form = paddedForm();
        BindingResult errors = bindingResultFor(form);
        errors.rejectValue("code", "NotBlank");
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.edit(5L, form, errors, model);

        assertThat(view).isEqualTo("coupon-form");
        assertThat(model.get("editing")).isEqualTo(true);
        assertThat(model.get("couponId")).isEqualTo(5L);
        assertThat(offer.getTitle()).isEqualTo("Régi cím");
        assertThat(offer.getCode()).isEqualTo("REGI1");
        verify(offers, never()).save(any(Offer.class));
    }

    @Test
    void editUnknownOfferReturns404() {
        when(offers.findById(7L)).thenReturn(Optional.empty());
        OfferForm form = paddedForm();

        assertNotFound(() -> controller.edit(7L, form, bindingResultFor(form), new ExtendedModelMap()));
        verify(offers, never()).save(any(Offer.class));
    }

    // ---------------------------------------------------------------- Törlés

    @Test
    void deleteRemovesOfferAndRedirects() {
        Offer offer = existingOffer(5);
        when(offers.findById(5L)).thenReturn(Optional.of(offer));

        String view = controller.delete(5L);

        assertThat(view).isEqualTo("redirect:/admin/coupons?deleted");
        verify(offers).delete(offer);
    }

    @Test
    void deleteUnknownOfferReturns404() {
        when(offers.findById(7L)).thenReturn(Optional.empty());

        assertNotFound(() -> controller.delete(7L));
        verify(offers, never()).delete(any(Offer.class));
    }
}
