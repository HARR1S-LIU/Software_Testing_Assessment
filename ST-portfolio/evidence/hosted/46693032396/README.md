# Hosted CI artifact inspection — 1 December 2026

Run: [46693032396](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396)  
Tested commit: `c923f927e4a0fa4abc999415ec5d9a6169f8902a`  
Conclusion: **success**, attempt 1. Both jobs ran on Ubuntu with Eclipse Temurin Java 21.0.13.1, confirmed by Surefire JVM properties and setup logs.

| Job | Tests | Failures | Errors | Skips | Line coverage | Branch coverage |
| --- | --- | --- | --- | --- | --- | --- |
| baseline | 10 | 0 | 0 | 0 | 211/361 (58.45%) | 24/32 (75.00%) |
| st | 15 | 0 | 0 | 0 | 199/361 (55.12%) | 21/32 (65.63%) |

The total is 25 methods, not 24. Coverage percentages are separate, not additive. ST DynamoDB: 75/75 lines and 6/8 branches. ST REST tariff client: 14/14 lines. These values match the corrected local Java 21 run.

## Artifact checks

- [baseline-reports](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396/artifacts/15512097807): 128 files, 421718 downloaded bytes; SHA-256 `6f1a3a7d2a1cb6ca7d1f59bb5a7629bbe0fbd85edb8d22fce3a36106ce48382e`. Retained locally as [baseline-reports.zip](baseline-reports.zip).
- [st-reports](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396/artifacts/15511336957): 134 files, 435938 downloaded bytes; SHA-256 `5d18c046de96a4df33cd184de504587504e35db731e7510562b830a5a4d8924c`. Retained locally as [st-reports.zip](st-reports.zip).

Both downloads contain Surefire XML and text, JaCoCo HTML including the project index, JaCoCo XML/CSV and `jacoco.exec`. All suite XML files were parsed to sum tests, failures, errors and skips. The Java specification version is 21. JaCoCo line, branch, instruction and method counts in CSV agree with XML. HTML identifies the correct project. Full per-class coverage and JVM properties are retained in [inspection.json](inspection.json).

[run.json](run.json), [jobs.json](jobs.json) and [artifacts.json](artifacts.json) retain GitHub metadata. `baseline.log` and `st.log` retain job logs. Uploaded artifacts have 90-day retention; the original ZIPs are also committed here for durable evidence.

## Failure history and scope

An earlier HTTPS push was rejected for missing token workflow scope; SSH resolved publication. The initial local ST run executed 15 methods with three failures; those failure reports and corrected reports are retained under `../../local-java21/`. Both hosted jobs passed on their first attempt. No hosted failure or red/green demonstration is claimed.

Docker/LocalStack historical checks were not rerun by these jobs. This report covers Maven baseline and ST verification only. A subsequent documentation-only commit records this observed run and updates the portfolio PDF; this tested commit is its code/workflow ancestor.
