package ua.foxminded.stock_exchange.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.foxminded.stock_exchange.enums.ExchangeAction;
import ua.foxminded.stock_exchange.enums.TradingStyle;
import ua.foxminded.stock_exchange.model.ExchangeTransaction;
import ua.foxminded.stock_exchange.model.Stock;
import ua.foxminded.stock_exchange.util.DoubleUtil;
import ua.foxminded.stock_exchange.util.RandomProvider;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CountDownLatch;

public class Broker implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(Broker.class);
    private final Random random = RandomProvider.random();

    private final String name;
    private final StockMarket stockMarket;
    private final List<Stock> stocks = new ArrayList<>();
    private final List<ExchangeTransaction> transactionHistory = new ArrayList<>();
    private final CountDownLatch countDownLatch;
    private final TradingStyle tradingStyle;
    private Double capital;
    private Integer transactions = 0;

    public Broker(String name, Double initialCapital, StockMarket stockMarket, TradingStyle tradingStyle, CountDownLatch countDownLatch) {
        this.name = name;
        this.capital = initialCapital;
        this.stockMarket = stockMarket;
        this.tradingStyle = tradingStyle;
        this.countDownLatch = countDownLatch;
    }

    @Override
    public void run() {
        Thread.currentThread().setName(name);
        log.info("{} started trading with capital: {}", name, DoubleUtil.format(capital));

        try {
            while (stockMarket.isRunning()) {
                makeTransaction(random.nextBoolean() ? ExchangeAction.BUY : ExchangeAction.SELL);
                Thread.sleep(tradingStyle.getTimeToWait());
            }
            log.info("{} {} stopped trading. Total transactions: {}, Final capital: {}, stock value: {}",
                    name, tradingStyle.name(), transactions, DoubleUtil.format(capital), DoubleUtil.format(getStockValue()));
        } catch (InterruptedException e) {
            log.info("{} was interrupted and is stopping trading.", name);
            Thread.currentThread().interrupt();
        } finally {
            countDownLatch.countDown();
        }
    }

    public void makeTransaction(ExchangeAction action) {

        Optional<Stock> stock = Optional.empty();

        if (action == ExchangeAction.BUY && capital > 0.0 && !stockMarket.getStocks().isEmpty()) {
            stock = buy();

        } else if (action == ExchangeAction.SELL && !stocks.isEmpty()) {
            stock = sell();
        }

        if (stock.isPresent()) {
            stockMarket.registerOperation(action, stock.get());
            transactionHistory.add(new ExchangeTransaction(action, stock.get().getName(), stock.get().getPrice(), LocalDateTime.now()));
            transactions++;
        }
    }

    public Optional<Stock> buy() {
        List<Stock> availableStocks = stockMarket.getStocks().stream()
                .filter(s -> s.getPrice() <= capital) // gets stocks affordable within current capital
                .toList();

        if (this.tradingStyle == TradingStyle.CONSERVATIVE)
            availableStocks = availableStocks.stream()
                    .filter(Stock::isStable) // conservative brokers buy only stable stocks
                    .toList();

        if (availableStocks.isEmpty()) {
            return Optional.empty();
        }

        Stock stock = availableStocks.get(random.nextInt(availableStocks.size()));
        log.info("{} bought {} at price {}", name, stock.getName(), stock.getPrintablePrice());
        stocks.add(stock);
        capital -= stock.getPrice();
        return Optional.of(stock);
    }

    public Optional<Stock> sell() {
        List<Stock> availableStocks = stocks.stream()
                .filter(s -> s.isStable() != tradingStyle.tradeStable()) //aggressive sells stable
                .toList();

        if (this.tradingStyle == TradingStyle.CONSERVATIVE) //conservative sells unstable
            availableStocks = availableStocks.stream()
                    .filter(s -> !s.isStable())
                    .toList();

        if (availableStocks.isEmpty()) {
            return Optional.empty();
        }

        Stock stock = availableStocks.get(random.nextInt(availableStocks.size()));
        log.info("{} is selling {} at price {}", name, stock.getName(), stock.getPrintablePrice());
        stocks.remove(stock);
        capital += stock.getPrice();
        return Optional.of(stock);
    }

    public Double getStockValue() {
        return stocks.stream().mapToDouble(Stock::getPrice).sum();
    }

    public String getName() {
        return name;
    }

    public StockMarket getStockMarket() {
        return stockMarket;
    }

    public List<Stock> getStocks() {
        return stocks;
    }

    public List<ExchangeTransaction> getTransactionHistory() {
        return transactionHistory;
    }

    public CountDownLatch getCountDownLatch() {
        return countDownLatch;
    }

    public TradingStyle getTradingStyle() {
        return tradingStyle;
    }

    public Double getCapital() {
        return capital;
    }

    public Integer getTransactions() {
        return transactions;
    }
}
