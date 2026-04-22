package com.example.screener;

import com.example.screener.indicator.RsiIndicator;
import com.example.screener.indicator.SmaIndicator;
import com.example.screener.indicator.MacdIndicator;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class IndicatorTest {

    @Test
    void rsiShouldBe100WhenOnlyGains() {
        RsiIndicator rsi = new RsiIndicator(3);
        List<Double> closes = List.of(10.0, 11.0, 12.0, 13.0);
        assertEquals(100.0, rsi.calculate(closes), 0.001);
    }

    @Test
    void smaShouldAverageLastNPeriods() {
        SmaIndicator sma = new SmaIndicator(3);
        List<Double> closes = List.of(10.0, 20.0, 30.0, 40.0, 50.0);
        assertEquals(40.0, sma.calculate(closes), 0.001); // avg of 30,40,50
    }

    @Test
    void macdShouldReturnThreeValues() {
        MacdIndicator macd = new MacdIndicator(3, 5, 2);
        List<Double> closes = List.of(10.0,11.0,12.0,11.5,13.0,14.0,13.5,15.0,14.5,16.0);
        double[] result = macd.calculate(closes);
        assertEquals(3, result.length);
    }

    @Test
    void rsiShouldThrowWhenInsufficientData() {
        RsiIndicator rsi = new RsiIndicator(14);
        assertThrows(IllegalArgumentException.class,
            () -> rsi.calculate(List.of(10.0, 11.0, 12.0)));
    }
}
