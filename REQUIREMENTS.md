# ACME salary management

## Goal
An HR manager can migrate annual base pay from spreadsheets, revise one salary safely and explain pay ranges for 10,000 employees without adding amounts in different currencies.

## Acceptance criteria
- Sign in as HR. Search by name or ID, filter by country and department, and page through 25 active profiles at a time.
- Create a profile with an opening salary. Edit name, department and job title. Deactivation removes the employee from active reports and retains salary history.
- Record positive annual pay with up to two decimal places and a reason. Keep every prior revision. Reject stale salary updates. Retain changes after a service restart.
- Import new IDs from UTF-8 CSV. Report invalid rows and save nothing until the file passes. Export the full filtered directory.
- Show headcount, payroll, mean and median by country. Within each country, show min, median, max and band counts by department and job title. Label all amounts in local currency.

## Boundaries
- One HR login and synthetic data suffice for a demo. Real records require individual identities and an audit policy.
- Country stays fixed because moving an employee across currencies requires an effective date and conversion policy. Exclude global totals until approved exchange rates exist.
- Immediate changes only. Future raises need approval and scheduling rules.
- CSV covers spreadsheet migration. Native Excel workbooks would require sheet selection and formula handling.
- Exclude taxes, benefits and payments because those require country-specific payroll rules and payment controls.
