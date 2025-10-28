package ua.foxminded.stock_exchange.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.foxminded.stock_exchange.util.DoubleUtil;
import ua.foxminded.stock_exchange.enums.Events;
import ua.foxminded.stock_exchange.enums.ExchangeAction;
import ua.foxminded.stock_exchange.config.AppConfig;
import ua.foxminded.stock_exchange.model.Stock;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class StockMarket {

    private static final Logger log = LoggerFactory.getLogger(StockMarket.class);

    private final String name;
    private final Integer indexThreshold;
    private final ExecutorService executorService = Executors.newFixedThreadPool(AppConfig.getMarketThreadPoolSize());
    private final ScheduledExecutorService scheduledExecutor = Executors.newScheduledThreadPool(1);
    private final List<Stock> allStocks;
    private Double initialIndex;
    private AtomicReference<Double> index;
    private AtomicBoolean isCrashed = new AtomicBoolean(false);
    private AtomicBoolean isClosed = new AtomicBoolean(false);
    private List<Stock> stocks;

    public StockMarket(String name, Integer indexThreshold, List<Stock> stocks) {
        this.name = name;
        this.indexThreshold = indexThreshold;
        this.allStocks = new ArrayList<>(stocks);
        this.stocks = new CopyOnWriteArrayList<>(stocks);
        this.initialIndex = stocks.stream().mapToDouble(Stock::getPrice).average().orElse(AppConfig.getMarketDefaultIndex());
        this.index = new AtomicReference<>(initialIndex);
    }

    public void startTrading(List<Broker> brokers, CountDownLatch countDownLatch, Long tradingDurationSeconds) {

        ScheduledFuture<?> timeoutFuture = null;
        ScheduledFuture<?> eventFuture = null;

        try {
            log.info("Trading started! Market index: {}", DoubleUtil.format(index.get()));

            brokers.forEach(executorService::submit);

            if (tradingDurationSeconds > 0) {
                timeoutFuture = scheduledExecutor.schedule(() -> {
                    isClosed.compareAndSet(false, true);
                    log.warn("Market timeout reached ({}s). Initiating shutdown.", tradingDurationSeconds);
                }, tradingDurationSeconds, TimeUnit.SECONDS);

            }

            eventFuture = scheduledExecutor.scheduleAtFixedRate(
                    this::randomEventOccurs,
                    3, 3, TimeUnit.SECONDS
            );

            countDownLatch.await();
            log.info("All brokers have finished trading.");

        } catch (InterruptedException e) {
            log.info("Trading interrupted.");
            Thread.currentThread().interrupt();
        }finally {
            if (timeoutFuture != null) {
                timeoutFuture.cancel(true);
            }
            if (eventFuture != null) {
                eventFuture.cancel(true);
            }
            shutdown();
            isClosed.set(true);
            log.info("Trading has ended. Final Market Index: {}", DoubleUtil.format(index.get()));
        }
    }

    public void randomEventOccurs() {

        if(!isRunning()) {
            return;
        }

        Events event = Events.getRandomEvent();
        String percentageChange = DoubleUtil.format((event.getModifier() - 1) * AppConfig.getPercentageMultiplier());
        log.info(" External event {} occurred, all stock prices changed to {}%", event, percentageChange);
        allStocks.forEach(stock -> stock.applyEvent(event));
        updateIndex();
    }

    public void updateIndex() {

        Double newIndex = allStocks.stream().mapToDouble(Stock::getPrice).average().orElse(index.get());

        index.set(newIndex);
        log.debug("Market Index updated: {}", DoubleUtil.format(newIndex));

        Double percentageChange = ((initialIndex - newIndex) / initialIndex) * AppConfig.getPercentageMultiplier();

        if (percentageChange >= indexThreshold) {
            isCrashed.set(true);
            log.warn("Stock Market has crashed!");
            log.warn("Index dropped by {}% (threshold: {}%)", DoubleUtil.format(percentageChange), indexThreshold);
            log.warn("Initial Index: {}, Current Index: {}", DoubleUtil.format(initialIndex), DoubleUtil.format(newIndex));
            initialIndex = index.get();
        }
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

    public boolean isRunning() {
        return !isCrashed.get() && !isClosed.get();
    }

    public void shutdown() {
        scheduledExecutor.shutdown();
        executorService.shutdown();

        try {
            if (!scheduledExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduledExecutor.shutdownNow();
            }

            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }

            log.info("Executors shut down successfully.");
        } catch (InterruptedException e) {
            log.error("Shutdown interrupted: {}", e.getMessage());
            scheduledExecutor.shutdownNow();
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public List<Stock> getStocks() {
        return stocks;
    }

    public String getName() {
        return name;
    }

    public Integer getIndexThreshold() {
        return indexThreshold;
    }
}
