import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ValidatorBlackBoxTest {

    static final LocalDate TODAY = LocalDate.of(2026, 11, 30);

    // Name: Equivalence Partitioning
    @Test void nameValid()  { assertTrue(Validator.isValidName("Rahim")); }
    @Test void nameEmpty()  { assertFalse(Validator.isValidName("")); }
    @Test void nameSpaces() { assertFalse(Validator.isValidName("   ")); }
    @Test void nameNull()   { assertFalse(Validator.isValidName(null)); }

    // Phone: EP + BVA (length 10 / 11 / 12)
    @Test void phoneValid11()    { assertTrue(Validator.isValidPhone("01712345678")); }
    @Test void phone10Digit()    { assertFalse(Validator.isValidPhone("0171234567")); }
    @Test void phone12Digit()    { assertFalse(Validator.isValidPhone("017123456789")); }
    @Test void phoneWrongStart() { assertFalse(Validator.isValidPhone("02712345678")); }
    @Test void phoneHasLetter()  { assertFalse(Validator.isValidPhone("0171234567a")); }
    @Test void phoneNull()       { assertFalse(Validator.isValidPhone(null)); }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "01-712345678", "+8801712345"})
    void phoneInvalidGroup(String p) { assertFalse(Validator.isValidPhone(p)); }

    // Dates: BVA
    @Test void checkInToday() {
        assertTrue(Validator.isValidStay(TODAY, TODAY.plusDays(1), TODAY));
    }
    @Test void checkInYesterday() {
        assertFalse(Validator.isValidStay(TODAY.minusDays(1), TODAY.plusDays(1), TODAY));
    }
    @Test void checkOutSameDay() {
        assertFalse(Validator.isValidStay(TODAY, TODAY, TODAY));
    }
    @Test void checkOutBeforeCheckIn() {
        assertFalse(Validator.isValidStay(TODAY.plusDays(5), TODAY.plusDays(3), TODAY));
    }
    @Test void nullDate() {
        assertFalse(Validator.isValidStay(null, TODAY, TODAY));
    }
}