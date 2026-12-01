import java.time.LocalDate;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        HotelService service = new HotelService();
        service.addRoom(new Room(101, "STANDARD"));
        service.addRoom(new Room(102, "DELUXE"));
        service.addRoom(new Room(103, "SUITE"));

        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n--- Hotel Management ---");
            System.out.println("1. Book room");
            System.out.println("2. Cancel booking");
            System.out.println("3. Calculate bill");
            System.out.println("4. Exit");
            System.out.print("Choice: ");
            String choice = sc.nextLine();

            try {
                switch (choice) {
                    case "1" -> {
                        System.out.print("Room type (STANDARD/DELUXE/SUITE): ");
                        String type = sc.nextLine().toUpperCase();
                        System.out.print("Guest name: ");
                        String name = sc.nextLine();
                        System.out.print("Phone: ");
                        String phone = sc.nextLine();
                        System.out.print("Nights: ");
                        int nights = Integer.parseInt(sc.nextLine());
                        LocalDate today = LocalDate.now();
                        int room = service.bookRoom(type, name, phone,
                                today, today.plusDays(nights), today);
                        System.out.println("Booked! Room number: " + room);
                    }
                    case "2" -> {
                        System.out.print("Room number: ");
                        service.cancelBooking(Integer.parseInt(sc.nextLine()));
                        System.out.println("Booking cancelled.");
                    }
                    case "3" -> {
                        System.out.print("Room type: ");
                        String type = sc.nextLine().toUpperCase();
                        System.out.print("Nights: ");
                        int nights = Integer.parseInt(sc.nextLine());
                        System.out.print("Member? (true/false): ");
                        boolean member = Boolean.parseBoolean(sc.nextLine());
                        System.out.println("Bill: " + HotelBilling.calculateBill(type, nights, member));
                    }
                    case "4" -> {
                        System.out.println("Bye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}