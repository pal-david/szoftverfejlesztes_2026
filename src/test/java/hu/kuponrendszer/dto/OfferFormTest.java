package hu.kuponrendszer.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class OfferFormTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void startValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void stopValidator() {
        factory.close();
    }

    private static OfferForm validForm() {
        OfferForm form = new OfferForm();
        form.setTitle("20% kedvezmény");
        form.setDescription("Tavaszi ruhavásár");
        form.setCode("TAVASZ20");
        form.setBrand("Urban Wear");
        form.setExpiryDate(LocalDate.now().plusDays(30));
        form.setCategory("Ruházat");
        return form;
    }

    private static Set<String> invalidFields(OfferForm form) {
        return validator.validate(form).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }

    @Test
    void validFormHasNoViolations() {
        assertThat(validator.validate(validForm())).isEmpty();
    }

    @Test
    void categoryDefaultsToEgyeb() {
        assertThat(new OfferForm().getCategory()).isEqualTo("Egyéb");
    }

    @Test
    void emptyFormReportsEveryRequiredField() {
        assertThat(invalidFields(new OfferForm()))
                .containsExactlyInAnyOrder("title", "description", "code", "brand", "expiryDate");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t"})
    void blankTitleIsRejected(String value) {
        OfferForm form = validForm();
        form.setTitle(value);
        assertThat(invalidFields(form)).containsExactly("title");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void blankDescriptionCodeBrandAndCategoryAreRejected(String value) {
        OfferForm form = validForm();
        form.setDescription(value);
        form.setCode(value);
        form.setBrand(value);
        form.setCategory(value);
        assertThat(invalidFields(form)).containsExactlyInAnyOrder("description", "code", "brand", "category");
    }

    @Test
    void missingExpiryDateIsRejected() {
        OfferForm form = validForm();
        form.setExpiryDate(null);
        assertThat(invalidFields(form)).containsExactly("expiryDate");
    }

    @Test
    void titleLengthLimitIs90() {
        OfferForm form = validForm();
        form.setTitle("a".repeat(90));
        assertThat(invalidFields(form)).isEmpty();
        form.setTitle("a".repeat(91));
        assertThat(invalidFields(form)).containsExactly("title");
    }

    @Test
    void descriptionLengthLimitIs160() {
        OfferForm form = validForm();
        form.setDescription("a".repeat(160));
        assertThat(invalidFields(form)).isEmpty();
        form.setDescription("a".repeat(161));
        assertThat(invalidFields(form)).containsExactly("description");
    }

    @Test
    void codeLengthLimitIs50() {
        OfferForm form = validForm();
        form.setCode("A".repeat(50));
        assertThat(invalidFields(form)).isEmpty();
        form.setCode("A".repeat(51));
        assertThat(invalidFields(form)).containsExactly("code");
    }

    @Test
    void brandLengthLimitIs80() {
        OfferForm form = validForm();
        form.setBrand("B".repeat(80));
        assertThat(invalidFields(form)).isEmpty();
        form.setBrand("B".repeat(81));
        assertThat(invalidFields(form)).containsExactly("brand");
    }

    @Test
    void categoryLengthLimitIs40() {
        OfferForm form = validForm();
        form.setCategory("C".repeat(40));
        assertThat(invalidFields(form)).isEmpty();
        form.setCategory("C".repeat(41));
        assertThat(invalidFields(form)).containsExactly("category");
    }

    @Test
    void gettersReturnWhatSettersStored() {
        OfferForm form = validForm();
        assertThat(form.getTitle()).isEqualTo("20% kedvezmény");
        assertThat(form.getDescription()).isEqualTo("Tavaszi ruhavásár");
        assertThat(form.getCode()).isEqualTo("TAVASZ20");
        assertThat(form.getBrand()).isEqualTo("Urban Wear");
        assertThat(form.getCategory()).isEqualTo("Ruházat");
        assertThat(form.getExpiryDate()).isEqualTo(LocalDate.now().plusDays(30));
    }
}
