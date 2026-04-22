package com.example.screener.indicator;

import java.util.List;

/**
 * Relative Strength Index (RSI) — Wilder's smoothing method.
 * Period 14 is standard. RSI < 30 = oversold (buy signal), RSI > 70 = overbought (sell signal).
 */
public class RsiIndicator {

    private final int period;

    public RsiIndicator(int period) {
        this.period = period;
    }

    public double calculate(List<Double> closes) {
        if (closes.size() < period + 1) {
            throw new IllegalArgumentException("Not enough data. Need at least " + (period + 1) + " closes.");
        }

        double avgGain = 0;
        double avgLoss = 0;

        // Initial average over first `period` changes
        for (int i = 1; i <= period; i++) {
            double change = closes.get(i) - closes.get(i - 1);
            if (change > 0) avgGain += change;
            else avgLoss += Math.abs(change);
        }
        avgGain /= period;
        avgLoss /= period;

        // Wilder's smoothing for remaining data
        for (int i = period + 1; i < closes.size(); i++) {
            double change = closes.get(i) - closes.get(i - 1);
            double gain = change > 0 ? change : 0;
            double loss = change < 0 ? Math.abs(change) : 0;
            avgGain = (avgGain * (period - 1) + gain) / period;
            avgLoss = (avgLoss * (period - 1) + loss) / period;
        }

        if (avgLoss == 0) return 100;
        double rs = avgGain / avgLoss;
        return 100 - (100 / (1 + rs));
    }
}
