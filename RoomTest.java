import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    @Test void newRoomIsNotBooked() {
        Room r = new Room(101, "STANDARD");
        assertFalse(r.isBooked());
    }

    @Test void gettersReturnCorrectValues() {
        Room r = new Room(202, "DELUXE");
        assertEquals(202, r.getNumber());
        assertEquals("DELUXE", r.getType());
    }

    @Test void setBookedTrue() {
        Room r = new Room(101, "STANDARD");
        r.setBooked(true);
        assertTrue(r.isBooked());
    }

    @Test void setBookedBackToFalse() {
        Room r = new Room(101, "STANDARD");
        r.setBooked(true);
        r.setBooked(false);
        assertFalse(r.isBooked());
    }
}