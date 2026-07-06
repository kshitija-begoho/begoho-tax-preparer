package com.begoho.taxpreparer.model;

public class IndiaDocumentItem {
    private DocumentStatus status = DocumentStatus.NEEDED;
    private String notes = "";
    private UploadedDocument uploadedDocument;

    public DocumentStatus getStatus() {
        return status;
    }

    public void setStatus(DocumentStatus status) {
        this.status = status == null ? DocumentStatus.NEEDED : status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes;
    }

    public UploadedDocument getUploadedDocument() {
        return uploadedDocument;
    }

    public void setUploadedDocument(UploadedDocument uploadedDocument) {
        this.uploadedDocument = uploadedDocument;
    }
}
