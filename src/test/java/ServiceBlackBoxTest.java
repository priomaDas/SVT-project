import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ServiceBlackBoxTest {

    static final LocalDate TODAY = LocalDate.of(2026, 11, 30);
    static final String PHONE = "01712345678";
    HotelService service;

    @BeforeEach
    void setUp() {
        service = new HotelService();
        service.addRoom(new Room(101, "STANDARD"));
        service.addRoom(new Room(102, "DELUXE"));
    }

    @Test void validAndAvailable() {
        int room = service.bookRoom("STANDARD", "Rahim", PHONE, TODAY, TODAY.plusDays(2), TODAY);
        assertEquals(101, room);
    }

    @Test void validButNotAvailable() {
        service.bookRoom("STANDARD", "Rahim", PHONE, TODAY, TODAY.plusDays(2), TODAY);
        assertThrows(IllegalStateException.class, () ->
                service.bookRoom("STANDARD", "Karim", PHONE, TODAY, TODAY.plusDays(2), TODAY));
    }

    @Test void roomTypeNotInHotel() {
        assertThrows(IllegalStateException.class, () ->
                service.bookRoom("SUITE", "Rahim", PHONE, TODAY, TODAY.plusDays(2), TODAY));
    }

    @Test void invalidNameRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                service.bookRoom("STANDARD", "", PHONE, TODAY, TODAY.plusDays(2), TODAY));
    }

    @Test void invalidPhoneRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                service.bookRoom("STANDARD", "Rahim", "123", TODAY, TODAY.plusDays(2), TODAY));
    }

    @Test void invalidDateRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                service.bookRoom("STANDARD", "Rahim", PHONE, TODAY.minusDays(1), TODAY.plusDays(2), TODAY));
    }

    @Test void cancelThenRebook() {
        int room = service.bookRoom("STANDARD", "Rahim", PHONE, TODAY, TODAY.plusDays(2), TODAY);
        service.cancelBooking(room);
        int again = service.bookRoom("STANDARD", "Karim", PHONE, TODAY, TODAY.plusDays(2), TODAY);
        assertEquals(101, again);
    }
}