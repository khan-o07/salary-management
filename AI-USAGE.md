# AI collaboration

The user supplied the assessment, chose Java and Angular, requested incremental commits and prioritized hosting, structure and documentation. Codex wrote and reviewed implementation changes and ran the checks. This log distinguishes requested changes from verified results.

## User prompts and resulting decisions

> Deploy this app as a single service with the simplest free option. Keep salary changes across restarts, keep secrets in environment variables, and add the live URL to the README.

One container packages the client and API. The runtime requires HR_PASSWORD and /data. A temporary filesystem would lose H2 changes. The Railway deployment passed an authenticated persistence check after container replacement. Forwarded headers corrected an HTTP redirect behind the HTTPS proxy.

> Refactor the backend into controller, service and repository layers with DTOs, validation and consistent error responses. Keep behaviour unchanged and all tests passing.

Moved SQL into SalaryRepository and kept transactions in services. Existing search, history and stale-write checks guard behavior.

> Split the Angular UI into login, dashboard, directory and salary-history components with a shared API service. Add loading, empty and error states, plus unit tests.

Kept Spring responsible for authentication. Added tests for race conditions after the first version sometimes stayed on a loading screen.

> Let HR add, edit and deactivate employees, keeping salary history. Add tests.

Changed the initial read-only directory scope. Country stays fixed to preserve historical currency.

> Add CSV import with row-level validation and error reporting, and CSV export of the filtered directory. Add tests.

Chose atomic inserts, duplicate rejection and explicit export filters. Tested quoted fields and formula-like cells.

> Add min, max, median and salary bands by department and job title within each country. Never combine currencies.

Tested both threshold boundaries and country isolation.

> Check the requirements doc fits one page and explains each exclusion. Update DESIGN.md with trade-offs, performance notes and an architecture diagram. Add the AI prompts I used and what I changed.

Moved the updated scope to REQUIREMENTS.md. A Chrome print check at 11 pt with 20 mm margins produced one A4 page. The first two commits preserve the original plan.
