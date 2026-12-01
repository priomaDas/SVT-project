public class Room {
    private final int number;
    private final String type;
    private boolean booked;

    public Room(int number, String type) {
        this.number = number;
        this.type = type;
        this.booked = false;
    }

    public int getNumber() { return number; }
    public String getType() { return type; }
    public boolean isBooked() { return booked; }
    public void setBooked(boolean booked) { this.booked = booked; }
}