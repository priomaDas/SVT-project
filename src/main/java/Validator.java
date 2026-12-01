import java.time.LocalDate;

public class Validator {

    public static boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null) return false;
        if (phone.length() != 11) return false;
        if (!phone.startsWith("01")) return false;
        for (char c : phone.toCharArray()) {
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    public static boolean isValidStay(LocalDate checkIn, LocalDate checkOut, LocalDate today) {
        if (checkIn == null || checkOut == null || today == null) return false;
        if (checkIn.isBefore(today)) return false;
        return checkOut.isAfter(checkIn);
    }
}