
package com.begoho.taxpreparer.service;

import com.begoho.taxpreparer.model.Case2023;
import com.begoho.taxpreparer.model.DocumentStatus;
import com.begoho.taxpreparer.model.IndiaDocumentItem;
import com.begoho.taxpreparer.model.ReviewItem;
import com.begoho.taxpreparer.model.UploadedDocument;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class CaseService {
    private final ObjectMapper objectMapper;
    private final IndiaDocumentCatalog documentCatalog;
    private final Path casePath;

    public CaseService(ObjectMapper objectMapper, IndiaDocumentCatalog documentCatalog, @Value("${begoho.storage.root}") String storageRoot) {
        this.objectMapper = objectMapper;
        this.documentCatalog = documentCatalog;
        this.casePath = Path.of(storageRoot).resolve("case-2023.json").normalize();
    }

    public synchronized Case2023 getCase() {
        if (!Files.exists(casePath)) {
            return initializedCase();
        }
        try {
            Case2023 taxCase = objectMapper.readValue(casePath.toFile(), Case2023.class);
            normalize(taxCase);
            return taxCase;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to read 2023 case file", ex);
        }
    }

    public synchronized Case2023 saveCase(Case2023 taxCase) {
        normalize(taxCase);
        try {
            Files.createDirectories(casePath.getParent());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(casePath.toFile(), taxCase);
            return taxCase;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to save 2023 case file", ex);
        }
    }

    public synchronized Case2023 markDocumentReady(String assessmentYearId, String documentType, UploadedDocument uploadedDocument) {
        Case2023 taxCase = getCase();
        IndiaDocumentItem item = taxCase.getIndiaDocuments().get(assessmentYearId).get(documentType);
        item.setStatus(DocumentStatus.READY);
        item.setUploadedDocument(uploadedDocument);
        item.setNotes("Uploaded: " + uploadedDocument.originalFilename());
        return saveCase(taxCase);
    }

    public synchronized Case2023 resetCase() {
        Case2023 taxCase = initializedCase();
        saveCase(taxCase);
        return taxCase;
    }

    private Case2023 initializedCase() {
        Case2023 taxCase = new Case2023();
        normalize(taxCase);
        return taxCase;
    }

    private void normalize(Case2023 taxCase) {
        if (taxCase.getIndiaDocuments() == null) {
            taxCase.setIndiaDocuments(new LinkedHashMap<>());
        }
        documentCatalog.ensureDocumentMap(taxCase.getIndiaDocuments());
        if (taxCase.getItrChecks() == null) {
            taxCase.setItrChecks(new LinkedHashMap<>());
        }
        ensureItrChecks(taxCase.getItrChecks());
        taxCase.setTaxYear(2023);
    }

    private void ensureItrChecks(Map<String, ReviewItem> checks) {
        Map<String, String> defaults = new LinkedHashMap<>();
        defaults.put("form16", "Form 16 included");
        defaults.put("aisTis", "AIS/TIS reviewed");
        defaults.put("salaryMatched", "Indian salary matched");
        defaults.put("tdsMatched", "Indian tax paid matched");
        defaults.put("bankInterest", "Bank interest included");
        defaults.put("mutualFunds", "Mutual funds reviewed");
        defaults.put("property", "Property reviewed");
        defaults.put("epfNps", "EPF/NPS reviewed");
        defaults.keySet().forEach(key -> checks.computeIfAbsent(key, ignored -> new ReviewItem()));
    }
}

