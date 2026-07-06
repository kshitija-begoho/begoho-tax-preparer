package com.begoho.taxpreparer.model;

public class IncomeFacts {
    private String salaryPeriod = "";
    private String salaryIncome = "";
    private String taxPaid = "";
    private String otherIncome = "";
    private String documentsReady = "Need to collect";
    private String notes = "";

    public String getSalaryPeriod() {
        return salaryPeriod;
    }

    public void setSalaryPeriod(String salaryPeriod) {
        this.salaryPeriod = salaryPeriod == null ? "" : salaryPeriod;
    }

    public String getSalaryIncome() {
        return salaryIncome;
    }

    public void setSalaryIncome(String salaryIncome) {
        this.salaryIncome = salaryIncome == null ? "" : salaryIncome;
    }

    public String getTaxPaid() {
        return taxPaid;
    }

    public void setTaxPaid(String taxPaid) {
        this.taxPaid = taxPaid == null ? "" : taxPaid;
    }

    public String getOtherIncome() {
        return otherIncome;
    }

    public void setOtherIncome(String otherIncome) {
        this.otherIncome = otherIncome == null ? "" : otherIncome;
    }

    public String getDocumentsReady() {
        return documentsReady;
    }

    public void setDocumentsReady(String documentsReady) {
        this.documentsReady = documentsReady == null ? "Need to collect" : documentsReady;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes;
    }
}
