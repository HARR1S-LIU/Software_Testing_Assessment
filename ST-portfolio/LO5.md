# LO5 — Reviews, Inspections and Test Automation

This section records code review findings and distinguishes local automation from a hosted CI outcome. The reviewed files and tests are in the ILP-CW2 project.

## 5.1 Code Review

I inspected `ShipmentRegistrationService.register`, `ManifestMapper.toParcelCharge`, `DynamoShipmentRepository` and their tests against correctness, failure handling, observability and testability criteria.

| Confirmed finding | Consequence | Change and verification |
| --- | --- | --- |
| UNRATED mapping set `tariffCode` to null. | The response lost the original code needed to diagnose the unpriced parcel. | Preserve `parcel.tariffCode()`; new mapper test checks it. |
| Registration used `Clock.systemUTC()` instead of the injected `Clock`. | Timestamp assertions were nondeterministic. | Use `clock.instant()`; existing service test now checks the fixed instant. |
| Unrated test used `assertThat(boolean)` without `.isTrue()`; another fixture's weight disagreed with its expected charge. | Passing tests could conceal a defect or fail for the wrong reason. | Assert actual fields and correct the fixture; both suites pass. |
| Carrier listing read only one DynamoDB query page. | A busy carrier could have missing shipments. | Follow `lastEvaluatedKey` and sort the complete result; ST test uses two pages out of date order. |
| Deletion returned 204 but left the S3 object. | Response contradicted the documented delete-both policy. | Remove the archive using the stored key; unit test and live LocalStack check confirm both removals. |

The live check verified one S3/DynamoDB registration and deletion. Concurrent duplicate handling and live pagination remain unresolved inspection risks in LO4.

## 5.2 CI Pipeline Construction

`.github/workflows/tests.yml` defines two independent GitHub Actions jobs on push and pull request. Both use JDK 21 and Maven. The baseline job runs `mvn -B clean verify`; the ST job runs `mvn -B -Pst-tests clean verify`. Each retains Surefire reports and JaCoCo output even if tests fail. Separating the jobs makes the original CW2 suite and the new ST work individually visible.

Hosted CI is verified: [Actions run 46693032396](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396) passed both jobs at commit `c923f927e4a0fa4abc999415ec5d9a6169f8902a` on Eclipse Temurin Java 21.0.13.1. Downloaded Surefire reports confirm 10/10 baseline and 15/15 ST methods, with zero failures, errors or skips. Both artifacts contain Surefire XML/text plus JaCoCo HTML, XML, CSV and execution data; the XML and CSV coverage totals agree. See [hosted evidence](evidence/hosted/46693032396/README.md).

## 5.3 Test Automation

JUnit 5, Mockito, MockMvc, Maven Surefire and JaCoCo automate both local suites. On 1 December 2026, clean local verification passed 10/10 baseline and 15/15 ST methods with no failures, errors or skips; [evidence](evidence/) holds the separate Surefire summaries and JaCoCo CSVs. The ST suite uses a mock HTTP server for tariff responses and mocked DynamoDB pages, so it is deterministic and independent of Docker.

A real failing run was observed during development when the charge test fixture's weight disagreed with its expected value; the mismatch was fixed and the suite then passed. The pagination test also exposed a first-page-only implementation, which was corrected. The first hosted run passed both jobs. No hosted failure or rerun occurred; the retained three-failure ST run is local evidence, not a hosted red/green demonstration.

The live LocalStack check in [system evidence](evidence/system-check.md) found the deletion defect and passed all 15 assertions after the fix. A later marker-style dry run passed the Dockerfile build, image save/load, health, P3 registration and P7 lookup. Both hosted CI jobs and their uploaded reports are now verified; these CI jobs do not rerun the Docker/LocalStack checks.

## 5.4 Demonstration that the CI pipeline functions as expected

The transferred checkout omitted the Maven profile, JaCoCo setup, workflow and previously described production fixes. These have been restored and verified on Java 21.0.5. The ST directory is now spelled `ST-test` for case-sensitive hosted runners. The initial ST failures and corrected 25-method result are retained in [verification evidence](evidence/verification-2026-12-01.md). The baseline fixture already used the correct weight in this transfer; only its misleading arithmetic comment needed correction. Existing Boolean assertions now check values, the injected clock is asserted and archived response bytes are compared.

The hosted run at [commit `73c9288`](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46695849420) completed with both Java 21 jobs successful after the case-sensitive directory rename. The earlier downloaded run at [commit `c923f92`](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396) supplied parsed Surefire and JaCoCo artifacts: 10/10 baseline and 15/15 ST methods, with zero failures, errors and skips. Both artifacts contained the expected reports; CSV and XML coverage totals agreed. No hosted failure or rerun occurred.

The hosted run at [commit `73c9288`](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46695849420) completed with both Java 21 jobs successful after the case-sensitive directory rename. The earlier downloaded run at [commit `c923f92`](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396) supplied parsed Surefire and JaCoCo artifacts: 10/10 baseline and 15/15 ST methods, with zero failures, errors and skips. Both artifacts contained the expected reports; CSV and XML coverage totals agreed. No hosted failure or rerun occurred.

The hosted run at [commit `73c9288`](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46695849420) completed with both Java 21 jobs successful after the case-sensitive directory rename. The earlier downloaded run at [commit `c923f92`](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396) supplied parsed Surefire and JaCoCo artifacts: 10/10 baseline and 15/15 ST methods, with zero failures, errors and skips. Both artifacts contained the expected reports; CSV and XML coverage totals agreed. No hosted failure or rerun occurred.

The earlier HTTPS push rejection was resolved by authenticating with the user-provided SSH key and switching the repository remote to SSH. No token or private key was committed. The publication rejection was an authentication limitation, not a failing CI job.
