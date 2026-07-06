package com.begoho.taxpreparer.model;

import java.util.List;

public record IndiaDocumentSchema(
        List<IndiaAssessmentYear> assessmentYears,
        List<IndiaDocumentDefinition> documents
) {
}
