package com.harshraj.medical_report_api.guardrail;

import java.util.List;

public class ExtractionGuardrail {

    public static void validateExtractedTests(List<?> tests) {
        if (tests == null || tests.isEmpty()) {
            throw new IllegalStateException("No valid medical test values detected");
        }
    }
}
