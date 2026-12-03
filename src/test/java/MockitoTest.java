import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

class MockitoTest {

    static final LocalDate TODAY = LocalDate.of(2026, 11, 30);
    static final String PHONE = "01712345678";

    HotelService service;
    Room mockRoom;

    @BeforeEach
    void setUp() {
        service = new HotelService();
        mockRoom = mock(Room.class);          // fake Room
        when(mockRoom.getNumber()).thenReturn(101);
        when(mockRoom.getType()).thenReturn("STANDARD");
        service.addRoom(mockRoom);
    }

    // M-1: available room book hole setBooked(true) call hoy
    @Test void M1_bookRoomMarksRoomAsBooked() {
        when(mockRoom.isBooked()).thenReturn(false);

        int number = service.bookRoom("STANDARD", "Rahim", PHONE, TODAY, TODAY.plusDays(1), TODAY);

        assertEquals(101, number);
        verify(mockRoom).setBooked(true);
    }

    // M-2: already booked room e setBooked kokhono call hoy na
    @Test void M2_bookedRoomIsSkipped() {
        when(mockRoom.isBooked()).thenReturn(true);

        assertThrows(IllegalStateException.class, () ->
                service.bookRoom("STANDARD", "Rahim", PHONE, TODAY, TODAY.plusDays(1), TODAY));

        verify(mockRoom, never()).setBooked(anyBoolean());
    }

    // M-3: invalid input hole Room er sathe kono interaction hoy na
    @Test void M3_invalidInputNeverTouchesRoom() {
        assertThrows(IllegalArgumentException.class, () ->
                service.bookRoom("STANDARD", "", PHONE, TODAY, TODAY.plusDays(1), TODAY));

        verifyNoInteractions(mockRoom);
    }

    // M-4: cancel hole setBooked(false) call hoy
    @Test void M4_cancelFreesRoom() {
        when(mockRoom.isBooked()).thenReturn(true);

        service.cancelBooking(101);

        verify(mockRoom).setBooked(false);
    }

    // M-5: not booked room cancel korle error, setBooked call hoy na
    @Test void M5_cancelNotBookedRoomFails() {
        when(mockRoom.isBooked()).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> service.cancelBooking(101));

        verify(mockRoom, never()).setBooked(anyBoolean());
    }

    // M-6: Validator ke mock kore HotelService alada test (static mock)
    @Test void M6_bookRoomWithMockedValidator() {
        when(mockRoom.isBooked()).thenReturn(false);

        try (MockedStatic<Validator> v = mockStatic(Validator.class)) {
            v.when(() -> Validator.isValidName(any())).thenReturn(true);
            v.when(() -> Validator.isValidPhone(any())).thenReturn(true);
            v.when(() -> Validator.isValidStay(any(), any(), any())).thenReturn(true);

            // phone ekdom vul, kintu Validator mock tai pass kore
            int number = service.bookRoom("STANDARD", "x", "000", TODAY, TODAY, TODAY);
            assertEquals(101, number);

            v.verify(() -> Validator.isValidPhone("000"));
        }
    }
}