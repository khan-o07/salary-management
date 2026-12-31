# Design

```mermaid
flowchart LR
  HR[HR browser] --> UI[Angular screens]
  UI --> API[Shared API service]
  API -->|Session and CSRF| Web[Spring MVC controllers]
  Web --> Ops[DirectoryService, EmployeeService, RevisionService, SpreadsheetService]
  Ops --> Repo[SalaryRepository]
  Repo --> Store[(H2 on /data)]
```

Spring serves Angular and JSON from one origin. Login uses Spring Security's session and CSRF token. Controllers validate request records from the dto package. Services own transactions and signal missing employees or conflicts without depending on HTTP. ApiErrors maps those exceptions to 404 or 409 and validation failures to 400. The repository binds SQL parameters. MVC errors use Problem Details. CSV row failures return a report so HR can fix the whole file at once.

## Records and consistency

Employee stores ID, name, country, department, title, active status and current version. Revision stores employee ID, version, decimal amount, timestamp and reason. Its composite primary key preserves order. A conditional version increment and insert commit together. A stale salary write returns 409. Profile edits use last-write-wins. Deactivation preserves the history endpoint and reserves the ID.

## Screens and routes

| Screen | Request under /api |
| --- | --- |
| Login | GET /token, then Spring form POST /login outside the API |
| Directory and dashboard | GET /employees with q, department, country and zero-based page |
| Employee form | POST /employees, PUT or DELETE /employees/{id} |
| Salary dialog | GET or POST /employees/{id}/history |
| Spreadsheet transfer | GET /employees/csv with filters or POST multipart file |

## Trade-offs and performance

The page and reports share a repeatable-read transaction. Stable ID order limits each directory response to 25 profiles plus aggregated groups. Name matching scans rows. Medians and bands run across all matches, so high title cardinality increases payload size. Measure query plans before caching. Bands are illustrative reporting buckets, not compensation targets. Thresholds are 900,000 and 1,500,000 INR in India and 60,000 and 100,000 local units elsewhere. Each threshold belongs to the higher band.

CSV validates at most 10,000 records and 5 MB before writing. Imports check each ID and insert in one transaction. Exports buffer all matches and neutralize leading spreadsheet formula characters. At larger scale, batch lookups and stream exports. A single H2 volume is easy to operate but limits the service to one replica. Back up the volume and move to a shared database before scaling horizontally.
