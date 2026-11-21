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

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class RegisterFormTest {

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

    private static RegisterForm validForm() {
        RegisterForm form = new RegisterForm();
        form.setName("Teszt Elek");
        form.setEmail("elek@kupon.hu");
        form.setPassword("Jelszo1234");
        return form;
    }

    private static Set<String> invalidFields(RegisterForm form) {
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
    void emptyFormReportsEveryField() {
        assertThat(invalidFields(new RegisterForm())).containsExactlyInAnyOrder("name", "email", "password");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void blankNameIsRejected(String value) {
        RegisterForm form = validForm();
        form.setName(value);
        assertThat(invalidFields(form)).contains("name");
    }

    @Test
    void nameMustBeBetween2And80Characters() {
        RegisterForm form = validForm();

        form.setName("A");
        assertThat(invalidFields(form)).containsExactly("name");

        form.setName("Ab");
        assertThat(invalidFields(form)).isEmpty();

        form.setName("a".repeat(80));
        assertThat(invalidFields(form)).isEmpty();

        form.setName("a".repeat(81));
        assertThat(invalidFields(form)).containsExactly("name");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "nem-email", "@kupon.hu", "elek@", "elek kupon.hu"})
    void invalidEmailIsRejected(String value) {
        RegisterForm form = validForm();
        form.setEmail(value);
        assertThat(invalidFields(form)).contains("email");
    }

    @ParameterizedTest
    @ValueSource(strings = {"elek@kupon.hu", "elek.teszt@egyetem.hu", "elek+kupon@example.com"})
    void wellFormedEmailIsAccepted(String value) {
        RegisterForm form = validForm();
        form.setEmail(value);
        assertThat(invalidFields(form)).isEmpty();
    }

    @Test
    void tooLongEmailIsRejected() {
        RegisterForm form = validForm();
        form.setEmail("a".repeat(152) + "@kupon.hu"); // 161 karakter
        assertThat(invalidFields(form)).contains("email");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "        "})
    void blankPasswordIsRejected(String value) {
        RegisterForm form = validForm();
        form.setPassword(value);
        assertThat(invalidFields(form)).contains("password");
    }

    @Test
    void passwordMustBeBetween8And100Characters() {
        RegisterForm form = validForm();

        form.setPassword("1234567");
        assertThat(invalidFields(form)).containsExactly("password");

        form.setPassword("12345678");
        assertThat(invalidFields(form)).isEmpty();

        form.setPassword("p".repeat(100));
        assertThat(invalidFields(form)).isEmpty();

        form.setPassword("p".repeat(101));
        assertThat(invalidFields(form)).containsExactly("password");
    }

    @Test
    void gettersReturnWhatSettersStored() {
        RegisterForm form = validForm();
        assertThat(form.getName()).isEqualTo("Teszt Elek");
        assertThat(form.getEmail()).isEqualTo("elek@kupon.hu");
        assertThat(form.getPassword()).isEqualTo("Jelszo1234");
    }
}
