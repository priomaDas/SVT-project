import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class BillingBlackBoxTest {

    // EP: room type + BVA: nights 1, 2, 6, 7, 8, 29, 30
    @ParameterizedTest
    @CsvSource({
            "STANDARD,1,false,2000",
            "STANDARD,2,false,4000",
            "STANDARD,6,false,12000",
            "STANDARD,7,false,12600",
            "STANDARD,8,false,14400",
            "DELUXE,1,true,3325",
            "SUITE,2,false,12000",
            "SUITE,29,false,156600",
            "SUITE,30,true,153000"
    })
    void billValues(String type, int nights, boolean member, double expected) {
        assertEquals(expected, HotelBilling.calculateBill(type, nights, member), 0.01);
    }

    // Invalid nights: BVA (0, 31)
    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 31, 100})
    void invalidNights(int n) {
        assertThrows(IllegalArgumentException.class,
                () -> HotelBilling.calculateBill("STANDARD", n, false));
    }

    // Invalid room type
    @ParameterizedTest
    @ValueSource(strings = {"PENTHOUSE", "standard", ""})
    void invalidType(String t) {
        assertThrows(IllegalArgumentException.class,
                () -> HotelBilling.calculateBill(t, 3, false));
    }

    @Test void nullType() {
        assertThrows(IllegalArgumentException.class,
                () -> HotelBilling.calculateBill(null, 3, false));
    }

    // Decision Table: (nights>=7) x (member)
    @Test void rule1_noDiscount()   { assertEquals(12000, HotelBilling.calculateBill("STANDARD", 6, false), 0.01); }
    @Test void rule2_memberOnly()   { assertEquals(11400, HotelBilling.calculateBill("STANDARD", 6, true), 0.01); }
    @Test void rule3_longStayOnly() { assertEquals(12600, HotelBilling.calculateBill("STANDARD", 7, false), 0.01); }
    @Test void rule4_both()         { assertEquals(11900, HotelBilling.calculateBill("STANDARD", 7, true), 0.01); }

    // Refund: BVA around 24 and 48
    @ParameterizedTest
    @CsvSource({
            "10000,72,10000",
            "10000,48,10000",
            "10000,47,5000",
            "10000,24,5000",
            "10000,23,0",
            "10000,0,0"
    })
    void refundValues(double paid, long hours, double expected) {
        assertEquals(expected, HotelBilling.calculateRefund(paid, hours), 0.01);
    }

    @Test void refundNegativeHours() {
        assertThrows(IllegalArgumentException.class, () -> HotelBilling.calculateRefund(1000, -1));
    }
    @Test void refundNegativeAmount() {
        assertThrows(IllegalArgumentException.class, () -> HotelBilling.calculateRefund(-1, 10));
    }
}