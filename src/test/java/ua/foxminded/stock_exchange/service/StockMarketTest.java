package ua.foxminded.stock_exchange.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import ua.foxminded.stock_exchange.config.AppConfig;
import ua.foxminded.stock_exchange.enums.ExchangeAction;
import ua.foxminded.stock_exchange.model.Stock;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StockMarketTest {

    private final List<StockMarket> createdMarkets = new ArrayList<>();
    private MockedStatic<AppConfig> appConfigMock;

    private static void setRunning(StockMarket market, boolean running) throws Exception {
        Field f = StockMarket.class.getDeclaredField("isRunning");
        f.setAccessible(true);
        AtomicBoolean ab = (AtomicBoolean) f.get(market);
        ab.set(running);
    }

    @BeforeEach
    void setup() {
        appConfigMock = mockStatic(AppConfig.class);
        appConfigMock.when(AppConfig::getMarketThreadPoolSize).thenReturn(2);
        appConfigMock.when(AppConfig::getMarketDefaultIndex).thenReturn(100.0);
        appConfigMock.when(AppConfig::getDoubleFormatPattern).thenReturn("%.2f");
    }

    @AfterEach
    void tearDown() throws Exception {
        appConfigMock.close();
        for (StockMarket m : createdMarkets) {
            m.closeMarket(null, null);
        }
        createdMarkets.clear();
    }

    private StockMarket newMarket(List<Stock> stocks, int threshold) {
        StockMarket m = new StockMarket("TestMarket", threshold, stocks);
        createdMarkets.add(m);
        return m;
    }

    @Test
    void registerOperation_buyRemovesStockAndCallsHook() {
        Stock s1 = mock(Stock.class);
        Stock s2 = mock(Stock.class);
        when(s1.getPrice()).thenReturn(100.0);
        when(s2.getPrice()).thenReturn(100.0);

        StockMarket market = newMarket(List.of(s1, s2), 50);

        assertEquals(2, market.getStocks().size());

        market.registerOperation(ExchangeAction.BUY, s1);

        assertEquals(1, market.getStocks().size());
        verify(s1, times(1)).stockBought();
        verify(s1, never()).stockSold();
    }

    @Test
    void registerOperation_sellAddsStockAndCallsHook() {
        Stock s1 = mock(Stock.class);
        Stock s2 = mock(Stock.class);
        when(s1.getPrice()).thenReturn(100.0);
        when(s2.getPrice()).thenReturn(100.0);

        StockMarket market = newMarket(List.of(s1, s2), 50);

        market.registerOperation(ExchangeAction.BUY, s1);
        assertEquals(1, market.getStocks().size());

        market.registerOperation(ExchangeAction.SELL, s1);

        assertEquals(2, market.getStocks().size());
        verify(s1, times(1)).stockSold();
    }

    @Test
    void updateIndex_crashWhenDropReachesThreshold() {
        Stock s1 = mock(Stock.class);
        Stock s2 = mock(Stock.class);
        when(s1.getPrice()).thenReturn(100.0, 80.0);
        when(s2.getPrice()).thenReturn(100.0, 80.0);

        StockMarket market = newMarket(List.of(s1, s2), 15);

        assertTrue(market.isRunning());

        market.updateIndex();

        assertFalse(market.isRunning());
    }

    @Test
    void randomEventOccurs_doesNothingWhenStopped() throws Exception {
        Stock s1 = mock(Stock.class);
        when(s1.getPrice()).thenReturn(100.0);

        StockMarket market = newMarket(List.of(s1), 50);

        setRunning(market, false);

        reset(s1);
        market.randomEventOccurs();

        verifyNoInteractions(s1);
    }

    @Test
    void closeMarket_cancelsProvidedFutures() throws InterruptedException {
        Stock s1 = mock(Stock.class);
        when(s1.getPrice()).thenReturn(100.0);

        StockMarket market = newMarket(List.of(s1), 50);

        ScheduledFuture<?> eventFuture = mock(ScheduledFuture.class);
        ScheduledFuture<?> timeoutFuture = mock(ScheduledFuture.class);

        market.closeMarket(timeoutFuture, eventFuture);

        verify(eventFuture, atLeastOnce()).cancel(true);
        verify(timeoutFuture, atLeastOnce()).cancel(true);
    }
}
