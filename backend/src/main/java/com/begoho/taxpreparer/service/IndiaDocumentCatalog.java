package com.begoho.taxpreparer.service;

import com.begoho.taxpreparer.model.IndiaAssessmentYear;
import com.begoho.taxpreparer.model.IndiaDocumentDefinition;
import com.begoho.taxpreparer.model.IndiaDocumentItem;
import com.begoho.taxpreparer.model.IndiaDocumentSchema;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class IndiaDocumentCatalog {
    private final List<IndiaAssessmentYear> assessmentYears = List.of(
            new IndiaAssessmentYear("ay2023_24", "FY 2022-23 / AY 2023-24", "April 1, 2022 to March 31, 2023", "Evidence for Indian items dated Jan-Mar 2023."),
            new IndiaAssessmentYear("ay2024_25", "FY 2023-24 / AY 2024-25", "April 1, 2023 to March 31, 2024", "Evidence for Indian items dated Apr-Dec 2023.")
    );

    private final List<IndiaDocumentDefinition> documents = List.of(
            new IndiaDocumentDefinition("form16", "Form 16", "Salary and TDS support for possible US wage/foreign tax credit review."),
            new IndiaDocumentDefinition("salarySlips", "Salary slips", "Month-level evidence for Indian salary before and after US arrival."),
            new IndiaDocumentDefinition("ais", "AIS", "Evidence of reported Indian income, interest, dividends, securities, and TDS."),
            new IndiaDocumentDefinition("tis", "TIS", "Summary evidence for Indian reported values."),
            new IndiaDocumentDefinition("form26as", "Form 26AS", "TDS/TCS and tax payment support for foreign tax credit review."),
            new IndiaDocumentDefinition("bankStatements", "Bank statements / interest certificates", "Support for salary credits, savings interest, FD interest, and account balances."),
            new IndiaDocumentDefinition("mutualFundStatements", "Mutual fund CAS / capital gains", "Support for dividends, redemptions, gains, SIPs, and PFIC/Form 8621 review."),
            new IndiaDocumentDefinition("propertyDocs", "Property documents", "Support for rental income, self-occupied property, loan interest, taxes, and ownership."),
            new IndiaDocumentDefinition("epfNps", "EPF/NPS statements", "Support for foreign pension/retirement and foreign asset review."),
            new IndiaDocumentDefinition("filedItr", "Filed India ITR", "Optional cross-check evidence; Indian correction is out of current scope."),
            new IndiaDocumentDefinition("itrV", "ITR-V / acknowledgement", "Optional proof of India filing if needed by reviewer."),
            new IndiaDocumentDefinition("intimation143", "143(1) intimation", "Optional processing evidence if tax paid/refund needs support.")
    );

    public IndiaDocumentSchema schema() {
        return new IndiaDocumentSchema(assessmentYears, documents);
    }

    public void ensureDocumentMap(Map<String, Map<String, IndiaDocumentItem>> map) {
        for (IndiaAssessmentYear year : assessmentYears) {
            Map<String, IndiaDocumentItem> yearDocs = map.computeIfAbsent(year.id(), ignored -> new java.util.LinkedHashMap<>());
            for (IndiaDocumentDefinition document : documents) {
                yearDocs.computeIfAbsent(document.id(), ignored -> new IndiaDocumentItem());
            }
        }
    }

    public boolean isKnownAssessmentYear(String assessmentYearId) {
        return assessmentYears.stream().anyMatch(year -> year.id().equals(assessmentYearId));
    }

    public boolean isKnownDocumentType(String documentType) {
        return documents.stream().anyMatch(document -> document.id().equals(documentType));
    }
}
