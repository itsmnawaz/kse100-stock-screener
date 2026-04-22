# KSE-100 Stock Screener CLI

A Java CLI tool that screens Pakistan Stock Exchange (KSE-100) stocks using technical indicators — RSI, SMA, and MACD — and generates BUY/SELL/HOLD signals.

## Features

- 📈 **RSI (14)** — Wilder's smoothing. RSI < 35 = oversold, RSI > 65 = overbought
- 📉 **SMA (20 & 50)** — Simple Moving Average crossover context
- 🔀 **MACD (12/26/9)** — Momentum and trend direction
- 🚦 **Signal Engine** — Combines all three indicators into BUY / SELL / HOLD
- 🔔 **Alert Engine** — Prints actionable alerts; extensible for Telegram/email
- 🧪 **Unit Tests** — JUnit 5 tests for all indicator calculations

## Signal Logic

| Signal | Condition |
|--------|-----------|
| **BUY**  | RSI < 35 AND price > SMA20 AND MACD > Signal line |
| **SELL** | RSI > 65 AND price < SMA20 AND MACD < Signal line |
| **HOLD** | All other conditions |

## Running

```bash
mvn compile exec:java -Dexec.mainClass="com.example.screener.ScreenerApp"
# or
mvn package && java -jar target/kse100-stock-screener-1.0.0.jar
```

## Sample Output

```
Running KSE-100 screener on 10 symbols...

========================================
         KSE-100 SCREENER ALERTS
========================================

🟢  BUY SIGNALS (2):
   OGDC         | Close:   184.20 | RSI:  32.4 | SMA20:   181.50 | SMA50:   179.80 | MACD:   1.20 | Signal:  0.90 | --> BUY
   PPL          | Close:    94.10 | RSI:  33.1 | SMA20:    91.30 | SMA50:    90.10 | MACD:   0.80 | Signal:  0.60 | --> BUY

📊  FULL REPORT:
   ...
```

## Extending to Real Data

Replace `StockDataProvider.fetchQuotes()` with a real HTTP call to PSX or a financial data API:

```java
// Example: fetch from a REST API
String url = "https://your-data-provider.com/api/quotes?symbol=" + symbol + "&days=" + days;
// Parse JSON response into List<StockQuote>
```

## Tech Stack

- Java 17
- OkHttp (HTTP client for real data integration)
- Jackson (JSON parsing)
- JUnit 5

## License

MIT
