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

## Final implementation and submission prompts

> Refactor the backend into controller, service and repository layers with DTOs, validation and consistent error responses. Keep behaviour unchanged, run all tests, commit and push. Then confirm the Railway deployment still works.

The first split left DTOs inside services and HTTP exceptions in business logic. The follow-up moved records to a separate package and exception mapping to the web layer. MockMvc checks cover invalid inputs, missing history and a stale retry after a successful change. An authenticated Railway check returned a 400 Problem Details response for a negative page.

> Split the Angular UI into login, dashboard, directory and salary-history components with a shared API service. Add loading, empty and error states and unit tests. Use Angular Material if it isn't already used. Keep behaviour unchanged, run all tests, commit and push, then verify the Railway deployment.

The four screens already existed. Codex added Material controls, moved duplicate salary request logic to the API service and fixed empty history appearing to load indefinitely. Angular tests cover the rendered login retry, currency cards, empty history, server errors and late responses. The hosted Chrome check used an exact match for the opening balance because a later test revision also contained those words.

> Finalise for submission. Keep the requirements doc to one page with goal, scope, exclusions and reasons. Update README and DESIGN.md with the live URL, setup, architecture diagram, trade-offs, performance notes and future improvements (employee add/edit, CSV import/export, deeper pay insights, bundle size). Add an AI usage note with the prompts used and how results were verified, without inventing anything. Re-record the demo against the current UI. Run all tests, commit, push and verify Railway.

## Verification evidence

- `npm run unit` passed 11 frontend tests. `npm run build` completed with a chunk-size warning. The measured bundle size is in [DESIGN.md](DESIGN.md).
- `mvn clean verify` passed 19 Java tests, including the file-backed restart check.
- `DEMO=1` with `npm test` passed one Chrome workflow against an isolated in-memory database. It exercises sign-in, payroll filters, pay bands, salary revisions after reload, profile creation, edits, deactivation, export and CSV rejection and retry. Chrome played the new 1360 × 900 recording to the end.
- The requirements were checked again on A4 at 11 pt with 20 mm margins. The printed result was one page.
- These checks cover the listed scenarios. They do not establish a coverage percentage or a production throughput guarantee.
