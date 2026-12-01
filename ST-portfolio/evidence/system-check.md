# LocalStack system check — 1 December 2026

**Result:** PASS, 15 assertions. The tested application JAR was built from the current isolated source copy and run in a temporary Eclipse Temurin 21 runtime image. A separate Compose project supplied LocalStack 3, the reference tariff service in marking mode, and the bucket/table initialization. The application used the marker-style environment variables and a dynamic host port. The temporary containers and runtime image were removed afterward.

The check registered a manifest containing an unknown field and distinctive whitespace, one known tariff (`TRF-1`) and one unknown marking-mode tariff (`TRF-350`). It verified: health UP; registration 201; two parcels retained; `TRF-350` UNRATED; total charge 8.25; shipment retrieval and carrier listing; byte equality for both API-retrieved and S3-stored manifests; DynamoDB string and numeric attributes; duplicate 409; deletion 204; post-delete 404; and removal of both the DynamoDB item and S3 object. The exact submitted bytes and backing-store responses are saved in `system/`.

The first post-delete inspection exposed a defect: the original service returned 204 and removed only the DynamoDB item, leaving the S3 object. `ShipmentQueryService.delete` now removes the archive using the stored `manifestKey`. A new regression test checks both removals. The repeated live check passed all 15 assertions.

## Marker-style image dry run

The initial multistage Dockerfile attempt stalled during `mvn dependency:go-offline`. I removed that redundant download step so the build stage copies `pom.xml` and `src`, then runs `mvn -B -DskipTests clean package` directly. The runtime stage still copies the resulting JAR into Eclipse Temurin 21. On 1 December 2026, `docker build --progress=plain -t stverify:source .` then completed successfully from the isolated source copy.

I ran `COMPOSE_PROJECT_NAME=stportverify ./dry_run.sh --timeout 180` from that copy. The nine-step run passed: host `mvn clean package` ran 10 baseline tests with no failures, errors or skips; Docker built `ilp:cw2`; `docker save` wrote a 165 MB tar; the image was removed and reloaded from that tar; Compose started LocalStack, initialized the bucket/table and started the tariff service; the reloaded container reached health `UP`; P3 returned 201 with the expected response fragments; P7 returned 200 with the expected manifest number; and teardown removed the temporary containers. The final line was `RESULT: PASSED`. The dry run does not repeat all 15 backing-store assertions above, so both checks are retained as separate evidence. The tar was generated in the isolated work copy, not in the submission folder.

Hosted GitHub Actions remains unverified: the workflow is absent from the linked repository's default branch, and the connected account has pull-only access. No hosted run or artifact is claimed.
