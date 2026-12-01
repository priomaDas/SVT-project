import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class WhiteBoxTest {

    static final LocalDate TODAY = LocalDate.of(2026, 11, 30);
    static final String PHONE = "01712345678";
    HotelService service;

    @BeforeEach
    void setUp() {
        service = new HotelService();
        service.addRoom(new Room(101, "STANDARD"));
        service.addRoom(new Room(102, "DELUXE"));
    }

    // ===== calculateBill : 7 independent paths =====
    @Test void bill_path1_invalidNights() {
        assertThrows(IllegalArgumentException.class, () -> HotelBilling.calculateBill("STANDARD", 0, false));
    }
    @Test void bill_path2_standard_noDiscount() {
        assertEquals(2000, HotelBilling.calculateBill("STANDARD", 1, false), 0.01);
    }
    @Test void bill_path3_deluxe() {
        assertEquals(3500, HotelBilling.calculateBill("DELUXE", 1, false), 0.01);
    }
    @Test void bill_path4_suite() {
        assertEquals(6000, HotelBilling.calculateBill("SUITE", 1, false), 0.01);
    }
    @Test void bill_path5_invalidType() {
        assertThrows(IllegalArgumentException.class, () -> HotelBilling.calculateBill("XYZ", 1, false));
    }
    @Test void bill_path6_longStayDiscount() {
        assertEquals(12600, HotelBilling.calculateBill("STANDARD", 7, false), 0.01);
    }
    @Test void bill_path7_memberDiscount() {
        assertEquals(1900, HotelBilling.calculateBill("STANDARD", 1, true), 0.01);
    }

    // ===== calculateRefund : all branches =====
    @Test void refund_invalid() {
        assertThrows(IllegalArgumentException.class, () -> HotelBilling.calculateRefund(-5, 10));
    }
    @Test void refund_full() { assertEquals(1000, HotelBilling.calculateRefund(1000, 50), 0.01); }
    @Test void refund_half() { assertEquals(500, HotelBilling.calculateRefund(1000, 30), 0.01); }
    @Test void refund_none() { assertEquals(0, HotelBilling.calculateRefund(1000, 5), 0.01); }

    // ===== isValidPhone : every return statement =====
    @Test void phone_nullBranch()   { assertFalse(Validator.isValidPhone(null)); }
    @Test void phone_lengthBranch() { assertFalse(Validator.isValidPhone("017")); }
    @Test void phone_prefixBranch() { assertFalse(Validator.isValidPhone("12345678901")); }
    @Test void phone_digitBranch()  { assertFalse(Validator.isValidPhone("0171234567x")); }
    @Test void phone_validBranch()  { assertTrue(Validator.isValidPhone(PHONE)); }

    // ===== isValidName / isValidStay branches =====
    @Test void name_true()  { assertTrue(Validator.isValidName("A")); }
    @Test void name_false() { assertFalse(Validator.isValidName(null)); }
    @Test void stay_nullBranch()  { assertFalse(Validator.isValidStay(null, null, null)); }
    @Test void stay_pastBranch()  { assertFalse(Validator.isValidStay(TODAY.minusDays(1), TODAY, TODAY)); }
    @Test void stay_validBranch() { assertTrue(Validator.isValidStay(TODAY, TODAY.plusDays(1), TODAY)); }

    // ===== bookRoom : all branches =====
    @Test void book_success() {
        assertEquals(102, service.bookRoom("DELUXE", "Rahim", PHONE, TODAY, TODAY.plusDays(1), TODAY));
    }
    @Test void book_skipsBookedRoom() {
        service.bookRoom("STANDARD", "A", PHONE, TODAY, TODAY.plusDays(1), TODAY);
        assertThrows(IllegalStateException.class, () ->
                service.bookRoom("STANDARD", "B", PHONE, TODAY, TODAY.plusDays(1), TODAY));
    }
    @Test void book_typeMismatch() {
        assertThrows(IllegalStateException.class, () ->
                service.bookRoom("SUITE", "A", PHONE, TODAY, TODAY.plusDays(1), TODAY));
    }
    @Test void book_badName() {
        assertThrows(IllegalArgumentException.class, () ->
                service.bookRoom("STANDARD", " ", PHONE, TODAY, TODAY.plusDays(1), TODAY));
    }
    @Test void book_badPhone() {
        assertThrows(IllegalArgumentException.class, () ->
                service.bookRoom("STANDARD", "A", "000", TODAY, TODAY.plusDays(1), TODAY));
    }
    @Test void book_badDates() {
        assertThrows(IllegalArgumentException.class, () ->
                service.bookRoom("STANDARD", "A", PHONE, TODAY, TODAY, TODAY));
    }

    // ===== cancelBooking : all branches =====
    @Test void cancel_success() {
        service.bookRoom("STANDARD", "A", PHONE, TODAY, TODAY.plusDays(1), TODAY);
        assertDoesNotThrow(() -> service.cancelBooking(101));
    }
    @Test void cancel_notBooked() {
        assertThrows(IllegalStateException.class, () -> service.cancelBooking(101));
    }
    @Test void cancel_roomNotFound() {
        assertThrows(IllegalArgumentException.class, () -> service.cancelBooking(999));
    }
}