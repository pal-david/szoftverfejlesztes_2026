package hu.kuponrendszer.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A régi (kiosztott kuponokat tároló) Coupon entitás tesztjei.
 */
class CouponTest {

    private static final AppUser OWNER = new AppUser("Teszt", "teszt@kupon.hu", "hash");

    private static Coupon couponExpiringOn(LocalDate expiry) {
        return new Coupon("Kávé", "2+1 akció", "CAFE241", expiry, "Vendéglátás", OWNER);
    }

    @Test
    void constructorStoresAllFields() {
        LocalDate expiry = LocalDate.of(2027, 3, 1);

        Coupon coupon = couponExpiringOn(expiry);

        assertThat(coupon.getTitle()).isEqualTo("Kávé");
        assertThat(coupon.getDescription()).isEqualTo("2+1 akció");
        assertThat(coupon.getCode()).isEqualTo("CAFE241");
        assertThat(coupon.getExpiryDate()).isEqualTo(expiry);
        assertThat(coupon.getCategory()).isEqualTo("Vendéglátás");
        assertThat(coupon.getUser()).isSameAs(OWNER);
        assertThat(coupon.getId()).isNull();
    }

    @Test
    void activeStateFollowsExpiryDate() {
        assertThat(couponExpiringOn(LocalDate.now().plusDays(1)).isActive()).isTrue();
        assertThat(couponExpiringOn(LocalDate.now()).isActive()).isTrue();
        assertThat(couponExpiringOn(LocalDate.now().minusDays(1)).isActive()).isFalse();
    }

    @Test
    void updateReplacesEveryFieldIncludingOwner() {
        Coupon coupon = couponExpiringOn(LocalDate.of(2027, 3, 1));
        AppUser newOwner = new AppUser("Másik", "masik@kupon.hu", "hash2");
        LocalDate newExpiry = LocalDate.of(2028, 1, 1);

        coupon.update("Sport", "Bérlet", "FIT30", newExpiry, "Sport", newOwner);

        assertThat(coupon.getTitle()).isEqualTo("Sport");
        assertThat(coupon.getDescription()).isEqualTo("Bérlet");
        assertThat(coupon.getCode()).isEqualTo("FIT30");
        assertThat(coupon.getExpiryDate()).isEqualTo(newExpiry);
        assertThat(coupon.getCategory()).isEqualTo("Sport");
        assertThat(coupon.getUser()).isSameAs(newOwner);
    }
}
