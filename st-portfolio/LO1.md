# LO1 — Analyze Requirements to Determine Testing Strategies
## 1.1 Range of requirements

### Functional requirements

- **Registration:** At `POST /dispatch/manifests`, accepts a valid manifest, converts it to a model object used internally, and rejects invalid or duplicate requests. Inputs are either valid, malformed, invalid or duplicate. Need to check both response and absence of writes on rejection.
- **Pricing:** call external tariff service at `GET /tariffs/{tariffCode}` to fetch a tariff per parcel, calculate each charge, and set unpriceable parcels as UNRATED. 
- **Evidence and persistence:** When request is submitted successfully, the system archives the original request bytes, indexes the shipment, must remove the archive when indexing fails. 
- **Queries and deletion:** 1) returns a shipment summary at `GET /shipments/{shipmentRef}` when supplying a valid shipment reference, 2) list all shipments of the given carrier ID at `GET /carriers/{carrierId}/shipments` in dispatch-date order, 3) returns the original manifest of the given shipment reference at `GET /sipments/{shipmentRef}/manifest`, and 4) delete the shipment item associated with the given shipment reference and either deleter or retain archived manifest according to documented policy at `DELETE /shipments/{shipmentRef}`.

### Non-functional and measurable requirements

- **Correctness**: charges need to use half-up rounding to two decimals; totals sum rated charges only. 
- **Data integrity**: the archived manifest must remain byte-by-byte unchanged, including the unknown fields. 
- **Interoperability**: the service must run as one container alongside the supplied tariff service and LocalStack S3/DynamoDB. 
- **Reliability**: tariff failures must not abort the registration; unexpected storage failures must produce a controlled error and cleanup.

The CW2 specification does not provide a latency target for this service. Any performance threshold used later is our own target.

### Qualitative requirements

- **Separation of concerns:** Clear boundaries between controllers, service, tariff client, mapper and repositories that makes failures diagnosable. LO5 will review in details whether those boundaries are respected. 
- **Error and logging:** Error responses should follow the specified "ProblemReport" shape, and logs should provide enough context to trace registration and cleanup without exposing secrets.

### Priority and traceability

Pricing, byte preservation and failure cleanup should be ranked as the highest initial priority as a successfully HTTP response could otherwise mask incorrect financial or audit dispatch data. LO2 will assign test IDs to these requirements and Lo3 will report the observed results against those IDs.

## 1.2 Requirement levels

**Unit tests:** isolate charge calculation and mapping testing. Equivalence classes cover rated and unrated parcels. Boundary values cover positive weights and rounding at a half-cent. These tests are fast and give precise fault location for mathematical calculations, but cannot validate HTTP mapping or persistence.

**Service tests with mocks:** control tariff responses and repository failures. They verify operation order, duplicate rejection, and cleanup side effects. Mocks are appropriate for deliberate fault injection, but expectations can mirror an incorrect implementation; expected behaviour must come from the CW2 specification.

**API integration tests:** use MockMvc with the in-memory profile to exercise request parsing, validation, controller advice, service orchestration, and retrieval. Assertions should inspect response bodies and stored evidence in addition to the status codes. This level does not validate real AWS serialization, indexes, or network configuration.

**System tests:** run the container with the external tariff service and LocalStack and inspect API responses and S3/DynamoDB effects. These are slower but reveal integration faults hidden by fakes. The CW2 dry-run script is a starting smoke check.

## 1.3 Test Approaches

| Requirement or attribute | Technique and test level | What the test will check |
| --- | --- | --- |
| Charge calculation and totals | Unit tests using equivalence classes and boundary values | Use known tariffs and weights around a half-cent rounding point. Compare exact charges and the sum of rated charges with independently calculated values. |
| RATED and UNRATED parcels | Service tests with mocked tariff responses | Provide a valid tariff, an unknown code, and an unavailable tariff service. Check that every parcel remains in order, unavailable prices are null, and registration can complete. |
| Duplicate and invalid manifests | Service tests with mocks and MockMvc API tests | Submit malformed and invalid bodies and an existing manifest number. Check the specified status and `ProblemReport`, and verify that rejected requests create no archive or shipment item. |
| Original manifest and failed index write | Byte comparison and fault injection | Retrieve the archive and compare it with the submitted bytes, including an unknown field. Make the repository write fail and verify removal of the archived object. |
| Shipment queries and deletion | MockMvc lifecycle tests and repository integration tests | Register, retrieve, list, read the archive, delete, and check the post-delete response. Use multiple dates and enough records to test carrier ordering and pagination. |
| Container and external dependencies | System test with the tariff service and LocalStack | Run the packaged service, call its API, and inspect the S3 object and DynamoDB item against the returned shipment. |
| Separation of concerns and useful logging | Code inspection, supported by failure tests | Review whether controllers delegate to services, external access stays behind interfaces, and failure logs identify the relevant manifest or shipment without exposing secrets. |

The existing 10 tests provide a baseline, but their assertions need review before they count as strong evidence. In particular, some boolean expressions are not asserted as true, and several API checks inspect status without checking content or side effects. LO2 specifies the additional cases; LO3 will report which were implemented and what they found.

## 1.4 Appropriateness Assessment
The proposed testing plan covers the central registration decisions and both observable store operations. Coverage will be judged through requirement traceability, branch results, and measured code coverage. Remaining risks include concurrent duplicate submissions, tariff timeouts, DynamoDB pagination, and performance under load.
