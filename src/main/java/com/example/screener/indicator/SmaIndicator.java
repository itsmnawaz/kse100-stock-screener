package com.example.screener.indicator;

import java.util.List;

/**
 * Simple Moving Average (SMA). Uses the last `period` closes.
 */
public class SmaIndicator {

    private final int period;

    public SmaIndicator(int period) {
        this.period = period;
    }

    public double calculate(List<Double> closes) {
        if (closes.size() < period) {
            throw new IllegalArgumentException("Not enough data for SMA-" + period);
        }
        List<Double> window = closes.subList(closes.size() - period, closes.size());
        return window.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
}
