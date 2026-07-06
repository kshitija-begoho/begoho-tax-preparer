

package com.begoho.taxpreparer.controller;

import com.begoho.taxpreparer.model.Case2023;
import com.begoho.taxpreparer.model.IndiaDocumentSchema;
import com.begoho.taxpreparer.model.SptResult;
import com.begoho.taxpreparer.model.TravelFacts;
import com.begoho.taxpreparer.service.CaseService;
import com.begoho.taxpreparer.service.IndiaDocumentCatalog;
import com.begoho.taxpreparer.service.SptService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cases/2023")
@CrossOrigin(origins = "*")
public class CaseController {
    private final CaseService caseService;
    private final SptService sptService;
    private final IndiaDocumentCatalog documentCatalog;

    public CaseController(CaseService caseService, SptService sptService, IndiaDocumentCatalog documentCatalog) {
        this.caseService = caseService;
        this.sptService = sptService;
        this.documentCatalog = documentCatalog;
    }

    @GetMapping
    public Case2023 getCase() {
        return caseService.getCase();
    }

    @PutMapping
    public Case2023 saveCase(@RequestBody Case2023 taxCase) {
        return caseService.saveCase(taxCase);
    }

    @DeleteMapping
    public Case2023 resetCase() {
        return caseService.resetCase();
    }

    @PostMapping("/substantial-presence")
    public SptResult calculateSubstantialPresence(@Valid @RequestBody TravelFacts facts) {
        return sptService.calculate(facts);
    }

    @GetMapping("/documents/schema")
    public IndiaDocumentSchema documentSchema() {
        return documentCatalog.schema();
    }
}
