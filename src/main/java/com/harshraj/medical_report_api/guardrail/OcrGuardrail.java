package com.harshraj.medical_report_api.guardrail;

public class OcrGuardrail {

    public static void validateOcrOutput(String ocrText) {
        if (ocrText == null || ocrText.isBlank()) {
            throw new IllegalStateException("OCR failed to extract text from image");
        }
    }
}
