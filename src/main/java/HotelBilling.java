public class HotelBilling {

    // STANDARD=2000, DELUXE=3500, SUITE=6000 per night. Nights: 1 to 30.
    // 7+ nights = 10% discount, member = extra 5% discount
    public static double calculateBill(String roomType, int nights, boolean isMember) {
        if (nights < 1 || nights > 30) {
            throw new IllegalArgumentException("Nights must be 1 to 30");
        }
        double rate;
        if ("STANDARD".equals(roomType)) rate = 2000;
        else if ("DELUXE".equals(roomType)) rate = 3500;
        else if ("SUITE".equals(roomType)) rate = 6000;
        else throw new IllegalArgumentException("Invalid room type");

        double total = rate * nights;
        double discount = 0;
        if (nights >= 7) discount += 0.10;
        if (isMember) discount += 0.05;
        return total - (total * discount);
    }

    // 48+ hours before = full refund, 24-47 = 50%, under 24 = none
    public static double calculateRefund(double amountPaid, long hoursBeforeCheckIn) {
        if (amountPaid < 0 || hoursBeforeCheckIn < 0) {
            throw new IllegalArgumentException("Invalid input");
        }
        if (hoursBeforeCheckIn >= 48) return amountPaid;
        else if (hoursBeforeCheckIn >= 24) return amountPaid * 0.5;
        else return 0;
    }
}