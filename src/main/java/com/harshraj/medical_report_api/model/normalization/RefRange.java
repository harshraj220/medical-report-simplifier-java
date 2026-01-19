package com.harshraj.medical_report_api.model.normalization;

public class RefRange {

    private double low;
    private double high;

    public RefRange() {
    }

    public RefRange(double low, double high) {
        this.low = low;
        this.high = high;
    }

    public double getLow() {
        return low;
    }

    public void setLow(double low) {
        this.low = low;
    }

    public double getHigh() {
        return high;
    }

    public void setHigh(double high) {
        this.high = high;
    }
}
