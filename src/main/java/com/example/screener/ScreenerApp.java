package com.example.screener;

import com.example.screener.alert.AlertEngine;
import com.example.screener.model.ScreenerResult;
import com.example.screener.screener.StockScreener;

import java.util.List;

public class ScreenerApp {

    private static final List<String> KSE_100_WATCHLIST = List.of(
        "OGDC", "HBL", "MCB", "ENGRO", "PPL",
        "LUCK", "UBL", "PSO", "NESTLE", "FFBL"
    );

    public static void main(String[] args) {
        StockScreener screener = new StockScreener();
        AlertEngine alertEngine = new AlertEngine();

        System.out.println("Running KSE-100 screener on " + KSE_100_WATCHLIST.size() + " symbols...\n");

        List<ScreenerResult> results = KSE_100_WATCHLIST.stream()
            .map(symbol -> {
                System.out.println("Screening: " + symbol);
                return screener.screen(symbol);
            })
            .toList();

        alertEngine.process(results);
    }
}
