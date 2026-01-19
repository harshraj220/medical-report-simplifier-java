package com.harshraj.medical_report_api.guardrail;

public class InputGuardrail {

    public static void validateText(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Input text is empty");
        }

        if (text.length() > 10_000) {
            throw new IllegalArgumentException("Input text too long");
        }
    }
}
