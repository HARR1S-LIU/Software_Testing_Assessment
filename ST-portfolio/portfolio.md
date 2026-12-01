# Software Testing 2026: Portfolio

## Outline of the Software Being Tested

I chose my ILP coursework project, the Dispatch Manifest Hub, a Java 21 Spring Boot REST service. It registers carrier manifests, prices parcels using an external tariff service, preserves original JSON in Amazon S3 and indexes shipments in Amazon DynamoDB. It supports retrieval, carrier listing and deletion. LocalStack provides a local AWS environment, and Maven builds and tests the service.

Repository containing the software, tests and supporting documents: https://github.com/HARR1S-LIU/Software_Testing_Assessment

## Learning Outcomes

### 1. Analyze requirements to determine appropriate testing strategies [15%]

For the full analysis, test cases and evidence supporting this outcome, see [LO1.md](LO1.md).

#### 1.1 Range of requirements, functional requirements, measurable quality attributes, qualitative requirements

I analysed registration, pricing, retrieval and deletion alongside accuracy, reliability and maintainability. I prioritised incorrect charges and loss of original manifest bytes because these directly affect the service’s financial and audit records.

#### 1.2 Level of requirements: system, integration and unit

I separated unit checks for pricing and mapping from MockMvc API tests and a LocalStack system check. This let me isolate logic faults while also checking that the running service preserved data across S3 and DynamoDB.

#### 1.3 Identifying test approach for chosen attributes

I matched half-cent boundaries to charge rounding, mocked tariff responses to HTTP failure handling, and byte comparisons to archive integrity. These choices connect each test technique to an observable requirement.

#### 1.4 Assess the appropriateness of the chosen testing approach

I evaluated the strengths of fast, controlled tests against their limited realism. LocalStack reduced the storage-integration gap, but neither mocks nor one successful system scenario establish behaviour under concurrency or sustained load.

### 2. Design and implement comprehensive test plans with instrumented code [20%]

For the full analysis, test cases and evidence supporting this outcome, see [LO2.md](LO2.md).

#### 2.1 Construction of the test plan

I organised T01–T10 around inputs, expected responses, side effects and risk. Fixed tariff fixtures and an injected clock make the checks repeatable; separate baseline and ST suites make the new testing work identifiable.

#### 2.2 Evaluation of the quality of the test plan

I assessed the plan through requirement traceability and the strength of its expected results. It covers important success and failure paths, but broader invalid-input side effects, concurrent duplicates and live pagination still need cases.

#### 2.3 Instrumentation of the code

I used Surefire reports and JaCoCo instrumentation to record execution and coverage. Tests also inspect returned values and stored bytes; the fixed clock supports precise timestamp assertions. Additional contextual logging remains a proposed improvement.

#### 2.4 Evaluation of the instrumentation

I found that reports locate failures and unexecuted code, while value and state assertions determine correctness. Coverage alone cannot establish assertion quality. I have not measured latency or load, so the instrumentation provides no performance evidence.

### 3. Apply a wide variety of testing techniques and compute test coverage and yield according to a variety of criteria [30%]

For the full analysis, test cases and evidence supporting this outcome, see [LO3.md](LO3.md).

#### 3.1 Range of techniques

I applied equivalence classes, rounding boundaries, decision coverage, fault injection and lifecycle tests. Byte comparisons check archive preservation; mocked DynamoDB pages exercise ordering and pagination without depending on a live AWS service.

#### 3.2 Evaluation criteria for the adequacy of testing

I judged adequacy using T01–T10 traceability, meaningful assertions, repeatability and separate line/branch reports. I treated coverage as evidence of execution, not proof that an expected result is correct.

#### 3.3 Results of testing

I obtained 10/10 baseline and 15/15 ST passes locally and in Java 21 CI, with no skips. Separate evidence records 15 LocalStack assertions and the Docker build/save/load dry run. LO3 retains the report details.

#### 3.4 Evaluation of the results

I used three initial ST failures to expose missing tariff-code preservation, pagination and archive deletion. After fixes, both suites passed. ST DynamoDB coverage reached 75/75 lines and 6/8 branches under mocks; live pagination remains unverified.

### 4. Evaluate the limitations of a given testing process, using statistical methods where appropriate, and summarise outcomes [15%]

For the full analysis, test cases and evidence supporting this outcome, see [LO4.md](LO4.md).

#### 4.1 Identifying gaps and omissions in the testing process

I identified missing concurrent duplicate requests, live multi-page queries, cleanup-failure tests and sustained load. The in-memory API tests and one LocalStack scenario cannot cover every deployment or network condition.

#### 4.2 Identifying target coverage/performance levels for different testing procedures

I set targets for clean runs without skips, requirement traceability, at least 80% line and 70% branch coverage in selected classes, one storage-backed scenario, and two hosted jobs with retained reports.

#### 4.3 Discussing how the testing carried out compares with target levels

I compared the results with those targets: selected repository coverage, system checks and hosted automation met the stated criteria. I did not infer a production failure probability from the 25 passing methods because the fixtures are not a statistical sample.

#### 4.4 Discussion of what would be necessary to achieve the target levels

I proposed a live multi-page query, simultaneous duplicate submissions and archive-cleanup fault injection to close specific gaps. Latency and sustained-load measurements would require a defined workload before useful performance targets could be assessed.

### 5. Conduct reviews, inspections, and design and implement automated testing processes [20%]

For the full analysis, test cases and evidence supporting this outcome, see [LO5.md](LO5.md).

#### 5.1 Identify and apply review criteria to code and identify issues

I reviewed mapping, registration, queries and their tests for correctness, failure handling and testability. I corrected tariff-code loss, clock bypass, first-page-only listing and incomplete deletion, and strengthened assertions that previously failed to check values.

#### 5.2 Construct an appropriate CI pipeline for the software

I configured separate baseline and ST GitHub Actions jobs on Java 21. Each runs Maven verify on pushes and pull requests, and uploads Surefire and JaCoCo outputs even when testing fails.

#### 5.3 Automate some aspects of the testing

I automated the 25-method suite with JUnit, Mockito and MockMvc, plus coverage generation through Maven. The system-check script automates API and backing-store assertions; the hosted workflow itself does not run Docker/LocalStack.

#### 5.4 Demonstrate the CI pipeline functions as expected

I verified both hosted jobs and downloaded their artifacts. Surefire confirmed 10 and 15 passing methods, and JaCoCo XML/CSV totals agreed. LO5 links the runs and evidence; no hosted failure/recovery demonstration is claimed.

## Self-assessment

I propose weights of 15%, 20%, 30%, 15% and 20%. Each is a multiple of 5%, and together they total 100%. I give testing and interpretation the largest share, with planning and review/automation next. I rate each of the teacher template’s four sub-criteria per LO on its 0–5 scale. The weighted contribution is `LO weight × (sum of four ratings ÷ 20)`. These are my reasoned self-ratings; the template refers to separate marking guidance that is not included here.

| LO | Weight | Sub-criteria 1 / 2 / 3 / 4 (each /5) | Total /20 | Weighted marks |
| --- | ---: | --- | ---: | ---: |
| LO1 | 15% | 4 / 4 / 4 / 3 | 15 | 11.25 |
| LO2 | 20% | 4 / 4 / 4 / 3 | 15 | 15 |
| LO3 | 30% | 4 / 4 / 5 / 4 | 17 | 25.5 |
| LO4 | 15% | 4 / 4 / 4 / 3 | 15 | 11.25 |
| LO5 | 20% | 4 / 4 / 4 / 5 | 17 | 17 |
| **Total** | **100%** | | | **80/100** |

I award the strongest ratings to the documented test results and demonstrated CI operation. I deduct marks for limited assessment of realism, instrumentation without performance measurements, and proposed tests that have not yet been run. The [LO4 evaluation](LO4.md) explains those limits. I do not use quiz performance as evidence.

## Supporting evidence

[Local failures and corrected Java 21 results](evidence/verification-2026-12-01.md), [downloaded hosted reports](evidence/hosted/46693032396/README.md), and [LocalStack and Docker checks](evidence/system-check.md) support the claims above. Baseline coverage is 211/361 lines and 24/32 branches; ST coverage is 199/361 lines and 21/32 branches. The two suite percentages are reported separately.
