import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HotelService {
    private final List<Room> rooms = new ArrayList<>();

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public int bookRoom(String type, String guestName, String phone,
                        LocalDate checkIn, LocalDate checkOut, LocalDate today) {
        if (!Validator.isValidName(guestName)) {
            throw new IllegalArgumentException("Invalid name");
        }
        if (!Validator.isValidPhone(phone)) {
            throw new IllegalArgumentException("Invalid phone");
        }
        if (!Validator.isValidStay(checkIn, checkOut, today)) {
            throw new IllegalArgumentException("Invalid dates");
        }
        for (Room r : rooms) {
            if (r.getType().equals(type) && !r.isBooked()) {
                r.setBooked(true);
                return r.getNumber();
            }
        }
        throw new IllegalStateException("No room available");
    }

    public void cancelBooking(int roomNumber) {
        for (Room r : rooms) {
            if (r.getNumber() == roomNumber) {
                if (!r.isBooked()) {
                    throw new IllegalStateException("Room is not booked");
                }
                r.setBooked(false);
                return;
            }
        }
        throw new IllegalArgumentException("Room not found");
    }
}