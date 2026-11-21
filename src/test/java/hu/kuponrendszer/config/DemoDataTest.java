package hu.kuponrendszer.config;

import hu.kuponrendszer.model.AppUser;
import hu.kuponrendszer.model.Coupon;
import hu.kuponrendszer.model.Offer;
import hu.kuponrendszer.repository.CouponRepository;
import hu.kuponrendszer.repository.OfferRepository;
import hu.kuponrendszer.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DemoDataTest {

    @Mock
    UserRepository users;
    @Mock
    OfferRepository offers;
    @Mock
    CouponRepository oldCoupons;
    @Mock
    PasswordEncoder encoder;

    CommandLineRunner runner;

    @BeforeEach
    void setUp() {
        runner = new DemoData().seed(users, offers, oldCoupons, encoder);
    }

    private List<Offer> savedOffers(int expectedCount) {
        ArgumentCaptor<Offer> captor = ArgumentCaptor.forClass(Offer.class);
        verify(offers, times(expectedCount)).save(captor.capture());
        return captor.getAllValues();
    }

    // -------------------------------------------------------------- Demó fiókok

    @Test
    void createsDemoUserAndAdminWhenMissing() throws Exception {
        when(encoder.encode("Demo1234!")).thenReturn("DEMO_HASH");
        when(encoder.encode("Admin1234!")).thenReturn("ADMIN_HASH");
        when(offers.count()).thenReturn(1L); // az ajánlatokkal itt nem foglalkozunk

        runner.run();

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(users, times(2)).save(captor.capture());
        AppUser demo = captor.getAllValues().get(0);
        AppUser admin = captor.getAllValues().get(1);

        assertThat(demo.getEmail()).isEqualTo("demo@kupon.hu");
        assertThat(demo.getPasswordHash()).isEqualTo("DEMO_HASH");
        assertThat(demo.getRole()).isEqualTo("USER");

        assertThat(admin.getEmail()).isEqualTo("admin@kupon.hu");
        assertThat(admin.getPasswordHash()).isEqualTo("ADMIN_HASH");
        assertThat(admin.getRole()).isEqualTo("ADMIN");
    }

    @Test
    void doesNotRecreateOrReencodeExistingUsers() throws Exception {
        when(users.findByEmail("demo@kupon.hu")).thenReturn(Optional.of(new AppUser("Teszt", "demo@kupon.hu", "x")));
        when(users.findByEmail("admin@kupon.hu"))
                .thenReturn(Optional.of(new AppUser("Admin", "admin@kupon.hu", "x", "ADMIN")));
        when(offers.count()).thenReturn(1L);

        runner.run();

        verify(users, never()).save(any(AppUser.class));
        verifyNoInteractions(encoder);
    }

    // ------------------------------------------------------------------ Ajánlatok

    @Test
    void seedsSixDefaultOffersWhenCatalogueAndOldCouponsAreEmpty() throws Exception {
        runner.run();

        List<Offer> saved = savedOffers(6);
        assertThat(saved).extracting(Offer::getCode)
                .containsExactly("TAVASZ20", "BONUSZFREE", "TECH15", "CAFE241", "BOOK25", "FIT30");
        assertThat(saved).allSatisfy(offer -> {
            assertThat(offer.getTitle()).isNotBlank();
            assertThat(offer.getDescription()).isNotBlank();
            assertThat(offer.getCategory()).isNotBlank();
            assertThat(offer.getBrand()).isNotBlank();
            assertThat(offer.getExpiryDate()).isNotNull();
        });
        verify(oldCoupons, never()).findAll();
    }

    @Test
    void doesNotTouchOffersOrOldCouponsWhenCatalogueAlreadyHasData() throws Exception {
        when(offers.count()).thenReturn(3L);

        runner.run();

        verify(offers, never()).save(any(Offer.class));
        verifyNoInteractions(oldCoupons);
    }

    @Test
    void migratesOldCouponsIntoOffersDeduplicatedByCode() throws Exception {
        AppUser owner = new AppUser("Teszt", "teszt@kupon.hu", "hash");
        LocalDate expiry = LocalDate.of(2027, 2, 1);
        Coupon first = new Coupon("Első", "Első leírás", "KOD-A", expiry, "Sport", owner);
        Coupon duplicate = new Coupon("Duplikált", "Más leírás", "KOD-A", expiry.plusDays(5), "Egyéb", owner);
        Coupon other = new Coupon("Második", "Második leírás", "KOD-B", expiry, "Tanulás", owner);
        when(oldCoupons.count()).thenReturn(3L);
        when(oldCoupons.findAll()).thenReturn(List.of(first, duplicate, other));

        runner.run();

        List<Offer> saved = savedOffers(2);
        assertThat(saved).extracting(Offer::getCode).containsExactly("KOD-A", "KOD-B");
        // Azonos kód esetén az első kupon adatai maradnak meg.
        assertThat(saved.get(0).getTitle()).isEqualTo("Első");
        assertThat(saved.get(0).getDescription()).isEqualTo("Első leírás");
        assertThat(saved.get(0).getExpiryDate()).isEqualTo(expiry);
        // A régi kuponnak nincs márkája, ezért a kategória kerül a márka helyére.
        assertThat(saved.get(0).getBrand()).isEqualTo("Sport");
        assertThat(saved.get(1).getBrand()).isEqualTo("Tanulás");
    }
}
