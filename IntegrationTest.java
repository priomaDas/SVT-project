import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class IntegrationTest {

    static final LocalDate TODAY = LocalDate.of(2026, 11, 30);
    static final String PHONE = "01712345678";
    HotelService service;

    @BeforeEach
    void setUp() {
        service = new HotelService();
        service.addRoom(new Room(101, "STANDARD"));
        service.addRoom(new Room(102, "STANDARD"));
        service.addRoom(new Room(201, "DELUXE"));
        service.addRoom(new Room(301, "SUITE"));
    }

    // IT-1: HotelService + Validator + Room kaj kore booking e
    @Test void IT1_bookingUsesValidatorAndRoom() {
        int room = service.bookRoom("DELUXE", "Rahim", PHONE, TODAY, TODAY.plusDays(3), TODAY);
        assertEquals(201, room);
    }

    // IT-2: Validator reject korle Room er state bodlay na
    @Test void IT2_invalidBookingDoesNotChangeRoomState() {
        assertThrows(IllegalArgumentException.class, () ->
                service.bookRoom("STANDARD", "Rahim", "123", TODAY, TODAY.plusDays(2), TODAY));
        // room ekhono available, tai 101 pawa jabe
        assertEquals(101, service.bookRoom("STANDARD", "Rahim", PHONE, TODAY, TODAY.plusDays(2), TODAY));
    }

    // IT-3: dui booking alada room pay
    @Test void IT3_twoBookingsGetDifferentRooms() {
        int first = service.bookRoom("STANDARD", "A", PHONE, TODAY, TODAY.plusDays(1), TODAY);
        int second = service.bookRoom("STANDARD", "B", PHONE, TODAY, TODAY.plusDays(1), TODAY);
        assertEquals(101, first);
        assertEquals(102, second);
    }

    // IT-4: full guest journey: book -> bill -> cancel (full refund) -> rebook
    @Test void IT4_fullGuestJourney_fullRefund() {
        LocalDate checkOut = TODAY.plusDays(7);
        int room = service.bookRoom("STANDARD", "Rahim", PHONE, TODAY, checkOut, TODAY);

        int nights = (int) ChronoUnit.DAYS.between(TODAY, checkOut);   // 7
        double bill = HotelBilling.calculateBill("STANDARD", nights, true);
        assertEquals(11900, bill, 0.01);                               // 14000 - 15%

        service.cancelBooking(room);
        double refund = HotelBilling.calculateRefund(bill, 50);        // 48+ ghonta
        assertEquals(11900, refund, 0.01);

        // cancel er por room abar available
        assertEquals(room, service.bookRoom("STANDARD", "Karim", PHONE, TODAY, TODAY.plusDays(1), TODAY));
    }

    // IT-5: cancel 24-47 ghonta age = 50% refund
    @Test void IT5_halfRefundFlow() {
        int room = service.bookRoom("SUITE", "Rahim", PHONE, TODAY, TODAY.plusDays(2), TODAY);
        double bill = HotelBilling.calculateBill("SUITE", 2, false);   // 12000
        service.cancelBooking(room);
        assertEquals(6000, HotelBilling.calculateRefund(bill, 30), 0.01);
    }

    // IT-6: cancel 24 ghontar kom = refund nai
    @Test void IT6_noRefundFlow() {
        int room = service.bookRoom("DELUXE", "Rahim", PHONE, TODAY, TODAY.plusDays(1), TODAY);
        double bill = HotelBilling.calculateBill("DELUXE", 1, false);  // 3500
        service.cancelBooking(room);
        assertEquals(0, HotelBilling.calculateRefund(bill, 5), 0.01);
    }

    // IT-7: shob STANDARD room full hole fail, ekta cancel korle abar pass
    @Test void IT7_fullyBookedThenCancelThenBook() {
        service.bookRoom("STANDARD", "A", PHONE, TODAY, TODAY.plusDays(1), TODAY);   // 101
        service.bookRoom("STANDARD", "B", PHONE, TODAY, TODAY.plusDays(1), TODAY);   // 102

        assertThrows(IllegalStateException.class, () ->
                service.bookRoom("STANDARD", "C", PHONE, TODAY, TODAY.plusDays(1), TODAY));

        service.cancelBooking(102);
        assertEquals(102, service.bookRoom("STANDARD", "C", PHONE, TODAY, TODAY.plusDays(1), TODAY));
    }

    // IT-8: dui bar cancel korle error (state check)
    @Test void IT8_doubleCancelFails() {
        int room = service.bookRoom("STANDARD", "A", PHONE, TODAY, TODAY.plusDays(1), TODAY);
        service.cancelBooking(room);
        assertThrows(IllegalStateException.class, () -> service.cancelBooking(room));
    }
}