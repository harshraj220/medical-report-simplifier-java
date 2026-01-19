package com.harshraj.medical_report_api.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.harshraj.medical_report_api.model.explanation.ExplanationResult;
import com.harshraj.medical_report_api.model.normalization.NormalizationResult;
import com.harshraj.medical_report_api.model.normalization.NormalizedTest;

@Service
public class ExplanationService {

    public ExplanationResult explain(NormalizationResult normalization) {

        List<String> explanations = new ArrayList<>();
        List<String> summaryParts = new ArrayList<>();

        for (NormalizedTest test : normalization.getTests()) {

            if ("Hemoglobin".equals(test.getName()) && "low".equals(test.getStatus())) {
                explanations.add("Low hemoglobin may relate to anemia.");
                summaryParts.add("low hemoglobin");
            }

            if ("WBC".equals(test.getName()) && "high".equals(test.getStatus())) {
                explanations.add("High white blood cell count can occur with infections.");
                summaryParts.add("high white blood cell count");
            }
        }

        String summary = String.join(" and ", summaryParts) + ".";

        return new ExplanationResult(summary, explanations);
    }
}
