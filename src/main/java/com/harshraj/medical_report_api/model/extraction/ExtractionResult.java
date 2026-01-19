package com.harshraj.medical_report_api.model.extraction;

import java.util.List;

public class ExtractionResult {

    private List<String> tests_raw;
    private double confidence;

    public ExtractionResult(List<String> tests_raw, double confidence) {
        this.tests_raw = tests_raw;
        this.confidence = confidence;
    }

    public List<String> getTests_raw() {
        return tests_raw;
    }

    public double getConfidence() {
        return confidence;
    }
}
