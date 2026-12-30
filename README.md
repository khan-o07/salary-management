# ACME Salary Management

[Open the live demo](https://salary-management-production-b31b60a3.up.railway.app/login) · Sign in as **hr** with the demo password supplied separately. Use synthetic data only.

A Spring Boot and Angular workspace for HR to manage annual base pay across 10,000 synthetic employees. Search, import profiles, review pay ranges, record changes and export the filtered directory.

[Requirements](REQUIREMENTS.md) · [Architecture and decisions](DESIGN.md) · [AI prompts and review](AI-USAGE.md) · [Video walkthrough](demo.webm)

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

Run `npm run unit` for the Angular and API tests and `mvn test` for validation, aggregation, CSV, concurrency and restart checks. After packaging, install Google Chrome and run `npx playwright install ffmpeg` then `npm test`. Playwright uses a separate in-memory database on port 18442. Set DEMO=1 for slower playback when recording.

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
