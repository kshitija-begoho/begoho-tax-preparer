package com.begoho.taxpreparer.model;

public class ReviewItem {
    private String status = "Unknown";
    private String notes = "";

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status == null ? "Unknown" : status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes;
    }
}
