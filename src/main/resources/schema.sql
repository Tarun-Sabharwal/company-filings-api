CREATE TABLE IF NOT EXISTS companies (
    cik             VARCHAR(20)  PRIMARY KEY,
    name            VARCHAR(255) NOT NULL,
    fiscal_year_end VARCHAR(10),
    updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS filings (
    id               BIGINT       AUTO_INCREMENT PRIMARY KEY,
    cik              VARCHAR(20)  NOT NULL,
    accession_number VARCHAR(50)  NOT NULL UNIQUE,
    form_type        VARCHAR(20)  NOT NULL,
    filing_date      DATE         NOT NULL,
    period_of_report VARCHAR(10),
    filing_url       VARCHAR(500),
    description      VARCHAR(500),
    deleted          BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cik) REFERENCES companies(cik)
);

CREATE TABLE IF NOT EXISTS ingest_jobs (
    id         VARCHAR(36)  PRIMARY KEY,
    status     VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    message    VARCHAR(500),
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
