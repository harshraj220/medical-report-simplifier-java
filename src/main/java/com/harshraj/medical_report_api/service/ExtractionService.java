package com.harshraj.medical_report_api.service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.harshraj.medical_report_api.model.extraction.ExtractionResult;

@Service
public class ExtractionService {

    private final MedicalKnowledgeBase knowledgeBase;
    private Pattern patterns;

    public ExtractionService(MedicalKnowledgeBase knowledgeBase) {
        this.knowledgeBase = knowledgeBase;
    }

    // Initialize pattern after KB is ready
    private Pattern getPattern() {
        if (patterns == null) {
            // Collect all aliases
            // We want a regex like: (alias1|alias2|...)\s+[0-9]+...
            StringBuilder sb = new StringBuilder();
            sb.append("(");

            boolean first = true;
            for (var rule : knowledgeBase.getAllRules()) {
                for (String alias : rule.getAliases()) {
                    if (!first)
                        sb.append("|");
                    sb.append(Pattern.quote(alias));
                    first = false;
                }
            }
            sb.append(")");

            // Complete regex: Name + (Optional filler) + Value + (Optional Unit) +
            // (Optional Status)
            // Allow for separators like ":", "=", "is", "of", "level", "levels", "count"
            String regex = sb.toString()
                    + "(?:\\s+|\\s*[:=-]\\s*|\\s+(?:is|levels?|of|count|result|value|at|high|low|markedly|elevated|observed|shows|showing|:|\\s)+\\s*)+([0-9]+(?:,[0-9]+)*(?:\\.[0-9]+)?)\\s*([a-zA-Z/%]+)?\\s*\\(?([a-zA-Z]+)?\\)?";
            patterns = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        }
        return patterns;
    }

    public ExtractionResult extract(String inputText) {

        // 1. Basic cleanup
        String cleanedText = inputText.toLowerCase().replace("\n", " ");

        List<String> extractedTests = new ArrayList<>();

        // 2. Regex from KB
        Matcher matcher = getPattern().matcher(cleanedText);

        while (matcher.find()) {
            extractedTests.add(matcher.group());
        }

        // 3. Guardrail: nothing extracted → unprocessed
        if (extractedTests.isEmpty()) {
            // Only throw explanation if truly nothing found, but for API returning
            // "unprocessed" is handled by Controller or ExceptionHandler
            // The constraint says "hallucinated results are not added".
            // If we found nothing, we return nothing.
            // But strict requirement: "Final output must include normalized tests".
            // If input is garbage, we error.
            throw new IllegalStateException("hallucinated tests not present in input");
        }

        // 4. Confidence
        return new ExtractionResult(extractedTests, 0.80);
    }
}
