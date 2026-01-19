package com.harshraj.medical_report_api.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.harshraj.medical_report_api.model.extraction.ExtractionResult;
import com.harshraj.medical_report_api.model.normalization.NormalizationResult;
import com.harshraj.medical_report_api.model.normalization.NormalizedTest;
import com.harshraj.medical_report_api.model.normalization.RefRange;

@Service
public class NormalizationService {

    public NormalizationResult normalize(ExtractionResult extraction) {

        List<NormalizedTest> normalizedTests = new ArrayList<>();

        for (String raw : extraction.getTests_raw()) {

            String text = raw.toLowerCase();

            if (text.contains("hemoglobin")) {

                double value = extractNumericValue(text);
                RefRange range = new RefRange(12.0, 15.0);

                normalizedTests.add(
                        new NormalizedTest(
                                "Hemoglobin",
                                value,
                                "g/dL",
                                value < range.getLow() ? "low" :
                                value > range.getHigh() ? "high" : "normal",
                                range
                        )
                );

            } else if (text.contains("wbc")) {

                double value = extractNumericValue(text);
                RefRange range = new RefRange(4000, 11000);

                normalizedTests.add(
                        new NormalizedTest(
                                "WBC",
                                value,
                                "/uL",
                                value < range.getLow() ? "low" :
                                value > range.getHigh() ? "high" : "normal",
                                range
                        )
                );
            }
        }

        // Guardrail: normalization must not add tests
        if (normalizedTests.size() != extraction.getTests_raw().size()) {
            throw new IllegalStateException("hallucinated tests not present in input");
        }

        return new NormalizationResult(normalizedTests, 0.84);
    }

    private double extractNumericValue(String text) {
        String number = text.replaceAll("[^0-9.]", "");
        return Double.parseDouble(number);
    }
}
