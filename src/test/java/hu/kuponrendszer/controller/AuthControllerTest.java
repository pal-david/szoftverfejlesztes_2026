package hu.kuponrendszer.controller;

import hu.kuponrendszer.dto.RegisterForm;
import hu.kuponrendszer.model.AppUser;
import hu.kuponrendszer.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    UserRepository users;
    @Mock
    PasswordEncoder encoder;

    AuthController controller;

    @BeforeEach
    void setUp() {
        controller = new AuthController(users, encoder);
    }

    private static RegisterForm form(String name, String email, String password) {
        RegisterForm form = new RegisterForm();
        form.setName(name);
        form.setEmail(email);
        form.setPassword(password);
        return form;
    }

    private static BindingResult bindingResultFor(RegisterForm form) {
        return new BeanPropertyBindingResult(form, "registerForm");
    }

    @Test
    void homeRedirectsToCouponCatalogue() {
        assertThat(controller.home()).isEqualTo("redirect:/coupons");
    }

    @Test
    void loginReturnsLoginView() {
        assertThat(controller.login()).isEqualTo("login");
    }

    @Test
    void registerPageProvidesEmptyForm() {
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.registerPage(model);

        assertThat(view).isEqualTo("register");
        assertThat(model.get("registerForm")).isInstanceOf(RegisterForm.class);
    }

    @Test
    void successfulRegistrationSavesNormalizedUserWithEncodedPassword() {
        RegisterForm form = form("  Teszt Elek  ", "  Elek@Kupon.HU ", "Jelszo1234");
        when(encoder.encode("Jelszo1234")).thenReturn("ENCODED");

        String view = controller.register(form, bindingResultFor(form));

        assertThat(view).isEqualTo("redirect:/login?registered");
        ArgumentCaptor<AppUser> saved = ArgumentCaptor.forClass(AppUser.class);
        verify(users).save(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("Teszt Elek");
        assertThat(saved.getValue().getEmail()).isEqualTo("elek@kupon.hu");
        assertThat(saved.getValue().getPasswordHash()).isEqualTo("ENCODED");
        assertThat(saved.getValue().getRole()).isEqualTo("USER");
    }

    @Test
    void duplicateEmailChecksTheNormalizedAddress() {
        RegisterForm form = form("Teszt", "  ELEK@kupon.hu ", "Jelszo1234");

        controller.register(form, bindingResultFor(form));

        verify(users).existsByEmail("elek@kupon.hu");
    }

    @Test
    void duplicateEmailIsRejectedWithFieldError() {
        RegisterForm form = form("Teszt", "Elek@Kupon.hu", "Jelszo1234");
        BindingResult errors = bindingResultFor(form);
        when(users.existsByEmail("elek@kupon.hu")).thenReturn(true);

        String view = controller.register(form, errors);

        assertThat(view).isEqualTo("register");
        assertThat(errors.hasFieldErrors("email")).isTrue();
        assertThat(errors.getFieldError("email").getCode()).isEqualTo("duplicate");
        assertThat(errors.getFieldError("email").getDefaultMessage())
                .isEqualTo("Ezzel az e-mail-címmel már van fiók.");
        verify(users, never()).save(any(AppUser.class));
        verifyNoInteractions(encoder);
    }

    @Test
    void existingValidationErrorsPreventSaving() {
        RegisterForm form = form("A", "elek@kupon.hu", "rovid");
        BindingResult errors = bindingResultFor(form);
        errors.rejectValue("name", "Size");
        errors.rejectValue("password", "Size");

        String view = controller.register(form, errors);

        assertThat(view).isEqualTo("register");
        verify(users, never()).save(any(AppUser.class));
        verifyNoInteractions(encoder);
    }

    @Test
    void missingEmailDoesNotCauseNullPointer() {
        RegisterForm form = form("Teszt", null, "Jelszo1234");
        BindingResult errors = bindingResultFor(form);
        errors.rejectValue("email", "NotBlank");

        String view = controller.register(form, errors);

        assertThat(view).isEqualTo("register");
        verify(users, never()).save(any(AppUser.class));
    }
}
