# LO3 — Testing Techniques, Coverage and Results

The test programme uses the [LO2 cases](LO2.md) as its traceability list. The original CW2 suite remains in `src/test/java`; the Software Testing additions run separately from `ST-test/src/test/java`. Earlier runs used Java 27 and cached Maven dependencies. This transferred checkout was reverified on 1 December 2026 using Java 21.0.5 and an isolated Maven cache.

## 3.1 Range of Techniques

| Technique | Executable evidence | LO2 cases |
| --- | --- | --- |
| Equivalence classes and boundaries | Charge values on either side of a half-cent; valid and invalid manifest input classes | T01, T05 |
| Decision and branch testing | RATED/UNRATED parcels, duplicate rejection, failed repository write and cleanup | T02, T04, T07 |
| Controlled HTTP responses | `MockRestServiceServer` returns tariff 200, 404 and 5xx responses | T03 |
| Byte comparison and lifecycle testing | MockMvc registration, retrieval, listing, archive retrieval and deletion; original bytes compared with retrieved bytes | T06, T08 |
| Repository fault and pagination testing | Mockito returns two DynamoDB query pages out of date order; other tests check attribute types, primary key, missing item and manifest index | T09 |
| Container system test | Live API plus LocalStack S3 and DynamoDB checks passed using a temporary runtime image; a later marker-style Dockerfile build/save/load dry run also passed | T10 |

The methods test different failure mechanisms; the count is not itself an adequacy measure. Existing tests were strengthened so boolean assertions check the claimed value, retrieved archive bytes are compared, and the fixed clock is asserted.

## 3.2 Adequacy Criteria

I assessed the suite using requirement traceability, strength of each assertion, line and branch coverage, and repeatability. A case counts as complete only when its expected response and required side effects are checked. JaCoCo measures executed lines and branches, but cannot show whether the expected value is correct. The baseline and ST profiles produce separate reports; their percentages are not added together. I also retained the failing test-data and pagination observations that led to fixes, rather than reporting only the final green run.

## 3.3 Testing Results

`mvn -o clean verify` passed **10/10 baseline methods** and `mvn -o -Pst-tests clean verify` passed **15/15 ST methods** on 1 December 2026. Both had 0 failures, 0 errors and 0 skips. The `-o` option used cached dependencies because this environment restricts network access. The test reports and JaCoCo CSVs are in [evidence](evidence/).

| Case | Observed result |
| --- | --- |
| T01 | Pass: exact reference charge and half-up boundary examples. |
| T02 | Pass for rated/unrated mapper fields and service totals; additional mixed-parcel variants would strengthen it. |
| T03 | Pass: real REST client maps a 200 tariff and returns empty for 404 and 5xx. |
| T04 | Pass: service and API duplicate tests; service test verifies no archive or index write. |
| T05 | Pass for malformed and selected invalid requests; the ST case verifies no shipment item for an invalid manifest. Not every invalid class has a store assertion. |
| T06 | Pass in-memory and live: retrieved API and S3 bytes equal submitted bytes, including unknown fields. |
| T07 | Pass: forced index failure removes the captured archive key. Cleanup failure remains untested. |
| T08 | Pass for in-memory lifecycle statuses, retrieved key, listing and post-delete 404. Additional field-by-field checks remain useful. |
| T09 | Pass with mocked DynamoDB pages, ordering, attribute types and keys. LocalStack not checked. |
| T10 | Pass for 15 live API/LocalStack assertions using a temporary runtime image; the subsequent Dockerfile build/save/load dry run also passed its health, P3 and P7 checks. |

Fresh Java 21 JaCoCo results (covered/total; separate suites):

| Class | Baseline | ST suite |
| --- | --- | --- |
| `ShipmentRegistrationService` | 42/44 lines; 2/2 branches | 9/44 lines; 0/2 branches |
| `ShipmentQueryService` | 24/24 lines; no branches | 11/24 lines; no branches |
| `ManifestReader` | 13/13 lines; 2/2 branches | 12/13 lines; 1/2 branches |
| `ManifestMapper` | 35/41 lines; 12/12 branches | 20/41 lines; 12/12 branches |
| `ChargeCalculator` | 5/5 lines; no branches | 5/5 lines; no branches |
| `RestTariffClient` | 0/14 lines; no branches | 14/14 lines; no branches |
| `DynamoShipmentRepository` | 0/75 lines; 0/8 branches | 75/75 lines; 6/8 branches |

Whole-project baseline coverage: 211/361 lines (58.45%) and 24/32 branches (75.00%). ST coverage: 199/361 lines (55.12%) and 21/32 branches (65.63%). These percentages are not combined. Different source implementations change the denominators from the earlier Java 27 evidence.

The ST coverage for DynamoDB is from mocked AWS SDK calls. A separate LocalStack system check validated one live item and S3 object; the coverage percentage itself does not prove that integration.

## 3.4 Results Evaluation

Tests and review revealed five concrete issues: the UNRATED mapper dropped the tariff code; registration ignored its injected clock; an existing test had assertions without a terminal condition and a mismatched charge fixture; carrier listing returned only the first DynamoDB query page; and deletion returned 204 while leaving the S3 object behind. The mapper, clock, pagination and deletion findings were production-code defects. The assertion and fixture findings were test defects. All were corrected and the two suites passed afterward.

The strongest evidence concerns charge calculation, tariff-client failure behaviour, in-memory registration, mocked repository logic and one marker-style deployment. A live multi-page DynamoDB query and concurrent requests remain principal limits. Because the suite uses selected fixtures and no concurrent load, its pass rate is not a statistical estimate of real-world reliability.

A live LocalStack check passed 15 assertions after the deletion fix. It compared the submitted bytes with both the API response and S3 object, inspected the DynamoDB item, checked an UNRATED parcel and duplicate, and confirmed both stores were empty after 204 deletion. A later marker-style dry run built the source in the multistage Dockerfile, saved and reloaded the image, then passed health, P3 and P7 checks. See [system-check evidence](evidence/system-check.md). The dry run checks fewer backing-store details than the 15-assertion check; together they cover distinct risks.

## 3.5 Transferred-checkout verification

Hosted CI is verified: [Actions run 46693032396](https://github.com/HARR1S-LIU/Software_Testing_Assessment/actions/runs/46693032396) passed both jobs at commit `c923f927e4a0fa4abc999415ec5d9a6169f8902a` on Eclipse Temurin Java 21.0.13.1. Downloaded Surefire reports confirm 10/10 baseline and 15/15 ST methods, with zero failures, errors or skips. Both artifacts contain Surefire XML/text plus JaCoCo HTML, XML, CSV and execution data; the XML and CSV coverage totals agree. See [hosted evidence](evidence/hosted/46693032396/README.md).

See [fresh verification evidence](evidence/verification-2026-12-01.md). The initial baseline passed 10/10, while ST executed 15 methods with three failures. After restoring the mapper, pagination and archive-deletion fixes and strengthening the existing clock and response assertions, `mvn clean verify` passed 10/10 and `mvn -Pst-tests clean verify` passed 15/15 on Java 21.0.5. All successful results have zero failures, errors and skips. Initial and corrected reports are retained separately. The existing 15-assertion LocalStack and Docker dry-run records are historical evidence and were not rerun in this verification.

## 3.6 Hosted coverage inspection

Hosted coverage matches the fresh local Java 21 report: baseline 211/361 lines (58.45%) and 24/32 branches (75.00%); ST 199/361 lines (55.12%) and 21/32 branches (65.63%). In the ST artifact, DynamoDB covers 75/75 lines and 6/8 branches, while the REST tariff client covers 14/14 lines. These are separate suite measurements and mocked AWS coverage is not proof of live integration.
