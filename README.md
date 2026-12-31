# ACME Salary Management

[Open the HR app](https://salary-management-production-b31b60a3.up.railway.app/login) · Sign-in is required for the HR workspace. Use synthetic data only.

A Spring Boot and Angular workspace for HR to manage annual base pay across 10,000 synthetic employees. Search, import profiles, review pay ranges, record changes and export the filtered directory.

[Requirements](REQUIREMENTS.md) · [Architecture and decisions](DESIGN.md) · [AI prompts and review](AI-USAGE.md) · [Watch the video without signing in](https://salary-management-production-b31b60a3.up.railway.app/demo)

## Reviewer walkthrough

Choose **India** and **Sales**, then apply filters. Expand **Pay ranges by department and job title** to see the distribution. Search for employee **9** and choose **Review** to inspect revisions. A saved change updates the matching payroll card. All visitors share the hosted demo, so use the local test suite for repeatable changes.

## Architecture

```mermaid
flowchart LR
  UI[Angular Material] -->|HTTPS| App[Spring Boot]
  App -->|JDBC| DB[(H2 volume)]
```

One JAR serves the UI and API. A single persistent volume keeps salary history across restarts and limits deployment to one replica. SQL returns 25 employees per page and calculates summaries over all matches. Search and medians can still scan the full directory. See [design and performance notes](DESIGN.md).

## Run locally

Use JDK 21 or 25, Maven 3.9, Node 22.15+ and npm. From a fresh clone, run these commands in PowerShell 7.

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

Stop the local JAR with Ctrl+C before rebuilding, then run the checks below. The browser test requires Google Chrome. Playwright starts a separate server on port 18442 with an in-memory database and test-only credentials.

```powershell
npm run unit
mvn clean verify
npx playwright install ffmpeg
npm test
```

The suite covers Angular states and API calls, Java validation and persistence, and a complete HR workflow in Chrome. To reproduce the [silent walkthrough](https://salary-management-production-b31b60a3.up.railway.app/demo), set `$env:DEMO = "1"` before `npm test`. This adds pauses and records at 1360 × 900 under `test-results/`.

## Spreadsheet migration

Use UTF-8 CSV with this header and new, positive integer IDs. Amounts use a decimal point without currency symbols or thousands separators.

```csv
id,name,country,department,title,amount
12001,"Smith, Jo",Canada,Sales,Lead,85000.00
```

Choose Canada, India, United Kingdom or United States and Engineering, Finance, Marketing, Operations or Sales. Fix all flagged rows before retrying. An export contains all matching active profiles, including other pages. Reimporting existing IDs is blocked. Deactivated histories remain accessible to signed-in HR at /api/employees/{id}/history.

## Single-service hosting

The Dockerfile builds Angular into the Spring Boot JAR. Deploy one replica behind HTTPS with a persistent volume mounted at /data. On Railway, set SERVER_FORWARD_HEADERS_STRATEGY=framework to preserve HTTPS redirects. Set HR_PASSWORD in the host's secret variables and let the host supply PORT. Never commit credentials. H2 uses /data/acme inside the container. The initial deployment seeds synthetic records. It does not upload a developer's database.

Verified on Railway by recording a one-cent change for synthetic employee 9, replacing the container, checking the persisted revision and restoring the original salary. Both test entries remain in history. Use only synthetic data. For production, add SSO, audit identities, recovery drills and an approved salary-band policy.

## Future improvements

| Area | Available today | Next improvement |
| --- | --- | --- |
| Employees | Add, edit and deactivate profiles | Detect simultaneous profile edits and record who changed each field. |
| CSV | Validate new IDs, report row errors and export all matches | Preview imports, download rejected rows and stream large exports. |
| Pay insights | Country summaries and role-level bands | Add percentiles and trends by effective date within each currency. |
| Bundle size | Angular Material and runtime template compilation | Evaluate ahead-of-time compilation and lazy loading, then compare compressed size and time to first interaction. |
