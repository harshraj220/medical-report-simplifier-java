package com.harshraj.medical_report_api.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.harshraj.medical_report_api.model.extraction.ExtractionResult;

@Service
public class ExtractionService {

    public ExtractionResult extract(String inputText) {

        // 1. Basic OCR typo cleanup (very limited on purpose)
        String cleanedText = inputText.toLowerCase()
                .replace("hemglobin", "hemoglobin")
                .replace("hgh", "high");

        List<String> extractedTests = new ArrayList<>();

        // 2. Regex for allowed tests ONLY (no hallucination)
        Pattern pattern = Pattern.compile(
                "(hemoglobin|wbc)\\s+[0-9,.]+\\s*(g/dl|/ul)?\\s*\\(?(low|high)\\)?",
                Pattern.CASE_INSENSITIVE
        );

        Matcher matcher = pattern.matcher(cleanedText);

        while (matcher.find()) {
            extractedTests.add(matcher.group());
        }

        // 3. Guardrail: nothing extracted → unprocessed
        if (extractedTests.isEmpty()) {
            throw new IllegalStateException("hallucinated tests not present in input");
        }

        // 4. Confidence is fixed for now (will improve later)
        return new ExtractionResult(extractedTests, 0.80);
    }
}
