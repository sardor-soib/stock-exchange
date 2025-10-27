package ua.foxminded.stock_exchange;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.foxminded.stock_exchange.config.AppConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

public class StockMarket {

    private static final Logger log = LoggerFactory.getLogger(StockMarket.class);

    private final String name;
    private final Integer indexThreshold;
    private final ExecutorService executorService = Executors.newFixedThreadPool(AppConfig.getMarketThreadPoolSize());
    private final List<Stock> allStocks;
    CopyOnWriteArrayList<Stock> stocks;
    volatile boolean isCrashed = false;
    private Double initialIndex;
    private AtomicReference<Double> index = new AtomicReference<>(AppConfig.getMarketDefaultIndex());

    public StockMarket(String name, Integer indexThreshold, List<Stock> stocks) {
        this.name = name;
        this.indexThreshold = indexThreshold;
        this.allStocks = new ArrayList<>(stocks);
        this.stocks = new CopyOnWriteArrayList<>(stocks);
        this.initialIndex = stocks.stream().mapToDouble(Stock::getPrice).average().orElse(AppConfig.getMarketDefaultIndex());
        this.index.set(initialIndex);
    }

    public void startTrading(List<Broker> brokers, CountDownLatch countDownLatch) {

        try {
            log.info("Trading started! Market index: {}", DoubleUtil.format(index.get()));

            brokers.forEach(executorService::submit);

            while (!isCrashed) {
                TimeUnit.SECONDS.sleep(3);
                randomEventOccurs();
                Double newIndex = updateIndex();
                log.info("Market Index updated: {}", DoubleUtil.format(newIndex));
            }
            countDownLatch.await();
            shutdown();
            log.info("Stock Market closed");
        } catch (InterruptedException e) {
            log.info("Trading interrupted, shutting down.");
            Thread.currentThread().interrupt();
        }
    }

    public void randomEventOccurs() {
        Events event = Events.getRandomEvent();
        String percentageChange = DoubleUtil.format((event.getModifier() - 1) * AppConfig.getPercentageMultiplier());
        log.info(" External event {} occurred, all stock prices changed to {}%", event, percentageChange);
        allStocks.forEach(stock -> stock.applyEvent(event));
    }

    public Double updateIndex() {

        Double newIndex = allStocks.stream().mapToDouble(Stock::getPrice).average().orElse(index.get());

        index.set(newIndex);

        Double percentageChange = ((initialIndex - newIndex) / initialIndex) * AppConfig.getPercentageMultiplier();

        if (percentageChange >= indexThreshold) {
            isCrashed = true;
            log.warn("Stock Market has crashed!");
            log.warn("Index dropped by {}% (threshold: {}%)", DoubleUtil.format(percentageChange), indexThreshold);
            log.warn("Initial Index: {}, Current Index: {}", DoubleUtil.format(initialIndex), DoubleUtil.format(newIndex));
            initialIndex = index.get();
        }

        return newIndex;
    }

    public void registerOperation(ExchangeAction action, Stock stock) {
        if (action == ExchangeAction.BUY) {
            stocks.remove(stock);
            stock.stockBought();  // Price increases after purchase
        } else if (action == ExchangeAction.SELL) {
            stocks.add(stock);
            stock.stockSold();  // Price decreases after sale
        }
        updateIndex();
    }

    public boolean isCrashed() {
        return isCrashed;
    }

    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(AppConfig.getMarketShutdownTimeoutSeconds(), TimeUnit.SECONDS)) {
                log.warn("Executor did not terminate in time, forcing shutdown.");
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            log.info("Shutdown interrupted, forcing shutdown now.");
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public String getName() {
        return name;
    }

    public Integer getIndexThreshold() {
        return indexThreshold;
    }
}
