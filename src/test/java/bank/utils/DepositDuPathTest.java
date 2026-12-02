
package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class DepositDuPathTest {

    private static final double DELTA = 0.000001;

    private final FeesCalculator calculator = new FeesCalculator();

    // DU1: Definition at line 42, use at line 70.
    @Test
    public void testDu1StudentHighAmountHighBalance() {
        assertEquals(2.00,
                calculator.calculateDepositInterest(200.00, 2000.00, true),
                DELTA);
    }

    // DU2: Definition at line 44, use at line 70.
    @Test
    public void testDu2StudentHighAmountLowBalance() {
        assertEquals(1.00,
                calculator.calculateDepositInterest(200.00, 1000.00, true),
                DELTA);
    }

    // DU3: Definition at line 48, use at line 70.
    @Test
    public void testDu3StudentLowAmountHighBalance() {
        assertEquals(0.50,
                calculator.calculateDepositInterest(100.00, 6000.00, true),
                DELTA);
    }

    // DU4: Definition at line 50, use at line 70.
    @Test
    public void testDu4StudentLowAmountLowBalance() {
        assertEquals(0.00,
                calculator.calculateDepositInterest(100.00, 5000.00, true),
                DELTA);
    }

    // DU5: Definition at line 56, use at line 70.
    @Test
    public void testDu5NonStudentHighAmountHighBalance() {
        assertEquals(10.00,
                calculator.calculateDepositInterest(1000.00, 6000.00, false),
                DELTA);
    }

    // DU6: Definition at line 58, use at line 70.
    @Test
    public void testDu6NonStudentHighAmountLowBalance() {
        assertEquals(5.00,
                calculator.calculateDepositInterest(1000.00, 5000.00, false),
                DELTA);
    }

    // DU7: Definition at line 62, use at line 70.
    @Test
    public void testDu7NonStudentLowAmountHighBalance() {
        assertEquals(2.50,
                calculator.calculateDepositInterest(500.00, 11000.00, false),
                DELTA);
    }

    // DU8: Definition at line 64, use at line 70.
    @Test
    public void testDu8NonStudentLowAmountLowBalance() {
        assertEquals(0.00,
                calculator.calculateDepositInterest(500.00, 10000.00, false),
                DELTA);
    }
}

