package com.harshraj.medical_report_api.model.normalization;

import java.util.List;

public class NormalizationResult {

    private List<NormalizedTest> tests;
    private double normalization_confidence;

    public NormalizationResult(List<NormalizedTest> tests, double normalization_confidence) {
        this.tests = tests;
        this.normalization_confidence = normalization_confidence;
    }

    public List<NormalizedTest> getTests() {
        return tests;
    }

    public double getNormalization_confidence() {
        return normalization_confidence;
    }
}
