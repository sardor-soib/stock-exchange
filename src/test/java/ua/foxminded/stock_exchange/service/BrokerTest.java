// src/test/java/ua/foxminded/stock_exchange/service/BrokerTest.java
package ua.foxminded.stock_exchange.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import ua.foxminded.stock_exchange.enums.ExchangeAction;
import ua.foxminded.stock_exchange.enums.TradingStyle;
import ua.foxminded.stock_exchange.model.Stock;
import ua.foxminded.stock_exchange.util.RandomProvider;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BrokerTest {

    private StockMarket marketMock;
    private CountDownLatch latchMock;
    private MockedStatic<RandomProvider> randomProviderMock;
    private Random randomMock;

    @BeforeEach
    void setup() {
        marketMock = mock(StockMarket.class);
        latchMock = mock(CountDownLatch.class);
        randomMock = mock(Random.class);

        randomProviderMock = mockStatic(RandomProvider.class);
        randomProviderMock.when(RandomProvider::random).thenReturn(randomMock);
    }

    @AfterEach
    void tearDown() {
        randomProviderMock.close();
    }

    @Test
    void broker_stopsWhenMarketStops() {
        when(marketMock.isRunning()).thenReturn(false);
        when(marketMock.getStocks()).thenReturn(new CopyOnWriteArrayList<>());

        Broker broker = new Broker("TestBroker", 1000.0, marketMock, TradingStyle.AGGRESSIVE, latchMock);
        broker.run();

        verify(latchMock, times(1)).countDown();
        verify(marketMock, never()).registerOperation(any(), any());
    }

    @Test
    void buy_purchasesAffordableStock() {
        Stock stock1 = mock(Stock.class);
        when(stock1.getName()).thenReturn("Stock1");
        when(stock1.getPrice()).thenReturn(100.0);
        when(stock1.getPrintablePrice()).thenReturn("$100.00");
        when(stock1.isStable()).thenReturn(true);

        when(marketMock.getStocks()).thenReturn(new CopyOnWriteArrayList<>(List.of(stock1)));
        when(randomMock.nextInt(1)).thenReturn(0);

        Broker broker = new Broker("TestBroker", 500.0, marketMock, TradingStyle.AGGRESSIVE, latchMock);

        Optional<Stock> result = broker.buy();

        assertTrue(result.isPresent());
        assertEquals(stock1, result.get());
        assertEquals(400.0, broker.getCapital(), 0.01);
        assertEquals(1, broker.getStocks().size());
    }

    @Test
    void buy_returnsEmptyWhenInsufficientCapital() {
        Stock stock1 = mock(Stock.class);
        when(stock1.getPrice()).thenReturn(1000.0);

        when(marketMock.getStocks()).thenReturn(new CopyOnWriteArrayList<>(List.of(stock1)));

        Broker broker = new Broker("TestBroker", 100.0, marketMock, TradingStyle.AGGRESSIVE, latchMock);

        Optional<Stock> result = broker.buy();

        assertFalse(result.isPresent());
        assertEquals(100.0, broker.getCapital(), 0.01);
        assertEquals(0, broker.getStocks().size());
    }

    @Test
    void buy_conservativeOnlyBuysStableStocks() {
        Stock stable = mock(Stock.class);
        Stock unstable = mock(Stock.class);
        when(stable.getName()).thenReturn("Stable");
        when(stable.getPrice()).thenReturn(100.0);
        when(stable.getPrintablePrice()).thenReturn("$100.00");
        when(stable.isStable()).thenReturn(true);
        when(unstable.getPrice()).thenReturn(100.0);
        when(unstable.isStable()).thenReturn(false);

        when(marketMock.getStocks()).thenReturn(new CopyOnWriteArrayList<>(List.of(stable, unstable)));
        when(randomMock.nextInt(1)).thenReturn(0);

        Broker broker = new Broker("TestBroker", 500.0, marketMock, TradingStyle.CONSERVATIVE, latchMock);

        Optional<Stock> result = broker.buy();

        assertTrue(result.isPresent());
        assertEquals(stable, result.get());
    }

    @Test
    void sell_sellsOwnedStock() {
        Stock stock1 = mock(Stock.class);
        when(stock1.getName()).thenReturn("Stock1");
        when(stock1.getPrice()).thenReturn(100.0, 150.0);
        when(stock1.getPrintablePrice()).thenReturn("$150.00");
        when(stock1.isStable()).thenReturn(true);

        when(marketMock.getStocks()).thenReturn(new CopyOnWriteArrayList<>(List.of(stock1)));
        when(randomMock.nextInt(1)).thenReturn(0);

        Broker broker = new Broker("TestBroker", 500.0, marketMock, TradingStyle.AGGRESSIVE, latchMock);

        broker.buy();
        assertEquals(350.0, broker.getCapital(), 0.01);

        Optional<Stock> result = broker.sell();

        assertTrue(result.isPresent());
        assertEquals(stock1, result.get());
        assertEquals(500.0, broker.getCapital(), 0.01);
        assertEquals(0, broker.getStocks().size());
    }

    @Test
    void sell_returnsEmptyWhenNoStocksOwned() {
        Broker broker = new Broker("TestBroker", 500.0, marketMock, TradingStyle.AGGRESSIVE, latchMock);

        Optional<Stock> result = broker.sell();

        assertFalse(result.isPresent());
        assertEquals(500.0, broker.getCapital(), 0.01);
    }

    @Test
    void sell_conservativeSellsUnstableStocks() {
        Stock stable = mock(Stock.class);
        Stock unstable = mock(Stock.class);
        when(stable.getPrice()).thenReturn(100.0);
        when(stable.isStable()).thenReturn(true);
        when(unstable.getName()).thenReturn("Unstable");
        when(unstable.getPrice()).thenReturn(100.0);
        when(unstable.getPrintablePrice()).thenReturn("$100.00");
        when(unstable.isStable()).thenReturn(false);

        when(randomMock.nextInt(1)).thenReturn(0);

        Broker broker = new Broker("TestBroker", 500.0, marketMock, TradingStyle.CONSERVATIVE, latchMock);
        broker.getStocks().add(stable);
        broker.getStocks().add(unstable);

        Optional<Stock> result = broker.sell();

        assertTrue(result.isPresent());
        assertEquals(unstable, result.get());
        assertEquals(1, broker.getStocks().size());
        assertTrue(broker.getStocks().contains(stable));
    }

    @Test
    void makeTransaction_buySuccessfully() {
        Stock stock = mock(Stock.class);
        when(stock.getName()).thenReturn("Stock1");
        when(stock.getPrice()).thenReturn(100.0);
        when(stock.getPrintablePrice()).thenReturn("$100.00");
        when(stock.isStable()).thenReturn(true);

        when(marketMock.getStocks()).thenReturn(new CopyOnWriteArrayList<>(List.of(stock)));
        when(randomMock.nextInt(1)).thenReturn(0);

        Broker broker = new Broker("TestBroker", 500.0, marketMock, TradingStyle.AGGRESSIVE, latchMock);

        broker.makeTransaction(ExchangeAction.BUY);

        verify(marketMock, times(1)).registerOperation(ExchangeAction.BUY, stock);
        assertEquals(1, broker.getTransactions());
        assertEquals(1, broker.getTransactionHistory().size());
    }

    @Test
    void makeTransaction_sellSuccessfully() {
        Stock stock = mock(Stock.class);
        when(stock.getName()).thenReturn("Stock1");
        when(stock.getPrice()).thenReturn(100.0);
        when(stock.getPrintablePrice()).thenReturn("$100.00");
        when(stock.isStable()).thenReturn(true);

        when(randomMock.nextInt(1)).thenReturn(0);

        Broker broker = new Broker("TestBroker", 500.0, marketMock, TradingStyle.AGGRESSIVE, latchMock);
        broker.getStocks().add(stock);

        broker.makeTransaction(ExchangeAction.SELL);

        verify(marketMock, times(1)).registerOperation(ExchangeAction.SELL, stock);
        assertEquals(1, broker.getTransactions());
        assertEquals(1, broker.getTransactionHistory().size());
    }

    @Test
    void getStockValue_calculatesCorrectly() {
        Stock stock1 = mock(Stock.class);
        Stock stock2 = mock(Stock.class);
        when(stock1.getPrice()).thenReturn(100.0);
        when(stock2.getPrice()).thenReturn(200.0);

        Broker broker = new Broker("TestBroker", 500.0, marketMock, TradingStyle.AGGRESSIVE, latchMock);
        broker.getStocks().add(stock1);
        broker.getStocks().add(stock2);

        Double value = broker.getStockValue();

        assertEquals(300.0, value, 0.01);
    }

    @Test
    void run_completesSuccessfullyAndCountsDown() {
        Stock stock = mock(Stock.class);
        when(stock.getName()).thenReturn("Stock1");
        when(stock.getPrice()).thenReturn(100.0);
        when(stock.getPrintablePrice()).thenReturn("$100.00");
        when(stock.isStable()).thenReturn(true);

        when(marketMock.isRunning()).thenReturn(true, false);
        when(marketMock.getStocks()).thenReturn(new CopyOnWriteArrayList<>(List.of(stock)));
        when(randomMock.nextBoolean()).thenReturn(true);
        when(randomMock.nextInt(1)).thenReturn(0);

        Broker broker = new Broker("TestBroker", 500.0, marketMock, TradingStyle.AGGRESSIVE, latchMock);

        broker.run();

        verify(latchMock, times(1)).countDown();
        assertTrue(broker.getTransactions() > 0);
    }
}
