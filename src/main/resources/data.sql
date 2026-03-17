-- These INSERT ... SELECT statements create indexes only if they don't exist yet.
-- Safe to run on every startup.
SELECT IF(
    NOT EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'filings' AND index_name = 'idx_filings_cik'),
    'CREATE INDEX idx_filings_cik ON filings(cik)',
    'SELECT 1'
) INTO @sql; PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT IF(
    NOT EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'filings' AND index_name = 'idx_filings_form_type'),
    'CREATE INDEX idx_filings_form_type ON filings(form_type)',
    'SELECT 1'
) INTO @sql; PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT IF(
    NOT EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'filings' AND index_name = 'idx_filings_filing_date'),
    'CREATE INDEX idx_filings_filing_date ON filings(filing_date)',
    'SELECT 1'
) INTO @sql; PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT IF(
    NOT EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'filings' AND index_name = 'idx_filings_cik_date'),
    'CREATE INDEX idx_filings_cik_date ON filings(cik, filing_date)',
    'SELECT 1'
) INTO @sql; PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT IF(
    NOT EXISTS (SELECT 1 FROM information_schema.statistics WHERE table_schema = DATABASE() AND table_name = 'companies' AND index_name = 'idx_companies_name'),
    'CREATE INDEX idx_companies_name ON companies(name)',
    'SELECT 1'
) INTO @sql; PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
