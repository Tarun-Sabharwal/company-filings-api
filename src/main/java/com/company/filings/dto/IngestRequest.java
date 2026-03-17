package com.company.filings.dto;

public class IngestRequest {
    // Company fields
    private String cik;
    private String companyName;
    private String fiscalYearEnd;

    // Filing fields
    private String accessionNumber;
    private String formType;
    private String filingDate;      // ISO date: yyyy-MM-dd
    private String periodOfReport;  // yyyy-MM-dd or yyyyMM
    private String filingUrl;
    private String description;

    public String getCik() { return cik; }
    public void setCik(String cik) { this.cik = cik; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getFiscalYearEnd() { return fiscalYearEnd; }
    public void setFiscalYearEnd(String fiscalYearEnd) { this.fiscalYearEnd = fiscalYearEnd; }

    public String getAccessionNumber() { return accessionNumber; }
    public void setAccessionNumber(String accessionNumber) { this.accessionNumber = accessionNumber; }

    public String getFormType() { return formType; }
    public void setFormType(String formType) { this.formType = formType; }

    public String getFilingDate() { return filingDate; }
    public void setFilingDate(String filingDate) { this.filingDate = filingDate; }

    public String getPeriodOfReport() { return periodOfReport; }
    public void setPeriodOfReport(String periodOfReport) { this.periodOfReport = periodOfReport; }

    public String getFilingUrl() { return filingUrl; }
    public void setFilingUrl(String filingUrl) { this.filingUrl = filingUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
