# Withdrawal Fee - Backward Slice Testing

## 1. Backward slice and dependencies

Target method: `bank.utils.FeesCalculator.calculateWithdrawalFee(double amount, double accountBalance, boolean student, int dayOfWeek)` in `src/main/java/bank/utils/FeesCalculator.java` (lines 6-31).

Slicing criterion: `(line 30, fee)`, corresponding to the final `return fee;` statement.

Working backward from line 30:
- `return fee` (L30) uses `fee`, which is defined at L28 (`double fee = amount * feePercentage;`).
- L28 uses the parameter `amount` (L6) and the local variable `feePercentage` (declared at L8).
- Five assignments to `feePercentage` can reach L28: L13, L15, L19, L21, and L23.
- L13 and L15 are control-dependent on the weekend check at L12 (which uses `dayOfWeek` from L6), and L12 is control-dependent on L10 (`if (student)`).
- L19 is control-dependent on L18 (`if (accountBalance < 1000.00)`), which is control-dependent on the false branch of L10.
- L21 and L23 are control-dependent on L20 (`else if (accountBalance < 10000.00)`), which is control-dependent on the false branch of L18 (and transitively L10).
- L10 uses `student`, and L18 and L20 use `accountBalance` (both from L6).

Because every parameter, branch condition, and assignment in `calculateWithdrawalFee` can affect the value returned at line 30, the backward slice includes all statements in the method.

| Slice ID | Line | Statement | Role in slice | Data dependencies | Control dependencies |
|---|---:|---|---|---|---|
| S1 | 6 | Method parameters (`amount`, `accountBalance`, `student`, `dayOfWeek`) | Entry / inputs | - | - |
| S2 | 8 | `double feePercentage;` | Local declaration | - | S1 |
| S3 | 10 | `if (student)` | Condition | `student` (S1) | S1 |
| S4 | 12 | `if ((dayOfWeek == Calendar.SATURDAY) \|\| (dayOfWeek == Calendar.SUNDAY))` | Condition | `dayOfWeek` (S1) | S3 (T) |
| S5 | 13 | `feePercentage = 0.0;` | Fee definition | - | S4 (T) |
| S6 | 15 | `feePercentage = 0.001;` | Fee definition | - | S4 (F) |
| S7 | 18 | `if (accountBalance < 1000.00)` | Condition | `accountBalance` (S1) | S3 (F) |
| S8 | 19 | `feePercentage = 0.002;` | Fee definition | - | S7 (T) |
| S9 | 20 | `else if (accountBalance < 10000.00)` | Condition | `accountBalance` (S1) | S7 (F) |
| S10 | 21 | `feePercentage = 0.001;` | Fee definition | - | S9 (T) |
| S11 | 23 | `feePercentage = 0.0;` | Fee definition | - | S9 (F) |
| S12 | 28 | `double fee = amount * feePercentage;` | Fee definition | `amount` (S1), `feePercentage` (S5, S6, S8, S10, S11) | S1 |
| S13 | 30 | `return fee;` | Slicing criterion | `fee` (S12) | S1 |

Summary of slice elements:
- Included conditions: S3 (L10), S4 (L12), S7 (L18), S9 (L20).
- Included fee definitions: S5 (L13), S6 (L15), S8 (L19), S10 (L21), S11 (L23) for `feePercentage`, plus S12 (L28) for `fee`.
- JaCoCo counts S3 through S13 as the 11 executable lines of the method (S1 is the signature and S2 has no initialization bytecode).

## 2. Assumptions

- Expected fees come from the Assignment 2 withdrawal rules:
  - Students: 0% on weekends (Saturday, Sunday) and 0.1% on weekdays.
  - Nonstudents: 0.2% for balance below $1000, 0.1% for balance from $1000 to below $10000, and 0% for balance above $10000.
- The assignment wording leaves `accountBalance == 10000` unspecified ("below 10000" vs. "above 10000"). Case W7 tests `$10000` assuming a 0% fee at equality, matching the `else` branch in the code. This equality case is reported under the stated assumption.
- All cases use a positive withdrawal amount (`$500.00`) so any wrong nonzero rate would change the returned fee.
- Returned values are unrounded `double`s, compared with a `1e-9` tolerance.
- Tests call `calculateWithdrawalFee` directly without mocks.

## 3. Test cases, slice mapping, and results

Tests are in `src/test/java/bank/utils/WithdrawalSliceTest.java`.

| Case | Test method | Amount ($) | Balance ($) | Student | Day of week | Specified rate | Expected ($) | Actual ($) | Outcome | Slice statements covered |
|---|---|---:|---:|---|---|---:|---:|---:|---|---|
| W1 | `studentSaturday` | 500.00 | 1500.00 | true | `SATURDAY` | 0% | 0.00 | 0.00 | Pass | S1, S2, S3(T), S4(T: left), S5, S12, S13 |
| W2 | `studentSunday` | 500.00 | 1500.00 | true | `SUNDAY` | 0% | 0.00 | 0.00 | Pass | S1, S2, S3(T), S4(T: right), S5, S12, S13 |
| W3 | `studentWeekday` | 500.00 | 1500.00 | true | `WEDNESDAY` | 0.1% | 0.50 | 0.50 | Pass | S1, S2, S3(T), S4(F), S6, S12, S13 |
| W4 | `nonStudentBelow1000` | 500.00 | 500.00 | false | `WEDNESDAY` | 0.2% | 1.00 | 1.00 | Pass | S1, S2, S3(F), S7(T), S8, S12, S13 |
| W5 | `nonStudentFrom1000ToBelow10000` | 500.00 | 1000.00 | false | `WEDNESDAY` | 0.1% | 0.50 | 0.50 | Pass | S1, S2, S3(F), S7(F), S9(T), S10, S12, S13 |
| W6 | `nonStudentAbove10000` | 500.00 | 15000.00 | false | `WEDNESDAY` | 0% | 0.00 | 0.00 | Pass | S1, S2, S3(F), S7(F), S9(F), S11, S12, S13 |
| W7 | `nonStudentAt10000` | 500.00 | 10000.00 | false | `WEDNESDAY` | 0% (assumed) | 0.00 | 0.00 | Pass | S1, S2, S3(F), S7(F), S9(F), S11, S12, S13 |

W1, W2, and W3 together exercise both operands of the short-circuit `||` at S4 (L12): W1 short-circuits on `SATURDAY`, W2 evaluates `SUNDAY` after `SATURDAY` is false, and W3 evaluates both false. Across W1-W7, every executable slice statement S3-S13 is exercised. S1 identifies the parameters and S2 the uninitialized declaration. This gives 100% statement coverage of the executable slice.

## 4. Fault localization and testing time

All 7 test cases in `WithdrawalSliceTest` passed. Under the Assignment 2 withdrawal rules (and the explicit 0% assumption at `$10000`), no faults were found in `FeesCalculator.calculateWithdrawalFee`, so no `docs/withdrawal-failure-log.csv` was created.

- Automated targeted run (`WithdrawalSliceTest`): 0.024 s in Surefire (2.263 s total Maven build).
- Automated clean full suite: 2.892 s total Maven build.
- Manual slice derivation, test writing, and verification: ~25 minutes; fault diagnosis time: 0 minutes (no withdrawal failures observed).

## 5. Execution and coverage evidence

Environment: Java 11.0.32.1 (Temurin), Maven 3.9.9, JUnit 5.8.1, JaCoCo 0.8.11.

Commands run:

```bash
mvn -B clean -Dtest=WithdrawalSliceTest -Dmaven.test.failure.ignore=true test
mvn -B checkstyle:check
mvn -B clean -Dmaven.test.failure.ignore=true test
```

Results:
- Targeted run (`WithdrawalSliceTest`): 7 tests run, 0 failures, 0 errors, 0 skipped.
- Checkstyle: 0 violations.
- Integrated clean full suite: 34 tests run, 17 assertion failures (16 transfer and one deposit), 0 errors, 0 skipped.

JaCoCo per-method counters for `FeesCalculator.calculateWithdrawalFee` (identical in both the targeted run and the clean full suite):

| Metric | Covered | Missed | Total | Coverage |
|---|---:|---:|---:|---:|
| Lines | 11 | 0 | 11 | 100% |
| Branches | 10 | 0 | 10 | 100% |
| Instructions | 36 | 0 | 36 | 100% |
| Complexity | 6 | 0 | 6 | 100% |
