# Design

Angular renders one workspace served by Spring Boot. A single HR login protects both HTML and JSON with session authentication and CSRF protection. H2 persists to a local volume.

## Data

Employee(id, name, country, department, title, version) owns many Revision(employee_id, version, amount DECIMAL(14,2), changed_at, reason). The composite primary key orders history. Employee.version points to current pay. A conditional update advances the version and inserts a revision in one transaction. A failed insert rolls back both. Country determines currency.

## Screens and API

- Directory and country summaries share filters. GET /api/employees?q=&country=&department=&page= returns 25 rows and grouped totals, mean and median across all matches. Stable ID order keeps paging predictable.
- Detail dialog loads GET /api/employees/{id}/history newest first. POST to the same path takes version, amount and reason. On conflict (409) reopen to inspect the latest change. Validation failures (400) keep the form open.

## Trade-offs

SQL aggregation and offset pagination keep the browser payload small. Scanning names and computing medians on demand is reasonable for 10k profiles. Measure before adding search indexes or caching. File storage simplifies a single instance demo. Multiple replicas would require a shared database and session store.
