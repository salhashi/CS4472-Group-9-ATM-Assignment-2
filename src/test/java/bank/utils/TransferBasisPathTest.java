package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

/** Assignment 2 transfer basis paths P01-P16 are defined in docs/assignment2.md. */
class TransferBasisPathTest {
    private final FeesCalculator calculator = new FeesCalculator();

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/assignment2/transfer-basis.csv", numLinesToSkip = 1)
    void transferBasisPath(String pathId, double amount, double fromBalance, double toBalance,
            boolean student, double expectedFee) {
        assertEquals(expectedFee,
            calculator.calculateTransferFee(amount, fromBalance, toBalance, student),
            1e-9, pathId);
    }
}
