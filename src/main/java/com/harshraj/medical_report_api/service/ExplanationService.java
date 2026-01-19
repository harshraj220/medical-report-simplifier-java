package com.harshraj.medical_report_api.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.harshraj.medical_report_api.config.MedicalTestRule;
import com.harshraj.medical_report_api.model.explanation.ExplanationResult;
import com.harshraj.medical_report_api.model.normalization.NormalizationResult;
import com.harshraj.medical_report_api.model.normalization.NormalizedTest;
import org.springframework.stereotype.Service;

@Service
public class ExplanationService {

    private final MedicalKnowledgeBase knowledgeBase;

    public ExplanationService(MedicalKnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    public ExplanationResult explain(NormalizationResult normalization) {

        List<String> explanations = new ArrayList<>();
        List<String> summaryParts = new ArrayList<>();

        for (NormalizedTest test : normalization.getTests()) {

            // Only explain abnormal results for the summary
            // But provide detailed explanations for everything if needed.
            // Requirement says "simplified explanations".

            Optional<MedicalTestRule> ruleOpt = knowledgeBase.findByAlias(test.getName().toLowerCase());

            if (ruleOpt.isPresent()) {
                MedicalTestRule rule = ruleOpt.get();
                String status = test.getStatus().toLowerCase();

                // Get explanation template
                String text = rule.getExplanations().getOrDefault(status, "");

                if (!text.isEmpty()) {
                    explanations.add(text);
                }

                // Add to summary if abnormal
                if ("low".equals(status) || "high".equals(status)) {
                    summaryParts.add(status + " " + test.getName().toLowerCase());
                }
            }
        }

        String summary = "";
        if (!summaryParts.isEmpty()) {
            summary = String.join(" and ", summaryParts) + ".";
        } else {
            summary = "All tests appear within normal ranges.";
        }

        return new ExplanationResult(summary, explanations);
    }
}
