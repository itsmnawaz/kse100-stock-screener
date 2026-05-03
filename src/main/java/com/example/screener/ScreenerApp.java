package com.example.screener;

import com.example.screener.alert.AlertEngine;
import com.example.screener.model.ScreenerResult;
import com.example.screener.screener.StockScreener;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ScreenerApp {

    private static final List<String> KSE_100_WATCHLIST = List.of(
        "OGDC", "HBL", "MCB", "ENGRO", "PPL",
        "LUCK", "UBL", "PSO", "NESTLE", "FFBL"
    );

    // Default interval: 5 minutes. Override via CLI arg: java -jar app.jar 10
    private static final int DEFAULT_INTERVAL_MINUTES = 5;

    private static final DateTimeFormatter TIMESTAMP =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) throws Exception {
        int intervalMinutes = parseInterval(args);

        StockScreener screener = new StockScreener();
        AlertEngine alertEngine = new AlertEngine();
        AtomicInteger runCount = new AtomicInteger(0);

        printBanner(intervalMinutes);

        // Graceful shutdown on Ctrl+C
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println(
                "\n[" + now() + "] Screener stopped after " + runCount.get() + " run(s). Goodbye.");
        }));

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

        Runnable screeningTask = () -> {
            int run = runCount.incrementAndGet();
            System.out.println("\n╔══════════════════════════════════════════════╗");
            System.out.printf( "  Run #%-3d  |  %s%n", run, now());
            System.out.println("╚══════════════════════════════════════════════╝");

            try {
                List<ScreenerResult> results = KSE_100_WATCHLIST.stream()
                    .map(symbol -> {
                        System.out.println("  Screening: " + symbol + "...");
                        return screener.screen(symbol);
                    })
                    .toList();

                alertEngine.process(results);

                System.out.println(
                    "[" + now() + "] Next run in " + intervalMinutes + " minute(s). Press Ctrl+C to stop.");

            } catch (Exception e) {
                // Log error but do NOT crash the scheduler — keep running on next interval
                System.err.println("[" + now() + "] ERROR in run #" + run + ": " + e.getMessage());
                e.printStackTrace();
            }
        };

        // Run immediately (delay=0), then repeat every intervalMinutes
        ScheduledFuture<?> future = scheduler.scheduleAtFixedRate(
            screeningTask,
            0,               // initial delay — runs right away
            intervalMinutes,
            TimeUnit.MINUTES
        );

        // Block main thread; scheduler runs in background thread
        try {
            future.get(); // waits indefinitely until Ctrl+C or fatal error
        } catch (Exception e) {
            // Expected on shutdown — do nothing
        } finally {
            scheduler.shutdownNow();
        }
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private static int parseInterval(String[] args) {
        if (args.length > 0) {
            try {
                int val = Integer.parseInt(args[0]);
                if (val < 1) throw new IllegalArgumentException("must be >= 1");
                return val;
            } catch (Exception e) {
                System.err.println(
                    "Invalid interval '" + args[0] + "', defaulting to " + DEFAULT_INTERVAL_MINUTES + " minutes.");
            }
        }
        return DEFAULT_INTERVAL_MINUTES;
    }

    private static void printBanner(int intervalMinutes) {
        System.out.println("╔════════════════════════════════════════════════════╗");
        System.out.println("║       KSE-100 Stock Screener  —  Continuous        ║");
        System.out.println("╚════════════════════════════════════════════════════╝");
        System.out.println("  Symbols   : " + String.join(", ", KSE_100_WATCHLIST));
        System.out.println("  Interval  : every " + intervalMinutes + " minute(s)");
        System.out.println("  Indicators: RSI(14)  SMA(20/50)  MACD(12/26/9)");
        System.out.println("  Started   : " + now());
        System.out.println("  Stop      : Ctrl+C");
        System.out.println("────────────────────────────────────────────────────");
    }

    private static String now() {
        return LocalDateTime.now().format(TIMESTAMP);
    }
}
