# Company Filings API

A Spring Boot microservice to ingest, store, and query SEC EDGAR filings.

## Optional Features Implemented

1. **Async Ingestion** — `POST /api/filings/ingest` returns a `jobId` immediately. Processing runs in a background thread. Status is checkable via `GET /api/filings/ingest/status/{jobId}`.
2. **Soft Deletion** — `DELETE /api/filings/{id}` sets `deleted = true`. Deleted filings are excluded from all list queries. Re-ingesting the same accession number will not resurrect a deleted filing.

---

## Running with Docker (Recommended)

### What Docker does here
- Starts a **MySQL 8.0 container** (`filings-mysql`) with database `filings_db` auto-created
- Starts the **Spring Boot app container** (`filings-app`) connected to MySQL
- Schema is created automatically on first startup via `schema.sql`
- No manual database setup needed

### Prerequisites
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) installed and running

### Steps

**1. Build the JAR:**
```bash
cd "C:\Program Files\Maven\apache-maven-3.9.6\bin"
.\mvn.cmd -f "e:\D Drive\company1\pom.xml" clean package -q
```

**2. Start everything with Docker:**
```bash
cd "e:\D Drive\company1"
docker-compose up --build
```

The app will be available at `http://localhost:8080`

**3. Run ingest script (in a new terminal):**
```bash
cd "e:\D Drive\company1"
python ingest.py
```

**4. Stop everything:**
```bash
docker-compose down
```

**To also delete the database volume:**
```bash
docker-compose down -v
```

### Troubleshooting

- **App fails to connect to DB** — The app waits for MySQL healthcheck to pass before starting. If it still fails, run `docker-compose down -v` and try again.
- **Port 3306 already in use** — Your local MySQL is running. Stop it first: `net stop MySQL80` in PowerShell.
- **Port 8080 already in use** — Kill the process: `netstat -ano | findstr :8080` then `taskkill /F /PID <pid>`
- **View app logs** — `docker logs filings-app`
- **View DB logs** — `docker logs filings-mysql`

---

## Running Locally (Without Docker)
- Java 17+
- Maven 3.8+
- Python 3.10+ (for the ingest script)

### Start the API

```bash
mvn spring-boot:run
```

The server starts on `http://localhost:8080`.  
H2 console available at `http://localhost:8080/h2-console`  
(JDBC URL: `jdbc:h2:file:./filings-db`, user: `sa`, password: *(empty)*)

### Run the Ingest Script

```bash
# Download Jan 2015 feed and ingest asynchronously (default)
python ingest.py

# Use a different month
python ingest.py --url https://www.sec.gov/Archives/edgar/monthly/xbrlrss-2015-02.xml

# Synchronous ingest
python ingest.py --sync

# Use a local XML file
python ingest.py --file xbrlrss-2015-01.xml
```

---

## API Reference

### Ingest a Filing

```
POST /api/filings/ingest?async=true
Content-Type: application/json

{
  "cik": "0001435064",
  "companyName": "CEMTREX INC",
  "fiscalYearEnd": "0930",
  "accessionNumber": "0001144204-15-005114",
  "formType": "10-K/A",
  "filingDate": "2015-01-30",
  "periodOfReport": "2014-09-30",
  "filingUrl": "http://www.sec.gov/Archives/edgar/data/...",
  "description": "10-K/A"
}
```

**Response (async=true):**
```json
{ "jobId": "uuid", "status": "PENDING" }
```

**Response (async=false):**
```json
{ "status": "DONE" }
```

---

### Check Ingest Job Status

```
GET /api/filings/ingest/status/{jobId}
```

**Response:**
```json
{
  "id": "uuid",
  "status": "DONE",
  "message": "Ingested accession 0001144204-15-005114",
  "createdAt": "...",
  "updatedAt": "..."
}
```

Status values: `PENDING` → `PROCESSING` → `DONE` / `FAILED`

---

### List Filings for a Company

```
GET /api/filings?cik=0001435064
GET /api/filings?name=CEMTREX INC
GET /api/filings?cik=0001435064&formType=10-K
GET /api/filings?cik=0001435064&dateFrom=2015-01-01&dateTo=2015-12-31
GET /api/filings?name=CEMTREX INC&formType=10-K/A&dateFrom=2015-01-01
```

**Response:**
```json
{
  "company": {
    "cik": "0001435064",
    "name": "CEMTREX INC",
    "fiscalYearEnd": "0930",
    "updatedAt": "..."
  },
  "filings": [
    {
      "id": 1,
      "accessionNumber": "0001144204-15-005114",
      "formType": "10-K/A",
      "filingDate": "2015-01-30",
      "periodOfReport": "2014-09-30",
      "filingUrl": "http://...",
      "description": "10-K/A"
    }
  ]
}
```

---

### Soft-Delete a Filing

```
DELETE /api/filings/{id}
```

**Response:**
```json
{ "status": "deleted", "id": 1 }
```

---

## Design Decisions

### What data is stored and why

**Company (`companies` table):**
- `cik` — immutable primary key, uniquely identifies a company at the SEC
- `name` — may change (rebrands); always updated on ingest so latest name wins
- `fiscal_year_end` — may change; same update strategy as name
- `updated_at` — tracks when company info was last refreshed

**Filing (`filings` table):**
- `accession_number` — unique SEC identifier for a filing; used as idempotency key
- `form_type` — the document type (10-K, 10-Q, 8-K, etc.); primary filter field
- `filing_date` — when the document was filed; used for date-range filtering
- `period_of_report` — the reporting period the filing covers (different from filing date)
- `filing_url` — direct link to the filing index on SEC EDGAR
- `description` — short human-readable label from the RSS feed
- `deleted` — soft-delete flag; excluded from all queries when true

Fields intentionally omitted: raw XML content, individual XBRL file URLs (too granular), inline XBRL flags (not useful for search/filter).

### Out-of-order ingestion
`MERGE INTO ... KEY(accession_number)` makes every ingest idempotent. For companies, the same MERGE always overwrites `name` and `fiscal_year_end`, so the last-writer-wins strategy handles out-of-order data naturally.

### Indexes
- `(cik)` — primary lookup key for filings
- `(cik, filing_date)` — composite index for the common case of filtering by company + date range
- `(form_type)` — supports filtering by document type across all companies
- `(filing_date)` — supports date-range scans
- `(name)` on companies — supports name-based lookup

### Async ingestion
Each async request creates an `ingest_jobs` row and returns a `jobId` immediately (HTTP 202). A Spring `@Async` method processes the filing in a background thread and updates the job status to `DONE` or `FAILED`. This decouples the ingest script's throughput from database write latency.

### Soft deletion
`deleted = FALSE` is included in every `WHERE` clause on the filings table. Re-ingesting a soft-deleted accession number does not restore it (MERGE skips existing rows). To restore a filing it would need to be explicitly un-deleted via a separate admin endpoint.




commands 

1. cd "C:\Program Files\Maven\apache-maven-3.9.6\bin"
2.  .\mvn.cmd -f "e:\D Drive\company1\pom.xml" clean package -q
3. java -jar "e:\D Drive\company1\target\filings-1.0.0.jar"


4. cd "e:\D Drive\company1"
    python ingest.py

5. test it-> curl "http://localhost:8080/api/filings?cik=0001435064"

To run with Docker
Make sure Docker Desktop is running 


# Step 1 - build JAR
cd "C:\Program Files\Maven\apache-maven-3.9.6\bin"
.\mvn.cmd -f "e:\D Drive\company1\pom.xml" clean package -q

# Step 2 - start Docker
cd "e:\D Drive\company1"
docker-compose up --build

# Step 3
 Run ingest script (new terminal)
 python ingest.py