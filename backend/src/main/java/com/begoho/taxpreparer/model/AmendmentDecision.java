package com.begoho.taxpreparer.model;

public class AmendmentDecision {
    private String decision = "Not reviewed yet";
    private String explanation = "";

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision == null ? "Not reviewed yet" : decision;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation == null ? "" : explanation;
    }
}
