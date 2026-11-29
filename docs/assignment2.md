# Assignment 2 — White-box testing

Group 9 · Saif, Devon, and Thierry

## 1. Process and assumptions

### Transfer basis path analysis

The target is `bank.utils.FeesCalculator.calculateTransferFee`. Control-flow paths come from the course starter at commit `a617ec341f0f968b895e7581d98dbc5ac60e57c1`. Expected fees come from the **Transfer** section of Assignment 2.

- Customer category, amount, source balance and destination balance are independent inputs to the fee calculator.
- Monetary inputs are whole-dollar representatives. Fifty dollars selects the amount-below-100 branch and 100 dollars selects the equality side. Balances of 500 and 1000 select the two sides of each balance condition.
- Each case is selected to execute one independent entry-to-exit path. It calls the real transfer method directly.
- Fees use the Assignment 2 percentages without rounding. Assertions use absolute tolerance `1e-9`.

### Control-flow graph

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

### Basis paths and structural justification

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

## 2. Test cases and results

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

## 4. Execution and coverage evidence

Java 11.0.29, Maven 3.9.9, JUnit 5 and JaCoCo 0.8.11. The targeted and clean full runs produced the same 16 transfer assertion failures, with zero errors or skips. The full run also contains the three passing starter tests. Checkstyle reported zero violations.

```bash
mvn -B checkstyle:check
mvn -B -Dtest=TransferBasisPathTest -Dmaven.test.failure.ignore=true test
mvn -B clean -Dmaven.test.failure.ignore=true test
```

JaCoCo measured the following counters for `calculateTransferFee` in the clean run.

| Metric | Covered | Total | Coverage |
|---|---|---|---|
| Lines | 33 | 33 | 100% |
| Branches | 30 | 30 | 100% |
| Instructions | 111 | 111 | 100% |
| Complexity | 16 | 16 | 100% |

JaCoCo confirms the method-level line and branch coverage. The graph and case-to-path mapping provide the independent-path justification. The [failure log](transfer-failure-log.csv) records the first targeted run and the batch localization window. Each row repeats the same batch timing and must be counted once.
