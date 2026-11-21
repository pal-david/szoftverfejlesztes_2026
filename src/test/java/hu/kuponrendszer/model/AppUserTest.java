package hu.kuponrendszer.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class AppUserTest {

    @Test
    void threeArgumentConstructorCreatesNormalUser() {
        AppUser user = new AppUser("Teszt Elek", "elek@kupon.hu", "hash");

        assertThat(user.getName()).isEqualTo("Teszt Elek");
        assertThat(user.getEmail()).isEqualTo("elek@kupon.hu");
        assertThat(user.getPasswordHash()).isEqualTo("hash");
        assertThat(user.getRole()).isEqualTo("USER");
        assertThat(user.getId()).isNull();
    }

    @Test
    void defaultConstructorStillDefaultsToUserRole() {
        assertThat(new AppUser().getRole()).isEqualTo("USER");
    }

    @Test
    void adminRoleIsKept() {
        assertThat(new AppUser("Admin", "admin@kupon.hu", "hash", "ADMIN").getRole()).isEqualTo("ADMIN");
    }

    @Test
    void explicitUserRoleIsKept() {
        assertThat(new AppUser("Teszt", "t@kupon.hu", "hash", "USER").getRole()).isEqualTo("USER");
    }

    @Test
    void legacyUserWithNullRoleIsTreatedAsUser() {
        assertThat(new AppUser("Régi", "regi@kupon.hu", "hash", null).getRole()).isEqualTo("USER");
    }

    /**
     * Ismeretlen vagy félreírt szerepkör sosem adhat admin jogot.
     */
    @ParameterizedTest
    @ValueSource(strings = {"SUPERUSER", "admin", "Admin", "ROLE_ADMIN", " ADMIN", "", "MODERATOR"})
    void anythingOtherThanExactAdminFallsBackToUser(String role) {
        assertThat(new AppUser("X", "x@kupon.hu", "hash", role).getRole()).isEqualTo("USER");
    }
}
