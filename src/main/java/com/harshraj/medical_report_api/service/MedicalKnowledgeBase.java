package com.harshraj.medical_report_api.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.harshraj.medical_report_api.config.MedicalTestRule;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class MedicalKnowledgeBase {

    private List<MedicalTestRule> rules;
    private final ObjectMapper objectMapper;

    public MedicalKnowledgeBase(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() throws IOException {
        ClassPathResource resource = new ClassPathResource("medical_tests.json");
        rules = objectMapper.readValue(resource.getInputStream(), new TypeReference<List<MedicalTestRule>>() {
        });
    }

    public Optional<MedicalTestRule> findByAlias(String rawName) {
        if (rawName == null || rules == null)
            return Optional.empty();

        String normalized = rawName.trim().toLowerCase();

        for (MedicalTestRule rule : rules) {
            // Check exact aliases
            if (rule.getAliases().contains(normalized)) {
                return Optional.of(rule);
            }
            // Simple fuzzy check (contains) first
            for (String alias : rule.getAliases()) {
                if (normalized.contains(alias) || alias.contains(normalized)) {
                    return Optional.of(rule);
                }
                // If close enough (Levenshtein distance)
                // Threshold: 0 for length <= 3 (exact match enforced by alias check above, but
                // we are in fuzzy loop)
                // Actually, strict alias check is already done.
                // For fuzzy:
                // If alias length <= 3 or name length <= 3, do NOT use Levenshtein 2. Max 0 or
                // 1.

                int dist = calculateLevenshtein(normalized, alias);
                int maxDist = 2;

                if (normalized.length() <= 3 || alias.length() <= 3) {
                    maxDist = 0; // Short strings must match exactly (handled by aliases.contains) or via
                                 // substring
                } else if (normalized.length() <= 5) {
                    maxDist = 1;
                }

                if (dist <= maxDist) {
                    return Optional.of(rule);
                }
            }
        }
        return Optional.empty();
    }

    public List<MedicalTestRule> getAllRules() {
        return rules;
    }

    // Basic Levenshtein implementation for future enhancements
    private int calculateLevenshtein(String x, String y) {
        int[][] dp = new int[x.length() + 1][y.length() + 1];
        for (int i = 0; i <= x.length(); i++)
            dp[i][0] = i;
        for (int j = 0; j <= y.length(); j++)
            dp[0][j] = j;

        for (int i = 1; i <= x.length(); i++) {
            for (int j = 1; j <= y.length(); j++) {
                int cost = (x.charAt(i - 1) == y.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
            }
        }
        return dp[x.length()][y.length()];
    }
}
