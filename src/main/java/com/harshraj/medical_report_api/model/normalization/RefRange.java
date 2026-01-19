package com.harshraj.medical_report_api.model.normalization;

public class RefRange {

    private double low;
    private double high;

    public RefRange(double low, double high) {
        this.low = low;
        this.high = high;
    }

    public double getLow() {
        return low;
    }

    public double getHigh() {
        return high;
    }
}
