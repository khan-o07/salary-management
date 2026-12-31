# ACME salary management design

[Live application](https://salary-management-production-b31b60a3.up.railway.app/login) · [Local setup and tests](README.md#run-locally)

## Deployment and architecture

Build the UI with `npm ci` and `npm run build`, then run `mvn clean package`. Set `HR_PASSWORD` in the environment and run `java -jar target/salary-1.0.jar`. Local runs use `./data`. The [Dockerfile](Dockerfile) performs the builds for Railway. Mount a persistent volume at `/data`, set the password as a service secret and use `SERVER_FORWARD_HEADERS_STRATEGY=framework` behind Railway’s HTTPS proxy. Railway supplies `PORT`.

```mermaid
flowchart TB
  HR[HR browser] --> UI[Angular Material · Login, Dashboard, Directory, Salary History]
  UI --> API[Shared API service]
  API -->|Session and CSRF| Security[Spring Security]
  Security --> Web[Spring MVC controllers and DTO validation]
  Web --> Ops[Directory, employee, revision and spreadsheet services]
  Ops --> Repo[SalaryRepository]
  Repo --> Store[(H2 on /data)]
```

Spring serves Angular and JSON from one origin. The public walkthrough uses only GET or HEAD on /demo and /demo.webm. Spring serves byte ranges for seeking. A self-contained login document keeps the main app assets and API behind authentication. This duplicates some Angular code between the login and app builds. Login uses Spring Security's session and CSRF token. Controllers validate request records from the dto package. Services own transactions and signal missing employees or conflicts without depending on HTTP. ApiErrors maps those exceptions to 404 or 409 and validation failures to 400. The repository binds SQL parameters. MVC errors use Problem Details. CSV row failures return a report so HR can fix the whole file at once.

## Records and consistency

Employee stores ID, name, country, department, title, active status and current version. Revision stores employee ID, version, decimal amount, timestamp and reason. Its composite primary key preserves order. A conditional version increment and insert commit together. A stale salary write returns 409. Profile edits use last-write-wins. Deactivation preserves the history endpoint and reserves the ID.

## Screens and routes

| Screen | Request under /api |
| --- | --- |
| Sign-in and write protection | Outside the API, GET /login?csrf and POST /login handle sign-in. Authenticated writes use GET /api/token. |
| Directory and dashboard | GET /employees with q, department, country and zero-based page |
| Employee form | POST /employees, PUT or DELETE /employees/{id} |
| Salary dialog | GET or POST /employees/{id}/history |
| Spreadsheet transfer | GET /employees/csv with filters or POST multipart file |

## Trade-offs and performance

The page and reports share a repeatable-read transaction. Stable ID order limits each directory response to 25 profiles plus aggregated groups. Name matching scans rows. Medians and bands run across all matches, so high title cardinality increases payload size. Measure query plans before caching. Bands are illustrative reporting buckets, not compensation targets. Thresholds are 900,000 and 1,500,000 INR in India and 60,000 and 100,000 local units elsewhere. Each threshold belongs to the higher band.

CSV validates at most 10,000 records and 5 MB before writing. Imports check each ID and insert in one transaction. Exports buffer all matches and prefix formula-like names and titles with an apostrophe. At larger scale, batch lookups and stream exports. A single H2 volume is easy to operate but limits the service to one replica. Back up the volume and move to a shared database before scaling horizontally.

The production build reported a main JavaScript chunk of about 1.35 MB minified and 364 KB gzip. Vite flagged the chunk size. These are build measurements. No load or latency benchmark was run.

## Future improvements

| Area | Available today | Next improvement |
| --- | --- | --- |
| Employees | Add, edit and deactivate profiles | Detect simultaneous profile edits and record who changed each field. |
| CSV | Validate new IDs, report row errors and export all matches | Preview imports, download rejected rows and stream large exports. |
| Pay insights | Country summaries and role-level bands | Add percentiles and trends by effective date within each currency. |
| Bundle size | Angular Material and runtime template compilation | Evaluate ahead-of-time compilation and lazy loading, then compare compressed size and time to first interaction. |

For historical analytics, record department, role and active status with effective dates. Current profile values alone cannot reconstruct past team membership.
