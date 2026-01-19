package com.harshraj.medical_report_api.model.normalization;

public class NormalizedTest {

    private String name;
    private double value;
    private String unit;
    private String status;
    private RefRange ref_range;

    public NormalizedTest(
            String name,
            double value,
            String unit,
            String status,
            RefRange ref_range
    ) {
        this.name = name;
        this.value = value;
        this.unit = unit;
        this.status = status;
        this.ref_range = ref_range;
    }

    public String getName() {
        return name;
    }

    public double getValue() {
        return value;
    }

    public String getUnit() {
        return unit;
    }

    public String getStatus() {
        return status;
    }

    public RefRange getRef_range() {
        return ref_range;
    }
}
