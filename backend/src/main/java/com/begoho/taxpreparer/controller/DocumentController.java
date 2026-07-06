package com.begoho.taxpreparer.controller;

import com.begoho.taxpreparer.model.Case2023;
import com.begoho.taxpreparer.model.UploadedDocument;
import com.begoho.taxpreparer.service.CaseService;
import com.begoho.taxpreparer.service.FileStorageService;
import com.begoho.taxpreparer.service.IndiaDocumentCatalog;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/cases/2023/documents")
@CrossOrigin(origins = "*")
public class DocumentController {
    private final FileStorageService fileStorageService;
    private final CaseService caseService;
    private final IndiaDocumentCatalog documentCatalog;

    public DocumentController(FileStorageService fileStorageService, CaseService caseService, IndiaDocumentCatalog documentCatalog) {
        this.fileStorageService = fileStorageService;
        this.caseService = caseService;
        this.documentCatalog = documentCatalog;
    }

    @PostMapping(value = "/{assessmentYearId}/{documentType}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Case2023 uploadDocument(
            @PathVariable String assessmentYearId,
            @PathVariable String documentType,
            @RequestParam("file") MultipartFile file
    ) {
        if (!documentCatalog.isKnownAssessmentYear(assessmentYearId)) {
            throw new IllegalArgumentException("Unknown assessment year: " + assessmentYearId);
        }
        if (!documentCatalog.isKnownDocumentType(documentType)) {
            throw new IllegalArgumentException("Unknown document type: " + documentType);
        }
        UploadedDocument uploadedDocument = fileStorageService.store(assessmentYearId, documentType, file);
        return caseService.markDocumentReady(assessmentYearId, documentType, uploadedDocument);
    }
}
