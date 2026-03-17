package com.company.filings.model;

import java.time.LocalDateTime;

public class Company {
    private String cik;
    private String name;
    private String fiscalYearEnd;
    private LocalDateTime updatedAt;

    public Company() {}

    public Company(String cik, String name, String fiscalYearEnd) {
        this.cik = cik;
        this.name = name;
        this.fiscalYearEnd = fiscalYearEnd;
    }

    public String getCik() { return cik; }
    public void setCik(String cik) { this.cik = cik; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFiscalYearEnd() { return fiscalYearEnd; }
    public void setFiscalYearEnd(String fiscalYearEnd) { this.fiscalYearEnd = fiscalYearEnd; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
