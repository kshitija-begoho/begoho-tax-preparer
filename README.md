# Begoho Tax Preparer

Personal 2023 US tax amendment review workspace focused on one question: did the already-filed 2023 US return need Indian salary, investments, taxes paid, or foreign asset disclosures?

Current scope is intentionally narrow. Indian return correction is deferred.

## Run

Frontend:

```powershell
start .\index.html
```

Backend, if you want uploads/API running:

```powershell
cd backend
mvn spring-boot:run
```

Health check:

```text
http://localhost:8080/api/health
```

## Current Workflow

The frontend is now a single review form:

1. Enter travel dates and click `Calculate SPT + Default Salary Dates`.
2. The app calculates the 2023 substantial presence test.
3. If an arrival date exists, it defaults Indian salary dates to `2023-01-01` through the day before US arrival.
4. Enter Indian salary/TDS for that actual period and click `Calculate Salary Guidance`.
5. Enter omitted Indian investment/asset items and click `Analyze Investment Signals`.
6. Enter what was filed on the original US return and click `Analyze Original Return`.
7. Review the guidance and amendment signals on the right.
8. Export JSON for your CPA/reviewer.

## Indian Salary Rule

Do not automatically include annual Indian salary. The app defaults to the pre-arrival period only as a starting point; you should adjust the dates to match actual Form 16, payslips, and payroll facts.

Use actual 2023 salary from Form 16, payslips, and bank credits, then classify it by:

- services period,
- where the services were performed,
- when salary was received,
- whether the 2023 US return was full-year resident, dual-status, or nonresident.

Practical interpretation for this app:

- If original 2023 filing was full-year Form 1040 resident, start from worldwide income for the year and then verify whether that filing posture/election was correct.
- If 2023 was dual-status, Indian salary for services performed and received before US residency generally stays outside US taxable income, but foreign-source income received during the resident period can be taxable.
- If 2023 was nonresident, Indian salary for services performed in India is generally outside US tax unless another special rule applies.

## Evidence To Keep

- Form 16 and payslips.
- AIS/TIS and Form 26AS.
- Bank interest certificates/statements.
- Mutual fund CAS and capital gains reports.
- Rental property support, if any.
- EPF/NPS statements, if applicable.
- Foreign account maximum balances for disclosure review.

## IRS Sources

- Substantial presence test: https://www.irs.gov/individuals/international-taxpayers/substantial-presence-test
- Publication 519, residency starting date and dual-status income rules: https://www.irs.gov/publications/p519
- Nonresident alien income categories: https://www.irs.gov/individuals/international-taxpayers/taxation-of-nonresident-aliens

