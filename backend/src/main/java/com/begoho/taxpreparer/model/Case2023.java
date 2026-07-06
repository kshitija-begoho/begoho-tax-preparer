package com.begoho.taxpreparer.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Case2023 {
    private int taxYear = 2023;
    private TravelFacts travel = new TravelFacts();
    private IncomeFacts income = new IncomeFacts();
    private Map<String, Map<String, IndiaDocumentItem>> indiaDocuments = new LinkedHashMap<>();
    private Map<String, ReviewItem> itrChecks = new LinkedHashMap<>();
    private AmendmentDecision amendment = new AmendmentDecision();

    public int getTaxYear() {
        return taxYear;
    }

    public void setTaxYear(int taxYear) {
        this.taxYear = taxYear;
    }

    public TravelFacts getTravel() {
        return travel;
    }

    public void setTravel(TravelFacts travel) {
        this.travel = travel == null ? new TravelFacts() : travel;
    }

    public IncomeFacts getIncome() {
        return income;
    }

    public void setIncome(IncomeFacts income) {
        this.income = income == null ? new IncomeFacts() : income;
    }

    public Map<String, Map<String, IndiaDocumentItem>> getIndiaDocuments() {
        return indiaDocuments;
    }

    public void setIndiaDocuments(Map<String, Map<String, IndiaDocumentItem>> indiaDocuments) {
        this.indiaDocuments = indiaDocuments == null ? new LinkedHashMap<>() : indiaDocuments;
    }

    public Map<String, ReviewItem> getItrChecks() {
        return itrChecks;
    }

    public void setItrChecks(Map<String, ReviewItem> itrChecks) {
        this.itrChecks = itrChecks == null ? new LinkedHashMap<>() : itrChecks;
    }

    public AmendmentDecision getAmendment() {
        return amendment;
    }

    public void setAmendment(AmendmentDecision amendment) {
        this.amendment = amendment == null ? new AmendmentDecision() : amendment;
    }
}
