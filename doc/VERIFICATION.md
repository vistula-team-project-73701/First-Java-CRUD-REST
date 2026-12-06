# Verification

Date: 6 December 2026. Student ID: 73701. Statistics contributor ID: 72930.

Environment: Windows 11, OpenJDK 25 (compiler target Java 21), Maven Wrapper 3.9.9, Spring Boot 3.5.8 and Chromium.

`./mvnw.cmd clean verify`: six integration tests passed, zero failures or errors. See [automated-test-results.txt](automated-test-results.txt).

The executable application was started with its default student identifiers and an isolated temporary H2 file database. Actual HTTP checks verified GET collection/detail (200), POST (201 with Location), PUT (200), DELETE (204 with no body), case-insensitive filtering, validation (400), missing records (404), public information and repository-backed statistics. The total changed from zero to two and back to one after deletion. The remaining record and statistics survived immediate process termination and restart.

Browser checks verified creation, editing, filtering and deletion through the working interface. The global customer total remained independent of the filtered count.

## Screenshots

- [Application running locally](application-running.png)
- [GET collection and detail](get-customers.png)
- [POST](post-customer.png)
- [PUT](put-customer.png)
- [DELETE](delete-customer.png)
- [Name filter](filter-customers.png)
- [400 validation error](validation-error.png)
- [404 missing record](not-found-error.png)
- [Dynamic statistics](customer-statistics.png)
- [Public application information](application-info.png)
- [Persistence after restart](restart-persistence.png)

API screenshots render the actual captured request/response objects, not illustrative responses. Their corresponding HTML views and [full HTTP transcript](http-transcript.json) are included. The runtime log is local and excluded from Git. No public deployment is required for this assignment.
