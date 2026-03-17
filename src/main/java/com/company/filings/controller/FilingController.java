package com.company.filings.controller;

import com.company.filings.dto.FilingSummary;
import com.company.filings.dto.IngestRequest;
import com.company.filings.model.Company;
import com.company.filings.model.IngestJob;
import com.company.filings.repository.FilingRepository;
import com.company.filings.service.FilingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class FilingController {

    private final FilingService service;
    private final FilingRepository repo;

    public FilingController(FilingService service, FilingRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    // ── POST /api/filings/ingest ──────────────────────────────────────────────
    // Async ingest: returns a job ID immediately; processing happens in background.
    // Query param ?async=false for synchronous ingest (default: async=true).
    @PostMapping("/filings/ingest")
    public ResponseEntity<Map<String, Object>> ingest(@RequestBody IngestRequest req,
                                    @RequestParam(defaultValue = "true") boolean async) {
        if (req.getCik() == null || req.getAccessionNumber() == null || req.getFormType() == null) {
            Map<String, Object> err = new HashMap<String, Object>();
            err.put("error", "cik, accessionNumber, and formType are required");
            return ResponseEntity.badRequest().body(err);
        }

        Map<String, Object> body = new HashMap<String, Object>();
        if (async) {
            String jobId = UUID.randomUUID().toString();
            repo.createJob(jobId);
            service.ingestAsync(jobId, req);
            body.put("jobId", jobId);
            body.put("status", "PENDING");
            return ResponseEntity.accepted().body(body);
        } else {
            service.ingest(req);
            body.put("status", "DONE");
            return ResponseEntity.ok(body);
        }
    }

    // ── GET /api/filings/ingest/status/{jobId} ────────────────────────────────
    @GetMapping("/filings/ingest/status/{jobId}")
    public ResponseEntity<IngestJob> jobStatus(@PathVariable String jobId) {
        IngestJob job = repo.findJob(jobId);
        if (job == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(job);
    }

    // ── GET /api/filings ──────────────────────────────────────────────────────
    // List filings by CIK or company name, with optional filters.
    // Examples:
    //   GET /api/filings?cik=0001435064
    //   GET /api/filings?name=CEMTREX INC&formType=10-K&dateFrom=2015-01-01&dateTo=2015-12-31
    @GetMapping("/filings")
    public ResponseEntity<Map<String, Object>> listFilings(
            @RequestParam(required = false) String cik,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String formType,
            @RequestParam(required = false) String dateFrom,
            @RequestParam(required = false) String dateTo) {

        if (cik == null && name == null) {
            Map<String, Object> err = new HashMap<String, Object>();
            err.put("error", "Provide cik or name");
            return ResponseEntity.badRequest().body(err);
        }

        // Resolve CIK from name if needed
        if (cik == null) {
            Company company = repo.findCompanyByName(name);
            if (company == null) return ResponseEntity.notFound().build();
            cik = company.getCik();
        }

        Company company = repo.findCompanyByCik(cik);
        if (company == null) return ResponseEntity.notFound().build();

        List<FilingSummary> filings = repo.listFilings(cik, formType, dateFrom, dateTo);

        Map<String, Object> body = new HashMap<String, Object>();
        body.put("company", company);
        body.put("filings", filings);
        return ResponseEntity.ok(body);
    }

    // ── DELETE /api/filings/{id} ──────────────────────────────────────────────
    // Soft-delete: sets deleted=true, filing is excluded from all list queries.
    @DeleteMapping("/filings/{id}")
    public ResponseEntity<Map<String, Object>> deleteFiling(@PathVariable Long id) {
        int updated = repo.softDelete(id);
        if (updated == 0) return ResponseEntity.notFound().build();
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("status", "deleted");
        body.put("id", id);
        return ResponseEntity.ok(body);
    }
}
