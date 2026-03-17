package com.company.filings.service;

import com.company.filings.dto.IngestRequest;
import com.company.filings.repository.FilingRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class FilingService {

    private final FilingRepository repo;

    public FilingService(FilingRepository repo) {
        this.repo = repo;
    }

    /** Synchronous ingest - used internally and by async wrapper */
    public void ingest(IngestRequest req) {
        repo.upsertCompany(req.getCik(), req.getCompanyName(), req.getFiscalYearEnd());
        repo.upsertFiling(
            req.getCik(),
            req.getAccessionNumber(),
            req.getFormType(),
            req.getFilingDate(),
            req.getPeriodOfReport(),
            req.getFilingUrl(),
            req.getDescription()
        );
    }

    /** Async ingest - runs in background thread pool, updates job status */
    @Async
    public void ingestAsync(String jobId, IngestRequest req) {
        try {
            repo.updateJob(jobId, "PROCESSING", null);
            ingest(req);
            repo.updateJob(jobId, "DONE", "Ingested accession " + req.getAccessionNumber());
        } catch (Exception e) {
            repo.updateJob(jobId, "FAILED", e.getMessage());
        }
    }
}
