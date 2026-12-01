# Software Testing 2026: Portfolio — Dispatch Manifest Hub

## Outline of the Software Being Tested

The Dispatch Manifest Hub is a Java 21 Spring Boot REST service for the CampusShop DataHub. It prices carrier manifests using an external tariff service, archives the original request bytes in Amazon S3 and indexes shipments in Amazon DynamoDB. It supports registration, retrieval, carrier listing and deletion. LocalStack provides the local AWS integration environment; Maven builds the service and runs tests.

**Auditable repository:** https://github.com/HARR1S-LIU/Software_Testing_Assessment

## Learning Outcomes

The following sections retain the teacher template’s five learning outcomes and four assessment sub-criteria per outcome. The weights below are my chosen allocation; the template’s default is 20% for each LO. All chosen weights are multiples of 5% and total 100%. Each sub-criterion is self-rated from 0 to 5. The external marking guidance was not supplied with the template, so these are reasoned self-ratings, not official marks. Quiz results are not claimed as evidence.

### 1. Analyze requirements to determine appropriate testing strategies — proposed weight 15%

#### 1.1 Range of requirements, functional requirements, measurable quality attributes, qualitative requirements — self-rating 4/5

Requirements cover pricing, byte integrity, persistence and reliability; exact checks are linked to risk priorities. See [LO1.md](LO1.md) for the full discussion and linked evidence.

#### 1.2 Level of requirements: system, integration and unit — self-rating 4/5

Unit pricing/mapping, MockMvc API and LocalStack system checks address different levels. See [LO1.md](LO1.md) for the full discussion and linked evidence.

#### 1.3 Identifying test approach for chosen attributes — self-rating 4/5

Boundary values, mocks, byte comparison and backing-store assertions match the selected risks. See [LO1.md](LO1.md) for the full discussion and linked evidence.

#### 1.4 Assess the appropriateness of the chosen testing approach — self-rating 3/5

Mock and container strengths are compared, but concurrency and sustained-load behaviour remain untested. See [LO1.md](LO1.md) for the full discussion and linked evidence.

### 2. Design and implement comprehensive test plans with instrumented code — proposed weight 20%

#### 2.1 Construction of the test plan — self-rating 4/5

T01–T10 record inputs, expected outputs, test level and evidence. See [LO2.md](LO2.md) for the full discussion and linked evidence.

#### 2.2 Evaluation of the quality of the test plan — self-rating 4/5

Risk priority and traceability are reviewed against the covered cases and omitted scenarios. See [LO2.md](LO2.md) for the full discussion and linked evidence.

#### 2.3 Instrumentation of the code — self-rating 4/5

Maven Surefire, JaCoCo and diagnostic assertions provide repeatable test and coverage records. See [LO2.md](LO2.md) for the full discussion and linked evidence.

#### 2.4 Evaluation of the instrumentation — self-rating 3/5

The portfolio distinguishes executed coverage from assertion strength; performance telemetry and load measurement are absent. See [LO2.md](LO2.md) for the full discussion and linked evidence.

### 3. Apply a wide variety of testing techniques and compute test coverage and yield according to a variety of criteria — proposed weight 30%

#### 3.1 Range of techniques — self-rating 4/5

Equivalence classes, boundaries, branch tests, fault injection, API lifecycle and byte comparison are exercised. See [LO3.md](LO3.md) for the full discussion and linked evidence.

#### 3.2 Evaluation criteria for the adequacy of testing — self-rating 4/5

Traceability, assertion strength, separate JaCoCo reports and repeatability define adequacy. See [LO3.md](LO3.md) for the full discussion and linked evidence.

#### 3.3 Results of testing — self-rating 5/5

Java 21 local and hosted runs passed 10/10 baseline and 15/15 ST tests; a 15-assertion LocalStack check and Docker dry run passed. See [LO3.md](LO3.md) for the full discussion and linked evidence.

#### 3.4 Evaluation of the results — self-rating 4/5

Initial failures, fixes, separate coverage totals and limits of mocked AWS calls are analysed. See [LO3.md](LO3.md) for the full discussion and linked evidence.

### 4. Evaluate the limitations of a given testing process, using statistical methods where appropriate, and summarise outcomes — proposed weight 15%

#### 4.1 Identifying gaps and omissions in the testing process — self-rating 4/5

Concurrent duplicates, live pagination, cleanup failure, latency and sustained load are named explicitly. See [LO4.md](LO4.md) for the full discussion and linked evidence.

#### 4.2 Identifying target coverage/performance levels for different testing procedures — self-rating 4/5

Clean runs, traceability, selected class coverage, container integration and hosted CI have stated targets. See [LO4.md](LO4.md) for the full discussion and linked evidence.

#### 4.3 Discussing how the testing carried out compares with target levels — self-rating 4/5

Observed test, coverage, LocalStack and CI evidence is compared with the targets without treating pass rate as reliability. See [LO4.md](LO4.md) for the full discussion and linked evidence.

#### 4.4 Discussion of what would be necessary to achieve the target levels — self-rating 3/5

Next tests are specified, but concurrency, live pagination and load evidence have not been collected. See [LO4.md](LO4.md) for the full discussion and linked evidence.

### 5. Conduct reviews, inspections, and design and implement automated testing processes — proposed weight 20%

#### 5.1 Identify and apply review criteria to code and identify issues — self-rating 4/5

Review found tariff-code loss, clock bypass, pagination omission and incomplete deletion; fixes were tested. See [LO5.md](LO5.md) for the full discussion and linked evidence.

#### 5.2 Construct an appropriate CI pipeline for the software — self-rating 4/5

Independent Java 21 baseline and ST jobs run Maven verify and upload Surefire/JaCoCo artifacts. See [LO5.md](LO5.md) for the full discussion and linked evidence.

#### 5.3 Automate some aspects of the testing — self-rating 4/5

JUnit, Mockito, MockMvc, Maven and JaCoCo automate unit, API and coverage checks. See [LO5.md](LO5.md) for the full discussion and linked evidence.

#### 5.4 Demonstrate the CI pipeline functions as expected — self-rating 5/5

Hosted jobs passed on the tested commit; both downloaded artifacts were parsed and checked. See [LO5.md](LO5.md) for the full discussion and linked evidence.

## Proposed grading scheme and self-assessment

The self-rating for each LO is the sum of its four 0–5 sub-criterion scores. Its contribution is `weight × (sub-criterion total ÷ 20)`. This uses the teacher template’s scoring structure while retaining my chosen LO weights.

| LO | Chosen weight | Four sub-criterion ratings | Total /20 | Weighted contribution |
| --- | ---: | --- | ---: | ---: |
| [LO1](LO1.md) | 15% | 1.1: 4/5, 1.2: 4/5, 1.3: 4/5, 1.4: 3/5 | 15/20 | 11.25/100 |
| [LO2](LO2.md) | 20% | 2.1: 4/5, 2.2: 4/5, 2.3: 4/5, 2.4: 3/5 | 15/20 | 15/100 |
| [LO3](LO3.md) | 30% | 3.1: 4/5, 3.2: 4/5, 3.3: 5/5, 3.4: 4/5 | 17/20 | 25.5/100 |
| [LO4](LO4.md) | 15% | 4.1: 4/5, 4.2: 4/5, 4.3: 4/5, 4.4: 3/5 | 15/20 | 11.25/100 |
| [LO5](LO5.md) | 20% | 5.1: 4/5, 5.2: 4/5, 5.3: 4/5, 5.4: 5/5 | 17/20 | 17/100 |
| **Total** | **100%** | **20 criteria** | — | **80/100** |

The earlier 81/100 estimate gave each LO a single informal mark. Applying the template’s twenty 0–5 sub-criteria gives **80/100**. Deductions reflect missing concurrent, live pagination, cleanup-failure and load tests, and limited instrumentation beyond test/coverage reports. A 25/25 passing method count is not a reliability percentage.

## Evidence and limits

The [baseline and ST suites](LO3.md) passed 10/10 and 15/15 methods locally and on Java 21 GitHub Actions. [Hosted evidence](evidence/hosted/46693032396/README.md) includes parsed Surefire and JaCoCo artifacts; [the latest checked run](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46695849420) passed both jobs. A [15-assertion LocalStack check and marker-style Docker dry run](evidence/system-check.md) passed separately. The three initial local ST failures and the corrected results are retained in [verification evidence](evidence/verification-2026-12-01.md). JaCoCo coverage is reported separately for baseline and ST, and mocked AWS coverage does not prove live pagination. The detailed LO files hold the full test plan, findings and limitations.
