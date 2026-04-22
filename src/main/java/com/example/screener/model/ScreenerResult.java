package com.example.screener.model;

public record ScreenerResult(
    String symbol,
    double lastClose,
    double rsi14,
    double sma20,
    double sma50,
    double macd,
    double macdSignal,
    String signal   // BUY | SELL | HOLD
) {
    @Override
    public String toString() {
        return String.format(
            "%-12s | Close: %8.2f | RSI: %5.1f | SMA20: %8.2f | SMA50: %8.2f | MACD: %6.2f | Signal: %-4s | --> %-4s",
            symbol, lastClose, rsi14, sma20, sma50, macd, macdSignal, signal
        );
    }
}
