# Software Testing Portfolio 2026/27 — Dispatch Manifest Hub

## Project overview

The Dispatch Manifest Hub is a Java Spring Boot REST service for the CampusShop DataHub. It registers carrier manifests, prices parcels through an external tariff service, archives the original JSON in S3, and indexes shipments in DynamoDB. The original ten CW2 test methods remain in `src/test/java`; the fifteen new Software Testing methods are in `ST-test/src/test/java`. The project targets Java 21. Earlier evidence used Java 27; this transferred checkout was reverified on Java 21.0.5 on 1 December 2026.

**Tech stack:** Java 21; Spring Boot REST API; Amazon S3 for original manifest storage; Amazon DynamoDB for shipment indexing and queries; LocalStack for local AWS integration tests; Maven for builds, tests and JaCoCo reports.

**Repository:** https://github.com/HARR1S-LIU/Software_Testing_Assessment.git

## Learning outcomes

### LO1 — Requirements and testing strategy

[LO1](LO1.md) analyses functional requirements for registration, pricing, evidence preservation, queries and deletion, alongside correctness, reliability, interoperability and maintainability. Financial errors, changed archive bytes and failed-write cleanup receive highest priority. Unit tests isolate arithmetic and mapping; mocked service and HTTP tests target failure branches; MockMvc tests exercise the API; a live LocalStack run checked one registration and deletion through a temporary runtime image. Each level answers a different question and has limits.

### LO2 — Test plan and instrumentation

[LO2](LO2.md) defines T01–T10 with inputs, expected outcomes, test level and evidence. Fixed manifests, tariff fixtures and an injected clock support repeatable results. The plan calls for contextual logs, response and backing-store assertions, and JaCoCo coverage. Its principal limitations are reliance on deterministic fixtures and mocks, with LocalStack, concurrency and sustained load requiring further evidence.

### LO3 — Techniques, coverage and results

[LO3](LO3.md) applies boundary values, equivalence classes, branch tests, fault injection, byte comparison and lifecycle testing. A fresh local Maven run on 1 December 2026 passed **10/10 existing CW2 tests** and **15/15 new ST tests**, with no failures, errors or skips. The new tests check half-up rounding and rated/unrated mapping; existing tests were repaired and strengthened to check archived bytes, retrieved content and the injected clock. The tariff HTTP client and mocked DynamoDB pagination now have direct tests. A live LocalStack check passed 15 assertions after fixing a 204 deletion that left the S3 object behind. A subsequent marker-style dry run passed the Dockerfile build, image save/load, health, registration and carrier lookup checks.

### LO4 — Limitations and target comparison

[LO4](LO4.md) sets explicit targets for requirements, clean test runs, selected line and branch coverage, failure handling and a container-backed check. The current implemented suites meet the clean-run target. They have observations for T01–T10, including a 15-assertion live container scenario and a passing marker-style image save/load dry run. JaCoCo was measured per suite: baseline registration 42/44 lines and 2/2 branches; ST tariff client 14/14 lines, while DynamoDB is 75/75 lines and 6/8 branches under mocks. Mock fidelity, concurrent duplicates, live pagination and network behaviour remain material gaps. The hosted automation target is now met; both jobs and their artifacts were checked in [run 46693032396](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396).

### LO5 — Review and automated testing

[LO5](LO5.md) records confirmed review findings: UNRATED parcels lost their tariff code, registration bypassed the injected clock, some boolean assertions were ineffective, and one test fixture disagreed with its expected charge. These were fixed and covered by tests. A later live check also found and resolved a deletion path that left the S3 object behind. The workflow in `.github/workflows/tests.yml` has separate baseline and ST jobs, each running Maven verify and retaining Surefire and JaCoCo reports. Hosted CI is verified: [Actions run 46693032396](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396) passed both jobs at commit `c923f927e4a0fa4abc999415ec5d9a6169f8902a` on Eclipse Temurin Java 21.0.13.1. Downloaded Surefire reports confirm 10/10 baseline and 15/15 ST methods, with zero failures, errors or skips. Both artifacts contain Surefire XML/text plus JaCoCo HTML, XML, CSV and execution data; the XML and CSV coverage totals agree. See [hosted evidence](evidence/hosted/46693032396/README.md).

## Proposed grading scheme and self-assessment

This is a proposed allocation for this portfolio, not an official marking rubric. Each learning-outcome weight is a multiple of 5%, and the five weights total 100%. The self-awarded marks are evidence-based estimates, not a predicted examiner grade.

| Learning outcome | Proposed weight | Self-awarded marks | Evidence and reason for deduction |
| --- | ---: | ---: | --- |
| [LO1 — Strategy](LO1.md) | 15% | 12/15 | Requirements, risk priorities and test levels are explained; concurrent and live operational risks are only partly addressed. |
| [LO2 — Test plan](LO2.md) | 20% | 16/20 | T01–T10 trace inputs, expected results and evidence; fixtures and checks are repeatable, but some side-effect and load scenarios are missing. |
| [LO3 — Testing and results](LO3.md) | 30% | 25/30 | 25/25 local and hosted tests pass, with separate JaCoCo reports and a 15-assertion LocalStack check; coverage and live breadth remain limited. |
| [LO4 — Evaluation](LO4.md) | 15% | 11/15 | Targets are compared with results and gaps are acknowledged; live pagination, concurrency and cleanup-failure behaviour are untested. |
| [LO5 — Review and automation](LO5.md) | 20% | 17/20 | Confirmed defects were fixed and both Java 21 CI jobs retained reports; no hosted failure/recovery demonstration or sustained-load automation was performed. |
| **Total** | **100%** | **81/100** | **Strong, reproducible evidence with clearly stated remaining risks.** |

The weight gives the largest share to LO3 because executing and interpreting tests is the core of this Software Testing portfolio. LO2 and LO5 each receive 20% for traceable planning and review/automation. LO1 and LO4 each receive 15% for strategy and critical evaluation. The self-grade totals 12 + 16 + 25 + 11 + 17 = **81/100**. It does not treat 25 passing methods as a reliability percentage; the deductions reflect the specific limitations recorded in [LO4](LO4.md).

## Evidence and limits

Run baseline tests with `mvn clean verify` and ST additions with `mvn -Pst-tests clean verify`. Each run writes generated classes and reports under `target/`, which is ignored by Git and can be regenerated. Earlier local evidence used cached dependencies and Java 27. The fresh runs used Java 21.0.5 and an isolated Maven cache; the CI workflow specifies Temurin Java 21. Coverage figures are reported separately for each suite in LO3. The 15-assertion LocalStack check and passing marker-style Docker dry run are recorded in [system evidence](evidence/system-check.md). Hosted CI is verified: [Actions run 46693032396](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396) passed both jobs at commit `c923f927e4a0fa4abc999415ec5d9a6169f8902a` on Eclipse Temurin Java 21.0.13.1. Downloaded Surefire reports confirm 10/10 baseline and 15/15 ST methods, with zero failures, errors or skips. Both artifacts contain Surefire XML/text plus JaCoCo HTML, XML, CSV and execution data; the XML and CSV coverage totals agree. See [hosted evidence](evidence/hosted/46693032396/README.md). There is no useful fixed test-count threshold.

## Fresh verification of the transferred checkout

On 1 December 2026, Java 21.0.5 verification passed **25/25 methods (10 baseline + 15 ST)** after restoring missing production fixes. The initial ST run had three failures, retained alongside corrected Surefire and full JaCoCo reports in [verification evidence](evidence/verification-2026-12-01.md). Whole-project line/branch coverage is 58.45%/75.00% for baseline and 55.12%/65.63% for ST, reported separately. The earlier Docker and LocalStack evidence was preserved, not rerun.
