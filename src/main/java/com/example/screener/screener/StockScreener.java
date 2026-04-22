package com.example.screener.screener;

import com.example.screener.indicator.MacdIndicator;
import com.example.screener.indicator.RsiIndicator;
import com.example.screener.indicator.SmaIndicator;
import com.example.screener.model.ScreenerResult;
import com.example.screener.model.StockQuote;
import com.example.screener.util.StockDataProvider;

import java.util.List;

public class StockScreener {

    private static final int RSI_PERIOD    = 14;
    private static final int SMA_SHORT     = 20;
    private static final int SMA_LONG      = 50;
    private static final int MACD_FAST     = 12;
    private static final int MACD_SLOW     = 26;
    private static final int MACD_SIGNAL   = 9;
    private static final int HISTORY_DAYS  = 100;

    private final StockDataProvider dataProvider = new StockDataProvider();
    private final RsiIndicator rsi   = new RsiIndicator(RSI_PERIOD);
    private final SmaIndicator sma20 = new SmaIndicator(SMA_SHORT);
    private final SmaIndicator sma50 = new SmaIndicator(SMA_LONG);
    private final MacdIndicator macd = new MacdIndicator(MACD_FAST, MACD_SLOW, MACD_SIGNAL);

    public ScreenerResult screen(String symbol) {
        List<StockQuote> quotes = dataProvider.fetchQuotes(symbol, HISTORY_DAYS);
        List<Double> closes = quotes.stream().map(StockQuote::close).toList();

        double rsiValue    = rsi.calculate(closes);
        double sma20Value  = sma20.calculate(closes);
        double sma50Value  = sma50.calculate(closes);
        double[] macdVals  = macd.calculate(closes);
        double macdValue   = macdVals[0];
        double signalValue = macdVals[1];
        double lastClose   = closes.get(closes.size() - 1);

        String signal = determineSignal(rsiValue, sma20Value, sma50Value, macdValue, signalValue, lastClose);

        return new ScreenerResult(symbol, lastClose, rsiValue, sma20Value, sma50Value, macdValue, signalValue, signal);
    }

    /**
     * Signal logic:
     * BUY  — RSI < 35 AND price > SMA20 AND MACD crosses above signal
     * SELL — RSI > 65 AND price < SMA20 AND MACD crosses below signal
     * HOLD — everything else
     */
    private String determineSignal(double rsi, double sma20, double sma50,
                                   double macd, double signal, double price) {
        boolean bullishMacd = macd > signal;
        boolean bearishMacd = macd < signal;
        boolean aboveSma20  = price > sma20;
        boolean belowSma20  = price < sma20;

        if (rsi < 35 && aboveSma20 && bullishMacd) return "BUY";
        if (rsi > 65 && belowSma20 && bearishMacd) return "SELL";
        return "HOLD";
    }
}
