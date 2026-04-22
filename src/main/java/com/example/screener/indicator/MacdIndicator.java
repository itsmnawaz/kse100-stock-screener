package com.example.screener.indicator;

import java.util.ArrayList;
import java.util.List;

/**
 * MACD (Moving Average Convergence Divergence).
 * Standard settings: fast=12, slow=26, signal=9.
 * MACD Line  = EMA(12) - EMA(26)
 * Signal Line = EMA(9) of MACD Line
 * Histogram  = MACD - Signal
 */
public class MacdIndicator {

    private final int fastPeriod;
    private final int slowPeriod;
    private final int signalPeriod;

    public MacdIndicator(int fastPeriod, int slowPeriod, int signalPeriod) {
        this.fastPeriod = fastPeriod;
        this.slowPeriod = slowPeriod;
        this.signalPeriod = signalPeriod;
    }

    public double[] calculate(List<Double> closes) {
        List<Double> macdLine = new ArrayList<>();
        for (int i = slowPeriod - 1; i < closes.size(); i++) {
            List<Double> window = closes.subList(0, i + 1);
            double fastEma = ema(window, fastPeriod);
            double slowEma = ema(window, slowPeriod);
            macdLine.add(fastEma - slowEma);
        }
        double macdValue = macdLine.get(macdLine.size() - 1);
        double signalValue = ema(macdLine, signalPeriod);
        double histogram = macdValue - signalValue;
        return new double[]{macdValue, signalValue, histogram};
    }

    private double ema(List<Double> data, int period) {
        if (data.size() < period) return data.stream().mapToDouble(d -> d).average().orElse(0);
        double multiplier = 2.0 / (period + 1);
        double ema = data.subList(0, period).stream().mapToDouble(d -> d).average().orElse(0);
        for (int i = period; i < data.size(); i++) {
            ema = (data.get(i) - ema) * multiplier + ema;
        }
        return ema;
    }
}
