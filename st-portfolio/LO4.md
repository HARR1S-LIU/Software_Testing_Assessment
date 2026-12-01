# LO4 — Evaluate the Limitations of the Testing Process

This evaluation compares the observed [LO3 results](LO3.md) with targets set for this Software Testing programme. The targets are our assessment criteria, not thresholds stated in the CW2 specification.

## 4.1 Gaps and Omissions

A container-level run with the external tariff service and LocalStack passed 15 live assertions using a temporary runtime image. A subsequent marker-style dry run passed the multistage Dockerfile build, image save/load, health, P3 registration and P7 lookup. Mocked DynamoDB tests cover repository code; the 15-assertion live check verified one DynamoDB item and S3 object, but not a multi-page live query. Other gaps are concurrent duplicate submissions, cleanup when archive removal also fails, broader validation side-effect checks, network latency and sustained load. The MockMvc lifecycle uses in-memory stores; the live checks reduce that deployment gap but do not test concurrency or live pagination.

## 4.2 Target Levels

| Criterion | Target |
| --- | --- |
| Executed suite | All implemented methods pass with no skips in clean baseline and ST runs. |
| Traceability | T01–T10 each have an observed outcome; high-risk cases check values and side effects. |
| Coverage | At least 80% line and 70% branch coverage for selected business logic and repository code, with per-class denominators reported. |
| External integration | At least one container run checks API response, original S3 bytes and DynamoDB item together. |
| Automation | Both CI jobs run on a hosted commit and retain Surefire and JaCoCo artifacts. |

## 4.3 Comparison to Targets

The clean-run target was met locally: 10/10 baseline and 15/15 ST methods passed, with no skips. Selected business logic classes exceed 80% line coverage in the baseline report. The ST report shows `DynamoShipmentRepository` at 77/77 lines (100%) and 10/14 branches (71.4%), meeting the numerical target with mocked AWS responses. `ShipmentQueryService` has only 1/2 branches in the baseline report. T01–T09 have at least partial observations; T10 passed 15 live assertions. The marker-style image build/save/load dry run also passed, strengthening the external-integration evidence. Hosted automation is unverified because the workflow is absent from the linked repository and the connected account has pull-only access.

The separate profile reports cannot be summed into a combined coverage percentage. A 25/25 passing method count describes this selected suite only and is not a reliable estimate of the defect rate in production.

## 4.4 Achieving Targets

Add a live multi-page carrier query and a concurrent duplicate test. A cleanup-failure test would cover another remaining branch. After the workflow is committed by an account with push access, inspect the hosted jobs and artifacts and record the exact run URL and outcome. Any failure should be retained as evidence, investigated and followed by a repeat run.

The live check also found and resolved a deletion defect: 204 removed the indexed shipment but retained its S3 manifest. A regression test and repeated 15-assertion LocalStack run now confirm both stores are cleared. See [system-check evidence](evidence/system-check.md).
