package com.company.filings.repository;

import com.company.filings.dto.FilingSummary;
import com.company.filings.model.Company;
import com.company.filings.model.IngestJob;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class FilingRepository {

    private final JdbcTemplate jdbc;

    public FilingRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ── Company ──────────────────────────────────────────────────────────────

    /**
     * Upsert company: always update name and fiscal_year_end so the latest
     * ingested data wins (data may arrive out of order).
     */
    public void upsertCompany(String cik, String name, String fiscalYearEnd) {
        jdbc.update(
            "INSERT INTO companies (cik, name, fiscal_year_end) VALUES (?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE name = VALUES(name), fiscal_year_end = VALUES(fiscal_year_end)",
            cik, name, fiscalYearEnd);
    }

    public Company findCompanyByCik(String cik) {
        List<Company> results = jdbc.query(
            "SELECT cik, name, fiscal_year_end, updated_at FROM companies WHERE cik = ?",
            companyMapper(), cik);
        return results.isEmpty() ? null : results.get(0);
    }

    public Company findCompanyByName(String name) {
        List<Company> results = jdbc.query(
            "SELECT cik, name, fiscal_year_end, updated_at FROM companies WHERE LOWER(name) = LOWER(?)",
            companyMapper(), name);
        return results.isEmpty() ? null : results.get(0);
    }

    // ── Filing ────────────────────────────────────────────────────────────────

    /**
     * Upsert filing by accession_number — makes re-ingestion idempotent.
     */
    public void upsertFiling(String cik, String accessionNumber, String formType,
                             String filingDate, String periodOfReport,
                             String filingUrl, String description) {
        jdbc.update(
            "INSERT IGNORE INTO filings (cik, accession_number, form_type, filing_date, period_of_report, filing_url, description, deleted) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, FALSE)",
            cik, accessionNumber, formType, filingDate, periodOfReport, filingUrl, description);
    }

    /**
     * List filings for a company with optional filters.
     * Only returns non-deleted filings, ordered newest-first.
     */
    public List<FilingSummary> listFilings(String cik, String formType,
                                           String dateFrom, String dateTo) {
        StringBuilder sql = new StringBuilder(
            "SELECT id, accession_number, form_type, filing_date, period_of_report, filing_url, description" +
            " FROM filings WHERE cik = ? AND deleted = FALSE");

        List<Object> params = new ArrayList<Object>();
        params.add(cik);

        if (formType != null && !formType.trim().isEmpty()) {
            sql.append(" AND LOWER(form_type) = LOWER(?)");
            params.add(formType);
        }
        if (dateFrom != null && !dateFrom.trim().isEmpty()) {
            sql.append(" AND filing_date >= ?");
            params.add(dateFrom);
        }
        if (dateTo != null && !dateTo.trim().isEmpty()) {
            sql.append(" AND filing_date <= ?");
            params.add(dateTo);
        }

        sql.append(" ORDER BY filing_date DESC");

        return jdbc.query(sql.toString(), filingSummaryMapper(), params.toArray());
    }

    /** Soft-delete a filing by id */
    public int softDelete(Long id) {
        return jdbc.update("UPDATE filings SET deleted = TRUE WHERE id = ? AND deleted = FALSE", id);
    }

    // ── Ingest Job ────────────────────────────────────────────────────────────

    public void createJob(String jobId) {
        jdbc.update(
            "INSERT INTO ingest_jobs (id, status, created_at, updated_at) VALUES (?, 'PENDING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)",
            jobId);
    }

    public void updateJob(String jobId, String status, String message) {
        jdbc.update(
            "UPDATE ingest_jobs SET status = ?, message = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
            status, message, jobId);
    }

    public IngestJob findJob(String jobId) {
        List<IngestJob> results = jdbc.query(
            "SELECT id, status, message, created_at, updated_at FROM ingest_jobs WHERE id = ?",
            jobMapper(), jobId);
        return results.isEmpty() ? null : results.get(0);
    }

    // ── Row Mappers ───────────────────────────────────────────────────────────

    private RowMapper<Company> companyMapper() {
        return (rs, row) -> {
            Company c = new Company();
            c.setCik(rs.getString("cik"));
            c.setName(rs.getString("name"));
            c.setFiscalYearEnd(rs.getString("fiscal_year_end"));
            c.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
            return c;
        };
    }

    private RowMapper<FilingSummary> filingSummaryMapper() {
        return (rs, row) -> {
            FilingSummary f = new FilingSummary();
            f.setId(rs.getLong("id"));
            f.setAccessionNumber(rs.getString("accession_number"));
            f.setFormType(rs.getString("form_type"));
            f.setFilingDate(rs.getDate("filing_date").toLocalDate());
            f.setPeriodOfReport(rs.getString("period_of_report"));
            f.setFilingUrl(rs.getString("filing_url"));
            f.setDescription(rs.getString("description"));
            return f;
        };
    }

    private RowMapper<IngestJob> jobMapper() {
        return (rs, row) -> {
            IngestJob j = new IngestJob();
            j.setId(rs.getString("id"));
            j.setStatus(rs.getString("status"));
            j.setMessage(rs.getString("message"));
            j.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
            j.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
            return j;
        };
    }
}
