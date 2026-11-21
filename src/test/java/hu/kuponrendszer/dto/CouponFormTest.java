package hu.kuponrendszer.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A régi, felhasználóhoz rendelt kupon űrlapjának tesztjei.
 */
class CouponFormTest {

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

    private static CouponForm validForm() {
        CouponForm form = new CouponForm();
        form.setTitle("Kávé");
        form.setDescription("2+1 akció");
        form.setCode("CAFE241");
        form.setExpiryDate(LocalDate.now().plusDays(10));
        form.setCategory("Vendéglátás");
        form.setUserId(1L);
        return form;
    }

    private static Set<String> invalidFields(CouponForm form) {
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
        assertThat(new CouponForm().getCategory()).isEqualTo("Egyéb");
    }

    @Test
    void emptyFormReportsEveryRequiredField() {
        assertThat(invalidFields(new CouponForm()))
                .containsExactlyInAnyOrder("title", "description", "code", "expiryDate", "userId");
    }

    @Test
    void missingUserHasCustomMessage() {
        CouponForm form = validForm();
        form.setUserId(null);

        Set<ConstraintViolation<CouponForm>> violations = validator.validate(form);

        assertThat(violations).singleElement()
                .satisfies(v -> assertThat(v.getMessage()).isEqualTo("Válassz felhasználót a kuponhoz."));
    }

    @Test
    void lengthLimitsAreEnforced() {
        CouponForm form = validForm();
        form.setTitle("a".repeat(91));
        form.setDescription("a".repeat(161));
        form.setCode("a".repeat(51));
        form.setCategory("a".repeat(41));

        assertThat(invalidFields(form)).containsExactlyInAnyOrder("title", "description", "code", "category");
    }

    @Test
    void gettersReturnWhatSettersStored() {
        CouponForm form = validForm();
        assertThat(form.getTitle()).isEqualTo("Kávé");
        assertThat(form.getDescription()).isEqualTo("2+1 akció");
        assertThat(form.getCode()).isEqualTo("CAFE241");
        assertThat(form.getCategory()).isEqualTo("Vendéglátás");
        assertThat(form.getUserId()).isEqualTo(1L);
        assertThat(form.getExpiryDate()).isEqualTo(LocalDate.now().plusDays(10));
    }
}
