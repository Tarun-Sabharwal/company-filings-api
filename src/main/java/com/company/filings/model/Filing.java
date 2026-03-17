package com.company.filings.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Filing {
    private Long id;
    private String cik;
    private String accessionNumber;
    private String formType;
    private LocalDate filingDate;
    private String periodOfReport;
    private String filingUrl;
    private String description;
    private boolean deleted;
    private LocalDateTime createdAt;

    public Filing() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCik() { return cik; }
    public void setCik(String cik) { this.cik = cik; }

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

    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
