package com.harshraj.medical_report_api.controller;

import com.harshraj.medical_report_api.model.request.ReportRequest;
import com.harshraj.medical_report_api.model.extraction.ExtractionResult;
import com.harshraj.medical_report_api.model.normalization.NormalizationResult;
import com.harshraj.medical_report_api.model.explanation.ExplanationResult;
import com.harshraj.medical_report_api.service.ExtractionService;
import com.harshraj.medical_report_api.service.NormalizationService;
import com.harshraj.medical_report_api.service.ExplanationService;
import com.harshraj.medical_report_api.service.OcrService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/simplify")
public class MedicalReportController {

    private final ExtractionService extractionService;
    private final NormalizationService normalizationService;
    private final ExplanationService explanationService;
    private final OcrService ocrService;

    public MedicalReportController(
            ExtractionService extractionService,
            NormalizationService normalizationService,
            ExplanationService explanationService,
            OcrService ocrService) {
        this.extractionService = extractionService;
        this.normalizationService = normalizationService;
        this.explanationService = explanationService;
        this.ocrService = ocrService;
    }

    /* -------- TEXT INPUT -------- */
    @PostMapping
    public Map<String, Object> simplifyText(@RequestBody ReportRequest request) {

        ExtractionResult extraction = extractionService.extract(request.getText());
        NormalizationResult normalization = normalizationService.normalize(extraction);
        ExplanationResult explanation = explanationService.explain(normalization);

        return Map.of(
                "tests", normalization.getTests(),
                "summary", explanation.getSummary(),
                "detailed_explanations", explanation.getExplanations(),
                "status", "ok");
    }

    /* -------- IMAGE INPUT (OCR) -------- */
    @PostMapping("/image")
    public Map<String, Object> simplifyImage(
            @RequestParam("file") MultipartFile imageFile) {
        // 1. OCR
        String extractedText = ocrService.extractText(imageFile);

        // 2. Same pipeline as text
        ExtractionResult extraction = extractionService.extract(extractedText);
        NormalizationResult normalization = normalizationService.normalize(extraction);
        ExplanationResult explanation = explanationService.explain(normalization);

        return Map.of(
                "tests", normalization.getTests(),
                "summary", explanation.getSummary(),
                "detailed_explanations", explanation.getExplanations(),
                "status", "ok");
    }
}
