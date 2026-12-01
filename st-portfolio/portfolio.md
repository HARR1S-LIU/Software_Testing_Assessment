# Software Testing Portfolio 2026/27 — Dispatch Manifest Hub

## Project overview

The Dispatch Manifest Hub is a Java Spring Boot REST service for the CampusShop DataHub. It registers carrier manifests, prices parcels through an external tariff service, archives the original JSON in S3, and indexes shipments in DynamoDB. The original ten CW2 test methods remain in `src/test/java`; the fifteen new Software Testing methods are in `ST-test/src/test/java`. The project targets Java 21 and was tested locally on Java 27.

**Repository:** https://github.com/HARR1S-LIU/Software_Testing_Assessment.git

## Learning outcomes

### LO1 — Requirements and testing strategy

[LO1](LO1.md) analyses functional requirements for registration, pricing, evidence preservation, queries and deletion, alongside correctness, reliability, interoperability and maintainability. Financial errors, changed archive bytes and failed-write cleanup receive highest priority. Unit tests isolate arithmetic and mapping; mocked service and HTTP tests target failure branches; MockMvc tests exercise the API; a live LocalStack run checked one registration and deletion through a temporary runtime image. Each level answers a different question and has limits.

### LO2 — Test plan and instrumentation

[LO2](LO2.md) defines T01–T10 with inputs, expected outcomes, test level and evidence. Fixed manifests, tariff fixtures and an injected clock support repeatable results. The plan calls for contextual logs, response and backing-store assertions, and JaCoCo coverage. Its principal limitations are reliance on deterministic fixtures and mocks, with LocalStack, concurrency and sustained load requiring further evidence.

### LO3 — Techniques, coverage and results

[LO3](LO3.md) applies boundary values, equivalence classes, branch tests, fault injection, byte comparison and lifecycle testing. A fresh local Maven run on 1 December 2026 passed **10/10 existing CW2 tests** and **15/15 new ST tests**, with no failures, errors or skips. The new tests check half-up rounding and rated/unrated mapping; existing tests were repaired and strengthened to check archived bytes, retrieved content and the injected clock. The tariff HTTP client and mocked DynamoDB pagination now have direct tests. A live LocalStack check passed 15 assertions after fixing a 204 deletion that left the S3 object behind. A subsequent marker-style dry run passed the Dockerfile build, image save/load, health, registration and carrier lookup checks.

### LO4 — Limitations and target comparison

[LO4](LO4.md) sets explicit targets for requirements, clean test runs, selected line and branch coverage, failure handling and a container-backed check. The current implemented suites meet the clean-run target. They have observations for T01–T10, including a 15-assertion live container scenario and a passing marker-style image save/load dry run. JaCoCo was measured per suite: baseline registration 42/44 lines and 2/2 branches; ST tariff client 14/14 lines, while DynamoDB is 77/77 lines and 10/14 branches under mocks. Mock fidelity, concurrent duplicates, live pagination and network behaviour remain material gaps. Hosted CI remains unverified.

### LO5 — Review and automated testing

[LO5](LO5.md) records confirmed review findings: UNRATED parcels lost their tariff code, registration bypassed the injected clock, some boolean assertions were ineffective, and one test fixture disagreed with its expected charge. These were fixed and covered by tests. A later live check also found and resolved a deletion path that left the S3 object behind. The workflow in `.github/workflows/tests.yml` has separate baseline and ST jobs, each running Maven verify and retaining Surefire and JaCoCo reports. **Hosted CI has not run**: the linked GitHub repository does not yet contain this workflow on its default branch, and the connected account has read-only access. Both workflow commands passed locally (10/10 baseline, 15/15 ST), but hosted success and artifacts remain to be verified after the workflow is committed.

## Evidence and limits

Run baseline tests with `mvn clean verify` and ST additions with `mvn -Pst-tests clean verify`. Each run writes generated classes and reports under `target/`, which is ignored by Git and can be regenerated. The local runs used cached dependencies and Java 27; the CI workflow specifies Java 21. Coverage figures are reported separately for each suite in LO3. The 15-assertion LocalStack check and passing marker-style Docker dry run are recorded in [system evidence](evidence/system-check.md). No hosted CI outcome is claimed because the workflow is absent from the linked repository and the connected account lacks push access. There is no useful fixed test-count threshold.
