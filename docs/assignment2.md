# Assignment 2 — White-box testing

Group 9 · Saif, Devon, and Thierry

Source revision `a617ec341f0f968b895e7581d98dbc5ac60e57c1` from the course repository. Tests are designed from the code structure and use the **Assignment 2** fee requirements as their expected-value oracle. The source code remains the course starter. Every new test calls its fee-calculation target directly.

## 1. Process, assumptions, and analysis artifacts

### Withdrawal backward slice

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

#### Withdrawal assumptions

- Expected fees come from the Assignment 2 withdrawal rules:
  - Students: 0% on weekends (Saturday, Sunday) and 0.1% on weekdays.
  - Nonstudents: 0.2% for balance below $1000, 0.1% for balance from $1000 to below $10000, and 0% for balance above $10000.
- The assignment wording leaves `accountBalance == 10000` unspecified ("below 10000" vs. "above 10000"). Case W7 tests `$10000` assuming a 0% fee at equality, matching the `else` branch in the code. This equality case is reported under the stated assumption.
- All cases use a positive withdrawal amount (`$500.00`) so any wrong nonzero rate would change the returned fee.
- Returned values are unrounded `double`s, compared with a `1e-9` tolerance.
- Tests call `calculateWithdrawalFee` directly without mocks.

### Deposit definition-use paths

The method under test is `bank.utils.FeesCalculator.calculateDepositInterest(double amount, double accountBalance, boolean student)`. The goal is to exercise every definition-use (DU) path for `interestPercentage` leading to its computational use at line 70:

```java
double interest = amount * interestPercentage;
```

The declaration at line 35 does not assign a value. There are eight definitions of the variable, at lines 42, 44, 48, 50, 56, 58, 62 and 64. Each definition is reachable through a unique sequence of three branch decisions. After any of these assignments, execution reaches line 70 without redefining `interestPercentage`. All eight definition-to-use paths are therefore feasible and definition-clear.

The test inputs were selected from the control-flow structure of the implementation, while the expected outputs were derived independently from the Assignment 2 deposit specification. Each test calls the target method directly. Positive deposit amounts are used, including exact threshold values on several false branches. The conditions use strict greater-than comparisons; equality belongs to the lower branch. The method returns a `double` and does not round, as clarified in the assignment instructions. A tolerance of `0.000001` is used in assertions to accommodate floating-point representation. No mocks or production-code modifications are required.

#### Deposit DU-path table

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

### Transfer basis path analysis

The target is `bank.utils.FeesCalculator.calculateTransferFee`. Control-flow paths come from the course starter at commit `a617ec341f0f968b895e7581d98dbc5ac60e57c1`. Expected fees come from the **Transfer** section of Assignment 2.

- Customer category, amount, source balance and destination balance are independent inputs to the fee calculator.
- Monetary inputs are whole-dollar representatives. Fifty dollars selects the amount-below-100 branch and 100 dollars selects the equality side. Balances of 500 and 1000 select the two sides of each balance condition.
- Each case is selected to execute one independent entry-to-exit path. It calls the real transfer method directly.
- Fees use the Assignment 2 percentages without rounding. Assertions use absolute tolerance `1e-9`.

#### Control-flow graph

Decision labels identify the exact predicate and source line. A01–A16 are the fee-percentage definitions. F is the fee calculation, R is the return and X is method exit. Source-level joins are collapsed into their next executable statement.

```mermaid
flowchart TD
    S(["Entry"]) --> D1
    D1{"D1 · L79 · student?"}
    D2{"D2 · L80 · amount < 100?"}
    D3{"D3 · L81 · fromAccountBalance < 1000?"}
    D4{"D4 · L82 · toAccountBalance < 1000?"}
    D5{"D5 · L88 · toAccountBalance < 1000?"}
    D6{"D6 · L95 · fromAccountBalance < 1000?"}
    D7{"D7 · L96 · toAccountBalance < 1000?"}
    D8{"D8 · L102 · toAccountBalance < 1000?"}
    D9{"D9 · L110 · amount < 100?"}
    D10{"D10 · L111 · fromAccountBalance < 1000?"}
    D11{"D11 · L112 · toAccountBalance < 1000?"}
    D12{"D12 · L118 · toAccountBalance < 1000?"}
    D13{"D13 · L125 · fromAccountBalance < 1000?"}
    D14{"D14 · L126 · toAccountBalance < 1000?"}
    D15{"D15 · L132 · toAccountBalance < 1000?"}
    A01["A01 · L83 · feePercentage = 0.01"]
    A02["A02 · L85 · feePercentage = 0.005"]
    A03["A03 · L89 · feePercentage = 0.05"]
    A04["A04 · L91 · feePercentage = 0.025"]
    A05["A05 · L97 · feePercentage = 0.005"]
    A06["A06 · L99 · feePercentage = 0.0025"]
    A07["A07 · L103 · feePercentage = 0.025"]
    A08["A08 · L105 · feePercentage = 0.0125"]
    A09["A09 · L113 · feePercentage = 0.02"]
    A10["A10 · L115 · feePercentage = 0.01"]
    A11["A11 · L119 · feePercentage = 0.1"]
    A12["A12 · L121 · feePercentage = 0.05"]
    A13["A13 · L127 · feePercentage = 0.01"]
    A14["A14 · L129 · feePercentage = 0.005"]
    A15["A15 · L133 · feePercentage = 0.05"]
    A16["A16 · L135 · feePercentage = 0.055"]
    F["L142 · fee = amount × feePercentage"]
    R["L144 · return fee"]
    X(["Exit"])
    D1 -->|T| D2
    D1 -->|F| D9
    D2 -->|T| D3
    D2 -->|F| D6
    D3 -->|T| D4
    D3 -->|F| D5
    D4 -->|T| A01
    D4 -->|F| A02
    D5 -->|T| A03
    D5 -->|F| A04
    D6 -->|T| D7
    D6 -->|F| D8
    D7 -->|T| A05
    D7 -->|F| A06
    D8 -->|T| A07
    D8 -->|F| A08
    D9 -->|T| D10
    D9 -->|F| D13
    D10 -->|T| D11
    D10 -->|F| D12
    D11 -->|T| A09
    D11 -->|F| A10
    D12 -->|T| A11
    D12 -->|F| A12
    D13 -->|T| D14
    D13 -->|F| D15
    D14 -->|T| A13
    D14 -->|F| A14
    D15 -->|T| A15
    D15 -->|F| A16
    A01 --> F
    A02 --> F
    A03 --> F
    A04 --> F
    A05 --> F
    A06 --> F
    A07 --> F
    A08 --> F
    A09 --> F
    A10 --> F
    A11 --> F
    A12 --> F
    A13 --> F
    A14 --> F
    A15 --> F
    A16 --> F
    F --> R
    R --> X
```

The graph contains 35 nodes and 49 edges. Its cyclomatic complexity is `V(G) = E − N + 2 = 49 − 35 + 2 = 16`, also given by 15 binary decisions plus one. There are 16 feasible terminal paths. Each path includes a distinct A-node-to-F edge that occurs in none of the others, establishing linear independence of the 16 path incidence vectors.

#### Basis paths and structural justification

T and F after a decision label denote its true and false edge. Every path continues through the fee calculation and return. Path IDs are also the JUnit display names.

| Case/path | Entry-to-exit node sequence | Distinct assignment line |
|---|---|---|
| P01 | S → D1(T) → D2(T) → D3(T) → D4(T) → A01 → F → R → X | 83 |
| P02 | S → D1(T) → D2(T) → D3(T) → D4(F) → A02 → F → R → X | 85 |
| P03 | S → D1(T) → D2(T) → D3(F) → D5(T) → A03 → F → R → X | 89 |
| P04 | S → D1(T) → D2(T) → D3(F) → D5(F) → A04 → F → R → X | 91 |
| P05 | S → D1(T) → D2(F) → D6(T) → D7(T) → A05 → F → R → X | 97 |
| P06 | S → D1(T) → D2(F) → D6(T) → D7(F) → A06 → F → R → X | 99 |
| P07 | S → D1(T) → D2(F) → D6(F) → D8(T) → A07 → F → R → X | 103 |
| P08 | S → D1(T) → D2(F) → D6(F) → D8(F) → A08 → F → R → X | 105 |
| P09 | S → D1(F) → D9(T) → D10(T) → D11(T) → A09 → F → R → X | 113 |
| P10 | S → D1(F) → D9(T) → D10(T) → D11(F) → A10 → F → R → X | 115 |
| P11 | S → D1(F) → D9(T) → D10(F) → D12(T) → A11 → F → R → X | 119 |
| P12 | S → D1(F) → D9(T) → D10(F) → D12(F) → A12 → F → R → X | 121 |
| P13 | S → D1(F) → D9(F) → D13(T) → D14(T) → A13 → F → R → X | 127 |
| P14 | S → D1(F) → D9(F) → D13(T) → D14(F) → A14 → F → R → X | 129 |
| P15 | S → D1(F) → D9(F) → D13(F) → D15(T) → A15 → F → R → X | 133 |
| P16 | S → D1(F) → D9(F) → D13(F) → D15(F) → A16 → F → R → X | 135 |

## 2. Test cases and observed results

The clean integrated run executed 31 new white-box cases and three starter cases. Monetary outputs in the tables are shown at the displayed precision. Passing values agree with the expected output within the assertion tolerance. Failing outputs are recorded explicitly in Surefire.

| Suite | Cases | Passed | Failed | Errors | Skipped |
|---|---|---|---|---|---|
| WithdrawalSliceTest | 7 | 7 | 0 | 0 | 0 |
| DepositDuPathTest | 8 | 7 | 1 | 0 | 0 |
| TransferBasisPathTest | 16 | 0 | 16 | 0 | 0 |
| Starter ATMTest and FeesCalculatorTest | 3 | 3 | 0 | 0 | 0 |
| **Total** | **34** | **17** | **17** | **0** | **0** |

### Withdrawal cases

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

### Deposit cases

DU1–DU8 identify the definition-clear paths in Section 1. Each test executes the assignment and computational use in its identified path. All use a positive amount. The deposit assertion tolerance is `0.000001`.

| Case/path | JUnit method | Amount | Balance | Student | Specified rate | Expected fee | Actual fee | Outcome |
|---|---|---|---|---|---|---|---|---|
| DU1 | testDu1StudentHighAmountHighBalance | 200.00 | 2000.00 | true | 1.00% | 2.00 | 2.00 | Pass |
| DU2 | testDu2StudentHighAmountLowBalance | 200.00 | 1000.00 | true | 0.500% | 1.00 | 1.00 | Pass |
| DU3 | testDu3StudentLowAmountHighBalance | 100.00 | 6000.00 | true | 0.500% | 0.50 | 0.50 | Pass |
| DU4 | testDu4StudentLowAmountLowBalance | 100.00 | 5000.00 | true | 0% | 0.00 | 0.20 | Fail (DEP-F01) |
| DU5 | testDu5NonStudentHighAmountHighBalance | 1000.00 | 6000.00 | false | 1.00% | 10.00 | 10.00 | Pass |
| DU6 | testDu6NonStudentHighAmountLowBalance | 1000.00 | 5000.00 | false | 0.500% | 5.00 | 5.00 | Pass |
| DU7 | testDu7NonStudentLowAmountHighBalance | 500.00 | 11000.00 | false | 0.500% | 2.50 | 2.50 | Pass |
| DU8 | testDu8NonStudentLowAmountLowBalance | 500.00 | 10000.00 | false | 0% | 0.00 | 0.00 | Pass |

### Transfer cases

Inputs and fee values are in dollars. The specified rate belongs to the Assignment 2 rule reached by the selected structure. The observed result comes from the fresh JUnit run.

| Case | Student | Amount | From balance | To balance | Specified rate | Expected fee | Actual fee | Result |
|---|---|---|---|---|---|---|---|---|
| P01 | true | 50 | 500 | 500 | 0.1% | 0.05 | 0.5 | Fail (TF-01) |
| P02 | true | 50 | 500 | 1000 | 0.05% | 0.025 | 0.25 | Fail (TF-02) |
| P03 | true | 50 | 1000 | 500 | 0.5% | 0.25 | 2.5 | Fail (TF-03) |
| P04 | true | 50 | 1000 | 1000 | 0.25% | 0.125 | 1.25 | Fail (TF-04) |
| P05 | true | 100 | 500 | 500 | 0.05% | 0.05 | 0.5 | Fail (TF-05) |
| P06 | true | 100 | 500 | 1000 | 0.025% | 0.025 | 0.25 | Fail (TF-06) |
| P07 | true | 100 | 1000 | 500 | 0.25% | 0.25 | 2.5 | Fail (TF-07) |
| P08 | true | 100 | 1000 | 1000 | 0.125% | 0.125 | 1.25 | Fail (TF-08) |
| P09 | false | 50 | 500 | 500 | 0.2% | 0.1 | 1 | Fail (TF-09) |
| P10 | false | 50 | 500 | 1000 | 0.1% | 0.05 | 0.5 | Fail (TF-10) |
| P11 | false | 50 | 1000 | 500 | 1% | 0.5 | 5 | Fail (TF-11) |
| P12 | false | 50 | 1000 | 1000 | 0.5% | 0.25 | 2.5 | Fail (TF-12) |
| P13 | false | 100 | 500 | 500 | 0.1% | 0.1 | 1 | Fail (TF-13) |
| P14 | false | 100 | 500 | 1000 | 0.05% | 0.05 | 0.5 | Fail (TF-14) |
| P15 | false | 100 | 1000 | 500 | 0.5% | 0.5 | 5 | Fail (TF-15) |
| P16 | false | 100 | 1000 | 1000 | 0.25% | 0.25 | 5.5 | Fail (TF-16) |

## 3. Fault localization

### Withdrawal

All seven cases passed. Six use outcomes stated by the specification. W7 uses the documented zero-fee assumption at exactly 10000. No withdrawal fault was identified.

### Deposit

| Failure ID | Failing test | Suspected fault (class, method, line) | Justification |
|---|---|---|---|
| DEP-F01 | DU4 — `testDu4StudentLowAmountLowBalance` | `bank.utils.FeesCalculator.calculateDepositInterest`, line 50: `interestPercentage = 0.002;` | A student depositing $100 with a $5000 balance follows DU4 and receives $0.20 instead of the specified $0.00 because the reaching definition assigns 0.2% rather than 0%. |

The branch conditions correctly select the low-deposit, low-balance student case. The fault is the assigned rate at line 50, not the multiplication at line 70. The production code is left unchanged for Assignment 2.

### Transfer

All failures occur in `FeesCalculator.calculateTransferFee`. Each case executes the indicated fee-percentage definition, then reaches the shared multiplication at line 142. The final branch uses 5.5% instead of 0.25%. Each other branch uses ten times its specified rate.

| Failure ID | Case | Suspected statement | Justification |
|---|---|---|---|
| TF-01 | P01 | [`feePercentage` L83](../src/main/java/bank/utils/FeesCalculator.java#L83) | The path assigns 1% instead of 0.1%, producing 0.5 instead of 0.05. |
| TF-02 | P02 | [`feePercentage` L85](../src/main/java/bank/utils/FeesCalculator.java#L85) | The path assigns 0.5% instead of 0.05%, producing 0.25 instead of 0.025. |
| TF-03 | P03 | [`feePercentage` L89](../src/main/java/bank/utils/FeesCalculator.java#L89) | The path assigns 5% instead of 0.5%, producing 2.5 instead of 0.25. |
| TF-04 | P04 | [`feePercentage` L91](../src/main/java/bank/utils/FeesCalculator.java#L91) | The path assigns 2.5% instead of 0.25%, producing 1.25 instead of 0.125. |
| TF-05 | P05 | [`feePercentage` L97](../src/main/java/bank/utils/FeesCalculator.java#L97) | The path assigns 0.5% instead of 0.05%, producing 0.5 instead of 0.05. |
| TF-06 | P06 | [`feePercentage` L99](../src/main/java/bank/utils/FeesCalculator.java#L99) | The path assigns 0.25% instead of 0.025%, producing 0.25 instead of 0.025. |
| TF-07 | P07 | [`feePercentage` L103](../src/main/java/bank/utils/FeesCalculator.java#L103) | The path assigns 2.5% instead of 0.25%, producing 2.5 instead of 0.25. |
| TF-08 | P08 | [`feePercentage` L105](../src/main/java/bank/utils/FeesCalculator.java#L105) | The path assigns 1.25% instead of 0.125%, producing 1.25 instead of 0.125. |
| TF-09 | P09 | [`feePercentage` L113](../src/main/java/bank/utils/FeesCalculator.java#L113) | The path assigns 2% instead of 0.2%, producing 1 instead of 0.1. |
| TF-10 | P10 | [`feePercentage` L115](../src/main/java/bank/utils/FeesCalculator.java#L115) | The path assigns 1% instead of 0.1%, producing 0.5 instead of 0.05. |
| TF-11 | P11 | [`feePercentage` L119](../src/main/java/bank/utils/FeesCalculator.java#L119) | The path assigns 10% instead of 1%, producing 5 instead of 0.5. |
| TF-12 | P12 | [`feePercentage` L121](../src/main/java/bank/utils/FeesCalculator.java#L121) | The path assigns 5% instead of 0.5%, producing 2.5 instead of 0.25. |
| TF-13 | P13 | [`feePercentage` L127](../src/main/java/bank/utils/FeesCalculator.java#L127) | The path assigns 1% instead of 0.1%, producing 1 instead of 0.1. |
| TF-14 | P14 | [`feePercentage` L129](../src/main/java/bank/utils/FeesCalculator.java#L129) | The path assigns 0.5% instead of 0.05%, producing 0.5 instead of 0.05. |
| TF-15 | P15 | [`feePercentage` L133](../src/main/java/bank/utils/FeesCalculator.java#L133) | The path assigns 5% instead of 0.5%, producing 5 instead of 0.5. |
| TF-16 | P16 | [`feePercentage` L135](../src/main/java/bank/utils/FeesCalculator.java#L135) | The path assigns 5.5% instead of 0.25%, producing 5.5 instead of 0.25. |

## 4. Execution and JaCoCo coverage

The integrated verification used Java 11.0.29, Maven 3.9.9, JUnit 5.8.1 and JaCoCo 0.8.11. Checkstyle reported zero violations. Targeted withdrawal and deposit runs and the clean full suite agreed on their outcomes.

```bash
mvn -B checkstyle:check
mvn -B clean -Dmaven.test.failure.ignore=true test
```

The clean-run JaCoCo counters are reported below. Starter tests are included in this run. Each operation’s dedicated suite executes all branches of its method. The [integration PR](https://github.com/salhashi/CS4472-Group-9-ATM-Assignment-2/pull/3) publishes the JUnit and JaCoCo reports.

| Method | Lines | Branches | Instructions | Complexity |
|---|---|---|---|---|
| `calculateWithdrawalFee` | 11/11 (100%) | 10/10 (100%) | 36/36 (100%) | 6/6 (100%) |
| `calculateDepositInterest` | 17/17 (100%) | 14/14 (100%) | 55/55 (100%) | 8/8 (100%) |
| `calculateTransferFee` | 33/33 (100%) | 30/30 (100%) | 111/111 (100%) | 16/16 (100%) |

For `FeesCalculator` as a whole, JaCoCo reports 62/62 lines, 54/54 branches, 205/205 instructions and 31/31 complexity covered, including its constructor. Structural traceability is established by the slice, DU-path and basis-path tables. JaCoCo line/branch coverage supports those mappings.

## 5. Failure logs and effort

The [deposit log](deposit-failure-log.csv) retains DEP-F01 and the supplied estimates of testing and diagnosis effort. The [transfer log](transfer-failure-log.csv) retains TF-01 through TF-16 and measured automated-run and batch-localization timings. Transfer rows share one timing batch and are counted once. No withdrawal failures were observed. The withdrawal contributor reported approximately 25 minutes for slice derivation, tests and verification and zero minutes diagnosing faults.
