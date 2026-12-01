# Java 21 local and hosted verification — 1 December 2026

Source/workflow commit: `7c9b03038791636a6e2deafa32d4cd35574994dd`. A later documentation commit records this evidence.

## Local test verification

Java: Oracle JDK 21.0.5. Maven commands: `mvn clean verify` and `mvn -Pst-tests clean verify`. `JAVA_HOME` selected JDK 21; `MAVEN_OPTS` selected an isolated writable dependency cache because the default cache was protected.

| Run | Methods executed | Failures | Errors | Skips |
| --- | --- | --- | --- | --- |
| Initial baseline | 10 | 0 | 0 | 0 |
| Initial ST | 15 | 3 | 0 | 0 |
| Corrected baseline | 10 | 0 | 0 | 0 |
| Corrected ST | 15 | 0 | 0 | 0 |

[Initial ST reports](local-java21/st-initial/surefire-reports/) show missing UNRATED tariff code, missing second query page and missing archive removal. Corrected reports: [baseline](local-java21/baseline/surefire-reports/) and [ST](local-java21/st/surefire-reports/). Full HTML, XML and CSV coverage: [baseline](local-java21/baseline/jacoco/index.html) and [ST](local-java21/st/jacoco/index.html). Maven logs are beside each report directory.

## Coverage inspection

Baseline: 211/361 lines (58.45%), 24/32 branches (75.00%). ST: 199/361 lines (55.12%), 21/32 branches (65.63%). ST DynamoDB: 75/75 lines and 6/8 branches; ST REST tariff client: 14/14 lines. Mocked AWS coverage does not establish live integration. The two suite percentages must not be summed.

## Hosted CI check

Hosted CI is verified: [Actions run 46693032396](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396) passed both jobs at commit `c923f927e4a0fa4abc999415ec5d9a6169f8902a` on Eclipse Temurin Java 21.0.13.1. Downloaded Surefire reports confirm 10/10 baseline and 15/15 ST methods, with zero failures, errors or skips. Both artifacts contain Surefire XML/text plus JaCoCo HTML, XML, CSV and execution data; the XML and CSV coverage totals agree. See [hosted evidence](hosted/46693032396/README.md).

Historical push rejection: `refusing to allow a Personal Access Token to create or update workflow .github/workflows/tests.yml without workflow scope`. Resolved with the user-provided SSH key; the existing commits were pushed successfully. No hosted test failure was involved.

Actions run URL: https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396. Baseline hosted status: success (10 tests). ST hosted status: success (15 tests). Both artifacts were downloaded and inspected; metadata, job logs, original artifact ZIPs and an inspection summary are retained under `hosted/46693032396/`. The first hosted attempt passed; no hosted rerun was necessary.

## Changes and preserved work

Preserved the remote README update by fast-forwarding to `47030f1c7d3acadf60048fc4049c9be2c127f972`. Added the transferred ST tests and portfolio, separate Java 21 workflow jobs with always-uploaded reports, and Maven test profile/JaCoCo wiring. Restored tariff-code preservation, injected-clock use, pagination and deletion of the archive. Strengthened existing assertions without adding test methods. Corrected LO4's stale 24/24 to 25/25. Generated target directories, Docker image tar files and credentials are excluded.

The prior Java 27, 15-assertion LocalStack and marker-style Docker evidence remains historical and was not rerun here. No hosted failure/success is fabricated.
