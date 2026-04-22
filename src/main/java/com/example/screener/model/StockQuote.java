package com.example.screener.model;

import java.time.LocalDate;

public record StockQuote(
    String symbol,
    LocalDate date,
    double open,
    double high,
    double low,
    double close,
    long volume
) {}
