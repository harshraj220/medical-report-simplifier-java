package com.harshraj.medical_report_api.model.explanation;

import java.util.List;

public class ExplanationResult {

    private String summary;
    private List<String> explanations;

    public ExplanationResult(String summary, List<String> explanations) {
        this.summary = summary;
        this.explanations = explanations;
    }

    public String getSummary() {
        return summary;
    }

    public List<String> getExplanations() {
        return explanations;
    }
}
