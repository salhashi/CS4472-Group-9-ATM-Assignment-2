package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Calendar;
import org.junit.jupiter.api.Test;

class WithdrawalSliceTest {

    private static final double DELTA = 1e-9;

    private final FeesCalculator calculator = new FeesCalculator();

    @Test
    void studentSaturday() {
        double fee = calculator.calculateWithdrawalFee(500.0, 1500.0, true, Calendar.SATURDAY);
        assertEquals(0.0, fee, DELTA);
    }

    @Test
    void studentSunday() {
        double fee = calculator.calculateWithdrawalFee(500.0, 1500.0, true, Calendar.SUNDAY);
        assertEquals(0.0, fee, DELTA);
    }

    @Test
    void studentWeekday() {
        double fee = calculator.calculateWithdrawalFee(500.0, 1500.0, true, Calendar.WEDNESDAY);
        assertEquals(0.5, fee, DELTA);
    }

    @Test
    void nonStudentBelow1000() {
        double fee = calculator.calculateWithdrawalFee(500.0, 500.0, false, Calendar.WEDNESDAY);
        assertEquals(1.0, fee, DELTA);
    }

    @Test
    void nonStudentFrom1000ToBelow10000() {
        double fee = calculator.calculateWithdrawalFee(500.0, 1000.0, false, Calendar.WEDNESDAY);
        assertEquals(0.5, fee, DELTA);
    }

    @Test
    void nonStudentAbove10000() {
        double fee = calculator.calculateWithdrawalFee(500.0, 15000.0, false, Calendar.WEDNESDAY);
        assertEquals(0.0, fee, DELTA);
    }

    @Test
    void nonStudentAt10000() {
        double fee = calculator.calculateWithdrawalFee(500.0, 10000.0, false, Calendar.WEDNESDAY);
        assertEquals(0.0, fee, DELTA);
    }
}
