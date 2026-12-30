# ACME Salary Management

## Requirements and assumptions

ACME's HR manager needs to find an employee, correct annual base pay and explain compensation across 10,000 employees without reconciling spreadsheets.

- Search by name or ID, filter by country and department, and page through matches.
- Review salary history, record a positive new amount and a reason, and see the change immediately in reports. Reject stale edits and preserve prior entries.
- Compare headcount, annual payroll, mean and median by country for the selected population. Never add different currencies.
- Start with 10,000 synthetic profiles. Assume one HR role, one currency per country and immediate changes with server timestamps.

Employee onboarding belongs to the source directory. Tax, benefits and bank transfers belong to payroll. Scheduled raises and FX conversion need approval and rate policies ACME has yet to supply. These are outside this release.

## Run locally

Use JDK 21 or 25, Maven 3.9, Node 22.15+ and npm. Run from the repository root in PowerShell.

```powershell
npm ci
npm run build
mvn clean package
$env:HR_PASSWORD = Read-Host "Choose a local HR password" -MaskInput
java -jar target/salary-1.0.jar
```

Open [ACME](http://127.0.0.1:8080) as **hr** with the password you chose. Use PowerShell 7 for masked input. On other shells set HR_PASSWORD in the environment before starting Java. Set PORT to override 8080. Stop with Ctrl+C.

Spring serves the Angular bundle from the JAR. Rebuild the UI before packaging after frontend changes. The [seed script](src/main/resources/data.sql) populates an empty H2 database on first launch. Data persists under ./data relative to the process working directory. Run from a new empty directory with the absolute JAR path for a separate dataset.

## Verify

- Run `mvn test` for validation, aggregation, concurrency and restart checks.
- After packaging, install Google Chrome and run `npx playwright install ffmpeg` then `npm test`. Playwright starts its own server on port 18442 with an in-memory database and test-only credentials.
- [Download the silent demo](demo.webm). Filter to India and Sales, find employee 9, change annual pay, then reopen the record after refreshing. The payroll card for this single match should agree with the latest history entry.

## Engineering notes

See the [one-page design](DESIGN.md). One service handles the directory and revisions to keep a change and its history atomic. The API accepts decimal strings and uses BigDecimal. Reports group current salaries by country. For example, India's figures are INR and Canada's are CAD. Mixing them would make payroll totals misleading.

Codex drafted the requirements, design, implementation and tests from the assessment and the instruction to build and commit one feature at a time. Review focused on stale writes, precision, filtered totals and startup behavior. The first Chrome run exposed a stuck loading state after asynchronous requests. Explicit Angular change detection fixed it. The recorded test checks the saved amount and both history entries.

## Limits and next steps

This is a single-user local demo with synthetic data. Before using real salaries, add individual SSO identities, permissions, actor attribution, encrypted backups and tested recovery. Add validated spreadsheet import with a preview for migration. For hosted use, configure HTTPS and durable storage. Consider Angular ahead-of-time compilation to reduce the initial JavaScript payload.
