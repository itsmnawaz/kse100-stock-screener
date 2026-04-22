package com.example.screener.alert;

import com.example.screener.model.ScreenerResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Processes screener results and prints actionable alerts to console.
 * Extend this to push alerts via Telegram, email, or webhook.
 */
public class AlertEngine {

    private static final Logger log = LoggerFactory.getLogger(AlertEngine.class);

    public void process(List<ScreenerResult> results) {
        List<ScreenerResult> buys  = results.stream().filter(r -> "BUY".equals(r.signal())).toList();
        List<ScreenerResult> sells = results.stream().filter(r -> "SELL".equals(r.signal())).toList();

        System.out.println("\n========================================");
        System.out.println("         KSE-100 SCREENER ALERTS");
        System.out.println("========================================\n");

        if (buys.isEmpty() && sells.isEmpty()) {
            System.out.println("No actionable signals at this time. All HOLD.\n");
        }

        if (!buys.isEmpty()) {
            System.out.println("🟢  BUY SIGNALS (" + buys.size() + "):");
            buys.forEach(r -> System.out.println("   " + r));
        }

        if (!sells.isEmpty()) {
            System.out.println("\n🔴  SELL SIGNALS (" + sells.size() + "):");
            sells.forEach(r -> System.out.println("   " + r));
        }

        System.out.println("\n📊  FULL REPORT:");
        results.forEach(r -> System.out.println("   " + r));
        System.out.println("\n========================================\n");

        log.info("Alert processing complete. BUY={} SELL={} HOLD={}",
                buys.size(), sells.size(), results.size() - buys.size() - sells.size());
    }
}
