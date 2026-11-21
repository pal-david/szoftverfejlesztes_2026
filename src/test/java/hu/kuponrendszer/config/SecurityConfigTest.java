package hu.kuponrendszer.config;

import hu.kuponrendszer.model.AppUser;
import hu.kuponrendszer.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SecurityConfigTest {

    @Mock
    UserRepository users;

    SecurityConfig config;

    @BeforeEach
    void setUp() {
        config = new SecurityConfig();
    }

    // ------------------------------------------------------------ PasswordEncoder

    @Test
    void passwordEncoderIsBCrypt() {
        assertThat(config.passwordEncoder()).isInstanceOf(BCryptPasswordEncoder.class);
    }

    @Test
    void encodedPasswordIsHashedAndVerifiable() {
        PasswordEncoder encoder = config.passwordEncoder();

        String hash = encoder.encode("Jelszo1234");

        assertThat(hash).isNotEqualTo("Jelszo1234").startsWith("$2");
        assertThat(encoder.matches("Jelszo1234", hash)).isTrue();
        assertThat(encoder.matches("MasikJelszo", hash)).isFalse();
    }

    @Test
    void samePasswordGetsDifferentSaltEachTime() {
        PasswordEncoder encoder = config.passwordEncoder();

        assertThat(encoder.encode("Jelszo1234")).isNotEqualTo(encoder.encode("Jelszo1234"));
    }

    // ------------------------------------------------------- UserDetailsService

    @Test
    void userDetailsContainUsernameHashAndUserRole() {
        when(users.findByEmail("elek@kupon.hu")).thenReturn(Optional.of(new AppUser("Elek", "elek@kupon.hu", "HASH")));
        UserDetailsService service = config.userDetailsService(users);

        UserDetails details = service.loadUserByUsername("elek@kupon.hu");

        assertThat(details.getUsername()).isEqualTo("elek@kupon.hu");
        assertThat(details.getPassword()).isEqualTo("HASH");
        assertThat(details.getAuthorities()).extracting(a -> a.getAuthority()).containsExactly("ROLE_USER");
    }

    @Test
    void adminGetsAdminAuthority() {
        when(users.findByEmail("admin@kupon.hu"))
                .thenReturn(Optional.of(new AppUser("Admin", "admin@kupon.hu", "HASH", "ADMIN")));
        UserDetailsService service = config.userDetailsService(users);

        UserDetails details = service.loadUserByUsername("admin@kupon.hu");

        assertThat(details.getAuthorities()).extracting(a -> a.getAuthority()).containsExactly("ROLE_ADMIN");
    }

    @Test
    void lookupIsCaseInsensitiveAndIgnoresSurroundingWhitespace() {
        when(users.findByEmail("elek@kupon.hu")).thenReturn(Optional.of(new AppUser("Elek", "elek@kupon.hu", "HASH")));
        UserDetailsService service = config.userDetailsService(users);

        UserDetails details = service.loadUserByUsername("  ELEK@Kupon.HU ");

        assertThat(details.getUsername()).isEqualTo("elek@kupon.hu");
        verify(users).findByEmail("elek@kupon.hu");
    }

    @Test
    void unknownUserThrowsUsernameNotFound() {
        when(users.findByEmail("nincs@kupon.hu")).thenReturn(Optional.empty());
        UserDetailsService service = config.userDetailsService(users);

        assertThatThrownBy(() -> service.loadUserByUsername("nincs@kupon.hu"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Ismeretlen felhasználó");
    }
}
