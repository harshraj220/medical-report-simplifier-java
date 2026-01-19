package com.harshraj.medical_report_api.config;

import com.harshraj.medical_report_api.model.normalization.RefRange;
import java.util.List;
import java.util.Map;

public class MedicalTestRule {
    private String name;
    private List<String> aliases;
    private String unit;
    private RefRange refRange;
    private Map<String, String> explanations;

    public MedicalTestRule() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getAliases() {
        return aliases;
    }

    public void setAliases(List<String> aliases) {
        this.aliases = aliases;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public RefRange getRefRange() {
        return refRange;
    }

    public void setRefRange(RefRange refRange) {
        this.refRange = refRange;
    }

    public Map<String, String> getExplanations() {
        return explanations;
    }

    public void setExplanations(Map<String, String> explanations) {
        this.explanations = explanations;
    }
}
