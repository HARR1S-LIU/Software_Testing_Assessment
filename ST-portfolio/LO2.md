# LO2 — Design and Implement Comprehensive Test Plans with Instrumented Code

## 2.1 Test Plan Construction

### Scope and test cases

The proposed testing turns the requirements identified in [LO1](LO1.md) into executable checks. The existing 10 tests are a starting point requiring repairing and strengthening. Test IDs will be reused in LO3 to connect planned cases to observed results.

The initial scope covers charge calculation, tariff and validation failures, preservation of the original manifest, storage cleanup, and the shipment lifecycle. Concurrent registration, sustained load, and production AWS behaviour are outside the first test cycle. They remain explicit risks rather than implied coverage.

| ID | Requirement and technique | Test input or setup | Expected result | Level / evidence |
| --- | --- | --- | --- | --- |
| T01 | Charge calculation; equivalence and boundary values | Known tariff and weights giving ordinary and half-cent intermediate values | Exact half-up charge to two decimals | Unit, `ChargeCalculator` assertions |
| T02 | Mapping; rated versus unrated classes | One tariff found and one absent | 1-based parcel numbers; null pricing fields for UNRATED; total includes only rated charge | Unit, mapper and service assertions |
| T03 | Tariff client; response partition | Mock HTTP 200, 404, and 5xx | 200 maps fields; 404/5xx follow the specified unpriceable policy | Client test with mock HTTP server |
| T04 | Duplicate; control-flow and side effects | Same `manifestNo` twice or mocked repository reports existing | 409 `DUPLICATE_MANIFEST`; no archive, tariff call, or index write on rejected request | Service and MockMvc |
| T05 | Validation; invalid-input partition | Truncated JSON, absent carrier ID, invalid email, empty parcels, zero/negative weight | 400 with appropriate `ProblemReport`; nothing stored | MockMvc plus store inspection |
| T06 | Raw evidence; metamorphic check | Valid JSON with extra field and distinctive whitespace | Retrieved manifest bytes equal submitted bytes | API integration with in-memory archive; repeat against LocalStack |
| T07 | Failed index write; fault injection | Repository `put` throws after archive | Error propagates as controlled 500 at API boundary; archived key is removed | Service mock, then API test as feasible |
| T08 | Registration lifecycle | Register, retrieve by reference, list by carrier, retrieve manifest, delete, retrieve again | 201, 200, 200, 200, 204, 404; response bodies and store state match | MockMvc integration |
| T09 | Carrier listing; ordering and pagination | Multiple shipments across dates; enough items for a paginated query | Oldest dispatch date first; every page returned | Repository test against LocalStack |
| T10 | Deployment and backing stores | Run container with tariff service and LocalStack | Health UP; registered response agrees with S3 bytes and DynamoDB item | System test, command log and captured results |

T01–T08 can run without Docker by using mocks and the in-memory profile. T09–T10 need the external test environment. For each test, record the date, command, software version, fixture, expected result, actual result, and failure investigation. Do not mark a planned case as passed before it runs.

### Development sequence and scaffolding

The test programme is iterative. First, correct the existing assertions and run the 10-test baseline. Next, add unit cases for calculation and mapping, then controlled failure cases for the tariff client and registration service. Strengthen the MockMvc lifecycle test to assert content and side effects. Finally, run repository and container checks with LocalStack and compare the observed results against the earlier isolated tests. This order provides quick fault location before the more expensive system checks.

Use fixed manifests and tariff responses as fixtures, a fixed `Clock` where time is asserted, Mockito for deliberate repository failures, MockMvc for the HTTP boundary, and in-memory repositories for fast lifecycle tests. LocalStack supplies the S3 and DynamoDB behaviour that fakes cannot establish. Record fixture values and derive expected charges independently from the implementation. Test data must use distinct manifest numbers or be cleaned between cases so order does not affect results.

## 2.2 Test Plan Quality

| Risk | Priority | Planned control | Remaining limitation |
| --- | --- | --- | --- |
| Incorrect charge or rounding | High | T01–T02 use independent expected values and boundaries | A few examples cannot cover every numeric value. |
| Lost or changed audit evidence | High | T06 compares raw bytes in both in-memory and S3-backed runs | Does not assess long-term retention or S3 permissions. |
| Partial registration after failure | High | T07 injects a write failure and checks cleanup | Cleanup itself may fail; this needs a separate recorded case. |
| False confidence from mocks | Medium | T09–T10 exercise real repository adapters with LocalStack | LocalStack is not production AWS. |
| Duplicate race | Medium | Sequential duplicate test T04 | Concurrent submissions are deferred and must be reported as a gap. |

The plan's strength is traceability across requirements, test levels, and observable side effects. Its weakness is that the first cycle uses deterministic fixtures and fakes heavily; these make tests repeatable but can miss concurrency, unexpected tariff payloads, and AWS configuration faults. The LocalStack stage reduces part of that risk. After LO3 results are available, LO4 will compare measured coverage and failures with explicit targets and revise this plan where evidence is weak.

## 2.3 Code Instrumentation

Existing code already logs registration-related events in parts of the service; this plan calls for checking what is actually emitted before claiming it as evidence. Useful events are registration accepted, parcel left UNRATED with its tariff code, index write failed, cleanup succeeded or failed, and deletion. Each should carry `manifestNo` or `shipmentRef` so a failed scenario can be traced. Avoid logging the raw manifest, credentials, or full environment variables.

Tests should also inspect the externally visible state: HTTP status and `ProblemReport`, returned shipment fields, S3 object bytes, and DynamoDB item attributes. A fixed clock makes `registeredAt` assertions reproducible. JaCoCo instrumentation will measure line and branch coverage in LO3; its report is a guide to untested decisions, not proof of correct behaviour.


## 2.4 Instrumentation Evaluation

Logs can explain which stage failed, while response and backing-store checks establish what the user and operator can observe. Logs alone cannot prove byte preservation, correct charges, or cleanup. Coverage instrumentation can identify code that tests did not execute, but a covered branch can still have an incorrect assertion. The instrumentation is therefore adequate only when paired with independent expected values and state checks. Its effectiveness will be evaluated from actual failures and reports in LO3, rather than assumed here.
