# ACME Salary Management

## Requirements and assumptions

ACME's HR manager needs to find an employee, correct annual base pay and explain compensation across 10,000 employees without reconciling spreadsheets.

- Search by name or ID, filter by country and department, and page through matches.
- Review salary history, record a positive new amount and a reason, and see the change immediately in reports. Reject stale edits and preserve prior entries.
- Compare headcount, annual payroll, mean and median by country for the selected population. Never add different currencies.
- Start with 10,000 synthetic profiles. Assume one HR role, one currency per country and immediate changes with server timestamps.

Employee onboarding belongs to the source directory. Tax, benefits and bank transfers belong to payroll. Scheduled raises and FX conversion need approval and rate policies ACME has yet to supply. These are outside this release.
