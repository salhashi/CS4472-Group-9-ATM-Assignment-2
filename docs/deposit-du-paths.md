# Deposit Interest — Definition-Use Path Testing

## 1. Analysis process and assumptions

The method under test is `bank.utils.FeesCalculator.calculateDepositInterest(double amount, double accountBalance, boolean student)`. The goal is to exercise every definition-use (DU) path for `interestPercentage` leading to its computational use at line 70:

```java
double interest = amount * interestPercentage;
```

The declaration at line 35 does not assign a value. There are eight definitions of the variable, at lines 42, 44, 48, 50, 56, 58, 62 and 64. Each definition is reachable through a unique sequence of three branch decisions. After any of these assignments, execution reaches line 70 without redefining `interestPercentage`. All eight definition-to-use paths are therefore feasible and definition-clear.

The test inputs were selected from the control-flow structure of the implementation, while the expected outputs were derived independently from the Assignment 2 deposit specification. Each test calls the target method directly. Positive deposit amounts are used, including exact threshold values on several false branches. The conditions use strict greater-than comparisons; equality belongs to the lower branch. The method returns a `double` and does not round, as clarified in the assignment instructions. A tolerance of `0.000001` is used in assertions to accommodate floating-point representation. No mocks or production-code modifications are required.

### DU-path table

T and F indicate true and false branch outcomes. Line numbers refer to `FeesCalculator.java`. The entry line and the declaration are omitted from the branch sequences; braces and comments are not executable statements. Each sequence continues to the return at line 72 after the use at line 70.

| DU path | Conditions required to reach definition | Executable path (line numbers) | Definition as implemented | Use |
|---|---|---|---|---|
| DU1 | Student; amount > 100; balance > 1000 | 37(T) → 39(T) → 41(T) → 42 → 70 | 42: `interestPercentage = 0.01` | 70 |
| DU2 | Student; amount > 100; balance ≤ 1000 | 37(T) → 39(T) → 41(F) → 44 → 70 | 44: `interestPercentage = 0.005` | 70 |
| DU3 | Student; amount ≤ 100; balance > 5000 | 37(T) → 39(F) → 47(T) → 48 → 70 | 48: `interestPercentage = 0.005` | 70 |
| DU4 | Student; amount ≤ 100; balance ≤ 5000 | 37(T) → 39(F) → 47(F) → 50 → 70 | 50: `interestPercentage = 0.002` | 70 |
| DU5 | Nonstudent; amount > 500; balance > 5000 | 37(F) → 54(T) → 55(T) → 56 → 70 | 56: `interestPercentage = 0.01` | 70 |
| DU6 | Nonstudent; amount > 500; balance ≤ 5000 | 37(F) → 54(T) → 55(F) → 58 → 70 | 58: `interestPercentage = 0.005` | 70 |
| DU7 | Nonstudent; amount ≤ 500; balance > 10000 | 37(F) → 54(F) → 61(T) → 62 → 70 | 62: `interestPercentage = 0.005` | 70 |
| DU8 | Nonstudent; amount ≤ 500; balance ≤ 10000 | 37(F) → 54(F) → 61(F) → 64 → 70 | 64: `interestPercentage = 0.0` | 70 |

## 2. Test cases

The tests are implemented in `src/test/java/bank/utils/DepositDuPathTest.java`. Each case covers the corresponding DU path in the preceding table, including the definition and computational use. Expected results are calculated as the deposit amount multiplied by the specified interest rate.

| Test case / DU path | Student | Amount ($) | Balance ($) | Specified rate | Expected ($) |
|---|---|---:|---:|---:|---:|
| DU1 | true | 200.00 | 2000.00 | 1% | 2.00 |
| DU2 | true | 200.00 | 1000.00 | 0.5% | 1.00 |
| DU3 | true | 100.00 | 6000.00 | 0.5% | 0.50 |
| DU4 | true | 100.00 | 5000.00 | 0% | 0.00 |
| DU5 | false | 1000.00 | 6000.00 | 1% | 10.00 |
| DU6 | false | 1000.00 | 5000.00 | 0.5% | 5.00 |
| DU7 | false | 500.00 | 11000.00 | 0.5% | 2.50 |
| DU8 | false | 500.00 | 10000.00 | 0% | 0.00 |

DU4 deliberately uses a positive amount so that an incorrect nonzero interest rate produces an observable difference from the expected zero result.

## 3. Test execution results

Local execution on November 30, 2026:

```powershell
mvn -B clean "-Dtest=DepositDuPathTest" "-Dmaven.test.failure.ignore=true" test
```

| Test case | JUnit test method | Expected ($) | Actual ($) | Outcome |
|---|---|---:|---:|---|
| DU1 | `testDu1StudentHighAmountHighBalance` | 2.00 | 2.00 | PASS |
| DU2 | `testDu2StudentHighAmountLowBalance` | 1.00 | 1.00 | PASS |
| DU3 | `testDu3StudentLowAmountHighBalance` | 0.50 | 0.50 | PASS |
| DU4 | `testDu4StudentLowAmountLowBalance` | 0.00 | 0.20 | FAIL |
| DU5 | `testDu5NonStudentHighAmountHighBalance` | 10.00 | 10.00 | PASS |
| DU6 | `testDu6NonStudentHighAmountLowBalance` | 5.00 | 5.00 | PASS |
| DU7 | `testDu7NonStudentLowAmountHighBalance` | 2.50 | 2.50 | PASS |
| DU8 | `testDu8NonStudentLowAmountLowBalance` | 0.00 | 0.00 | PASS |

The passing actual values are reported at monetary precision based on their successful assertions; Surefire does not print the individual passing return values. DU4's actual value of `0.2` is explicitly reported in the assertion failure.

Surefire summary:

```text
Tests run: 8, Failures: 1, Errors: 0, Skipped: 0
DepositDuPathTest.testDu4StudentLowAmountLowBalance:41 expected: <0.0> but was: <0.2>
```

Checkstyle reported zero violations, and Maven reported `BUILD SUCCESS` in failure-ignore mode. The single assertion failure is expected for this testing phase and is preserved as evidence. The test suite elapsed time reported by Surefire was 0.082 seconds; the complete Maven invocation took 5.727 seconds. These are automated execution times, not the human testing and diagnosis effort recorded in the failure log.

## 4. Fault localization

| Failure ID | Failing test | Suspected fault (class, method, line) | Justification |
|---|---|---|---|
| DEP-F01 | DU4 — `testDu4StudentLowAmountLowBalance` | `bank.utils.FeesCalculator.calculateDepositInterest`, line 50: `interestPercentage = 0.002;` | A student depositing $100 with a $5000 balance follows DU4 and receives $0.20 instead of the specified $0.00 because the reaching definition assigns 0.2% rather than 0%. |

The branch conditions correctly select the low-deposit, low-balance student case. The fault is the assigned rate at line 50, not the multiplication at line 70. The production code is left unchanged for Assignment 2.

## 5. Coverage evidence

The local JaCoCo method-level report (`target/site/jacoco/bank.utils/FeesCalculator.html`) for `calculateDepositInterest(double, double, boolean)` shows:

| Metric | Covered | Missed | Coverage |
|---|---:|---:|---:|
| Executable lines | 17 | 0 | 100% |
| Branch outcomes | 14 | 0 | 100% |
| Instructions | — | — | 100% |
| DU paths (structural analysis) | 8 | 0 | 100% |

JaCoCo reports cyclomatic complexity of 8 with 0 missed. The branch count is 14 because all seven binary decisions are exercised in both directions. DU-path coverage is established by the explicit test-to-path mapping, not by JaCoCo alone. The eight tests exercise every definition and its common use, satisfying statement coverage for every identified DU path. The failed assertion does not invalidate coverage because it occurs after the target method returns.

These figures are from the deposit-only local run and should be verified against the integrated suite and final PR CI report before submission.

## 6. Failure log and effort

The failure is preserved in `docs/deposit-failure-log.csv` for Assignment 3. The elapsed human testing time before discovery and the time spent diagnosing DEP-F01 must be filled in with the actual or honestly estimated effort before submission.
