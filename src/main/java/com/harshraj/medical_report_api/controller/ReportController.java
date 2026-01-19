package com.harshraj.medical_report_api.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.harshraj.medical_report_api.model.explanation.ExplanationResult;
import com.harshraj.medical_report_api.model.extraction.ExtractionResult;
import com.harshraj.medical_report_api.model.normalization.NormalizationResult;
import com.harshraj.medical_report_api.model.request.ReportRequest;
import com.harshraj.medical_report_api.service.ExplanationService;
import com.harshraj.medical_report_api.service.ExtractionService;
import com.harshraj.medical_report_api.service.NormalizationService;

@RestController
@RequestMapping("/simplify")
public class ReportController {

    private final ExtractionService extractionService;
    private final NormalizationService normalizationService;
    private final ExplanationService explanationService;

    public ReportController(
            ExtractionService extractionService,
            NormalizationService normalizationService,
            ExplanationService explanationService
    ) {
        this.extractionService = extractionService;
        this.normalizationService = normalizationService;
        this.explanationService = explanationService;
    }

    @PostMapping
    public Map<String, Object> simplify(@RequestBody ReportRequest request) {

        ExtractionResult extraction = extractionService.extract(request.getText());
        NormalizationResult normalization = normalizationService.normalize(extraction);
        ExplanationResult explanation = explanationService.explain(normalization);

        return Map.of(
                "tests", normalization.getTests(),
                "summary", explanation.getSummary(),
                "status", "ok"
        );
    }
}
