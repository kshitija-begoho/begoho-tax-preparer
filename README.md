# Begoho Tax Preparer

[![CI](https://github.com/kshitija-begoho/begoho-tax-preparer/actions/workflows/ci.yml/badge.svg)](https://github.com/kshitija-begoho/begoho-tax-preparer/actions/workflows/ci.yml)

**A cross-border (India → US) tax residency and amendment review engine, built with Java 21 and Spring Boot 3.**

People who move from India to the US mid-year face a hard question: *which Indian income belongs on the US return, and does an already-filed return need a Form 1040-X amendment?* The answer depends on IRS residency rules, the residency start date, where and when salary was earned, and a pile of Indian tax documents (Form 16, AIS/TIS, Form 26AS, bank and mutual fund statements).

This project encodes those rules into a small service so that the analysis is repeatable, testable and exportable for a CPA, instead of living in spreadsheets.

> Status: **MVP.** The residency engine, case store and document tracking work end to end. See the [roadmap](#roadmap) for what's next.

---

## What it does

| Capability | How |
|---|---|
| **Substantial Presence Test (SPT)** | Implements the IRS weighted-day formula (current year + ⅓ prior year + ⅙ year before), with both the 31-day and 183-day conditions, and days spent outside the US after arrival subtracted. |
| **Residency start date and salary period** | Derives the residency start from the arrival date and defaults the Indian salary window to the pre-arrival period as a starting point for review. |
| **Amendment preview** | Converts Indian salary (INR → USD at the payment-date rate) and shows its effect on AGI against the originally filed Form 1040 line 11. |
| **India document catalog** | 12 document types (Form 16, AIS, TIS, Form 26AS, bank, mutual fund CAS, EPF/NPS, property and more) mapped across both Indian assessment years that overlap a US calendar year. |
| **Case store** | One tax case persisted as JSON, with a per-document status lifecycle (`NEEDED → REQUESTED → READY`, or `MISSING` / `NOT_APPLICABLE`) and an ITR cross-check checklist. |
| **Secure document upload** | Multipart upload with type and year validation, filename sanitising, UUID storage names and path-traversal protection. |
| **CPA export** | The whole case exports as JSON for a reviewer. |

## Architecture

```mermaid
flowchart LR
    UI["Web UI<br/>(HTML/CSS/JS)"] -->|REST / JSON| API

    subgraph API["Spring Boot backend"]
        CC[CaseController] --> CS[CaseService]
        CC --> SPT[SptService]
        CC --> CAT[IndiaDocumentCatalog]
        DC[DocumentController] --> FS[FileStorageService]
        DC --> CS
        CS --> CAT
    end

    CS --> JSON[("case-2023.json")]
    FS --> UP[("uploads/&lt;year&gt;/&lt;docType&gt;/")]
```

**Design choices**

- **Rules live in plain services** (`SptService`), not controllers, so they're unit-tested without a Spring context.
- **Catalog-driven documents.** Assessment years and document types are defined once in `IndiaDocumentCatalog`. Both the API schema and the case normaliser are generated from it, so adding a document type is a one-line change.
- **Self-healing case model.** `CaseService.normalize()` backfills any missing years, documents or checks when an older case file loads, so the schema can evolve without migrations.
- **Safe file handling.** Uploads are validated against the catalog, renamed to `UUID-safeName`, and resolved and checked to stay under the upload root.
- **Thread-safe file store.** Case reads and writes are `synchronized` for a single-user, file-backed MVP. A database is on the roadmap.

## API

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/health` | Health check |
| `GET` | `/api/cases/2023` | Load the current case |
| `PUT` | `/api/cases/2023` | Save the case |
| `DELETE` | `/api/cases/2023` | Reset to a clean case |
| `POST` | `/api/cases/2023/substantial-presence` | Run the SPT on travel facts |
| `GET` | `/api/cases/2023/documents/schema` | Assessment years and document catalog |
| `POST` | `/api/cases/2023/documents/{year}/{docType}/upload` | Upload evidence for one document |

Example:

```bash
curl -X POST localhost:8080/api/cases/2023/substantial-presence \
  -H 'Content-Type: application/json' \
  -d '{"arrivalDate":"2023-07-01","lastUsDate":"2023-12-31","daysOutsideAfterArrival":0,"days2022":0,"days2021":0}'
```

## Run it

Requirements: Java 21 and Maven 3.9+.

```bash
cd backend
mvn spring-boot:run      # starts on http://localhost:8080
mvn test                 # unit tests
```

Frontend: open `index.html` in a browser.

## Tech stack

Java 21 · Spring Boot 3.3 (Web, Validation) · Jackson · JUnit 5 · AssertJ · Maven · vanilla HTML/CSS/JS

## Domain rules encoded

**Indian salary.** Annual Indian salary is never added automatically. It's classified by the services period, where the services were performed, when the salary was received, and the filing posture:

- **Full-year resident (1040):** start from worldwide income, then verify that the posture or election was correct.
- **Dual-status:** salary for services performed and received before US residency generally stays outside US income, while foreign-source income received during residency can be taxable.
- **Nonresident:** salary for services performed in India is generally outside US tax.

**Evidence to keep:** Form 16 and payslips, AIS/TIS and Form 26AS, bank interest certificates, mutual fund CAS and capital gains reports, rental property support, EPF/NPS statements, and maximum foreign account balances (for FBAR / Form 8938 review).

**Sources:** [IRS Substantial Presence Test](https://www.irs.gov/individuals/international-taxpayers/substantial-presence-test) · [Publication 519](https://www.irs.gov/publications/p519) · [Taxation of nonresident aliens](https://www.irs.gov/individuals/international-taxpayers/taxation-of-nonresident-aliens)

## Roadmap

- [ ] Wire the UI to the backend API (it currently runs standalone in the browser)
- [ ] Investment and foreign-asset signals (PFIC / Form 8621, FBAR, Form 8938)
- [ ] Foreign tax credit estimate from Form 16 / 26AS TDS
- [ ] Multi-year cases (not only 2023) and a database-backed store
- [ ] Indian ITR correction flow

> Disclaimer: this is an engineering project and a review aid, not tax advice.
