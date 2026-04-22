package com.example.screener.util;

import com.example.screener.model.StockQuote;

import java.time.LocalDate;
import java.util.*;

/**
 * Provides historical stock data.
 * In production, replace fetchQuotes() with a real PSX/KSE data API call.
 * Mock data is included so the screener runs without network access.
 */
public class StockDataProvider {

    private static final Random RNG = new Random(42);

    /**
     * Returns last `days` daily quotes for the given symbol.
     * Uses deterministic mock data seeded per symbol.
     */
    public List<StockQuote> fetchQuotes(String symbol, int days) {
        List<StockQuote> quotes = new ArrayList<>();
        double price = seedPrice(symbol);
        LocalDate date = LocalDate.now().minusDays(days);

        for (int i = 0; i < days; i++) {
            double change = (RNG.nextDouble() - 0.48) * price * 0.03;
            double open = price;
            double close = Math.max(1, price + change);
            double high = Math.max(open, close) * (1 + RNG.nextDouble() * 0.01);
            double low = Math.min(open, close) * (1 - RNG.nextDouble() * 0.01);
            long volume = 100_000L + (long) (RNG.nextDouble() * 900_000);

            quotes.add(new StockQuote(symbol, date.plusDays(i), open, high, low, close, volume));
            price = close;
        }
        return quotes;
    }

    private double seedPrice(String symbol) {
        return switch (symbol) {
            case "OGDC"  -> 185.50;
            case "HBL"   -> 145.20;
            case "MCB"   -> 210.80;
            case "ENGRO" -> 295.60;
            case "PPL"   -> 95.40;
            case "LUCK"  -> 540.30;
            case "UBL"   -> 175.90;
            case "PSO"   -> 320.10;
            case "NESTLE"-> 6800.00;
            case "FFBL"  -> 28.50;
            default      -> 100.0;
        };
    }
}
