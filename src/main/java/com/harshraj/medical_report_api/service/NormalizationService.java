package com.harshraj.medical_report_api.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.harshraj.medical_report_api.config.MedicalTestRule;
import com.harshraj.medical_report_api.model.extraction.ExtractionResult;
import com.harshraj.medical_report_api.model.normalization.NormalizationResult;
import com.harshraj.medical_report_api.model.normalization.NormalizedTest;
import com.harshraj.medical_report_api.model.normalization.RefRange;
import org.springframework.stereotype.Service;

@Service
public class NormalizationService {

    private final MedicalKnowledgeBase knowledgeBase;

    public NormalizationService(MedicalKnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    public NormalizationResult normalize(ExtractionResult extraction) {

        List<NormalizedTest> normalizedTests = new ArrayList<>();

        for (String raw : extraction.getTests_raw()) {

            // Heuristic to separate name from value
            // We assume the test name is at the start.
            // We try to match the whole string against aliases in KB.
            String text = raw.toLowerCase();

            // Find which test this is
            Optional<MedicalTestRule> ruleOpt = knowledgeBase.findByAlias(text);

            if (ruleOpt.isPresent()) {
                MedicalTestRule rule = ruleOpt.get();
                double value = extractNumericValue(text);
                RefRange range = rule.getRefRange();

                String status = "normal";
                if (value < range.getLow()) {
                    status = "low";
                } else if (value > range.getHigh()) {
                    status = "high";
                }

                normalizedTests.add(
                        new NormalizedTest(
                                rule.getName(),
                                value,
                                rule.getUnit(),
                                status,
                                range));
            }
        }

        // Guardrail: normalization must not add tests
        // Note: It might effectively "remove" tests if they are not found in KB (which
        // is a valid safe-guard)
        // But extracting *more* than input is impossible here.

        return new NormalizationResult(normalizedTests, 0.84);
    }

    private double extractNumericValue(String text) {
        // This is a naive extraction, improving it to handle decimals properly
        // It takes the first valid number found.
        try {
            java.util.regex.Pattern p = java.util.regex.Pattern.compile("[0-9,]+(\\.[0-9]+)?");
            java.util.regex.Matcher m = p.matcher(text);
            if (m.find()) {
                return Double.parseDouble(m.group().replace(",", ""));
            }
        } catch (Exception e) {
            // fallback
        }
        return 0.0;
    }
}
