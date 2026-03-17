package com.company.filings.dto;

import java.time.LocalDate;

// Lean projection returned by the list endpoint - avoids over-fetching
public class FilingSummary {
    private Long id;
    private String accessionNumber;
    private String formType;
    private LocalDate filingDate;
    private String periodOfReport;
    private String filingUrl;
    private String description;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAccessionNumber() { return accessionNumber; }
    public void setAccessionNumber(String accessionNumber) { this.accessionNumber = accessionNumber; }

    public String getFormType() { return formType; }
    public void setFormType(String formType) { this.formType = formType; }

    public LocalDate getFilingDate() { return filingDate; }
    public void setFilingDate(LocalDate filingDate) { this.filingDate = filingDate; }

    public String getPeriodOfReport() { return periodOfReport; }
    public void setPeriodOfReport(String periodOfReport) { this.periodOfReport = periodOfReport; }

    public String getFilingUrl() { return filingUrl; }
    public void setFilingUrl(String filingUrl) { this.filingUrl = filingUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
