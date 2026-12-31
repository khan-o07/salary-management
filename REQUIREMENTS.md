# ACME salary management

## Goal

Give ACME’s HR manager one place to maintain annual base pay for 10,000 employees and answer questions about pay across countries, departments and job titles.

## Scope and acceptance criteria

- **Find employees.** Sign in as HR, search by name or ID, filter by country and department, and browse 25 active profiles per page.
- **Manage profiles.** Add an employee with an opening salary. Edit name, department or title. Deactivate a profile to remove it from payroll while retaining its ID and salary history.
- **Revise pay.** Require a positive amount with at most two decimal places and a reason. Reject stale revisions, retain previous values and preserve changes across restarts.
- **Migrate spreadsheets.** Import new IDs from UTF-8 CSV. Report invalid rows before saving anything. Export every matching active employee across all pages.
- **Explain pay.** Show headcount, annual payroll, mean and median by country. For each department and job title within that country, show minimum, median, maximum and band counts in local currency.

## Exclusions and reasons

- **Country transfers and global pay totals** need an approved exchange rate and effective date. Each country uses one currency.
- **Scheduled raises** need approval and scheduling rules. Changes take effect immediately.
- **Native Excel workbooks** require sheet selection and formula handling. CSV covers the initial migration.
- **Taxes, benefits and payments** require local payroll rules and payment controls.
- **Real employee records** require individual access and audit controls. This demo uses synthetic data and one HR login.
