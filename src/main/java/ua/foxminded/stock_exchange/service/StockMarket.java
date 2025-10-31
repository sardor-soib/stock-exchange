package ua.foxminded.stock_exchange.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.foxminded.stock_exchange.config.AppConfig;
import ua.foxminded.stock_exchange.enums.Events;
import ua.foxminded.stock_exchange.enums.ExchangeAction;
import ua.foxminded.stock_exchange.model.Stock;
import ua.foxminded.stock_exchange.util.DoubleUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class StockMarket {

    private static final Logger log = LoggerFactory.getLogger(StockMarket.class);

    private static final Integer THREAD_POOL_SIZE = AppConfig.getMarketThreadPoolSize();
    private static final Double DEFAULT_INDEX = AppConfig.getMarketDefaultIndex();
    private static final Integer EVENT_INTERVAL_SECONDS = AppConfig.getEventIntervalSeconds();
    private static final Integer EVENT_INITIAL_DELAY_SECONDS = AppConfig.getEventInitialDelay();


    private final String name;
    private final Integer indexThreshold;
    private final ExecutorService executorService = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
    private final ScheduledExecutorService scheduledExecutor = Executors.newScheduledThreadPool(1);
    private final List<Stock> allStocks;
    private Double initialIndex;
    private AtomicReference<Double> index;
    private AtomicBoolean isRunning = new AtomicBoolean(true);
    private List<Stock> stocks;

    public StockMarket(String name, Integer indexThreshold, List<Stock> stocks) {
        this.name = name;
        this.indexThreshold = indexThreshold;
        this.allStocks = new ArrayList<>(stocks);
        this.stocks = new CopyOnWriteArrayList<>(stocks);
        this.initialIndex = stocks.stream().mapToDouble(Stock::getPrice).average().orElse(DEFAULT_INDEX);
        this.index = new AtomicReference<>(initialIndex);
    }

    public void startTrading(List<Broker> brokers, CountDownLatch countDownLatch, Long tradingDurationSeconds) {

        Thread.currentThread().setName(this.name);

        ScheduledFuture<?> timeoutFuture = null;
        ScheduledFuture<?> eventFuture = null;

        try {
            log.info("Trading started! Market index: {}", DoubleUtil.format(index.get()));

            brokers.forEach(executorService::submit);

            if (tradingDurationSeconds > 0) {
                timeoutFuture = scheduledExecutor.schedule(() -> {
                    isRunning.compareAndSet(true, false);
                    log.warn("Market timeout reached ({}s). Initiating shutdown.", tradingDurationSeconds);
                }, tradingDurationSeconds, TimeUnit.SECONDS);

            }

            eventFuture = scheduledExecutor.scheduleAtFixedRate(() -> {
                Thread.currentThread().setName("Market-Random-Event-Timer");
                randomEventOccurs();
            }, EVENT_INITIAL_DELAY_SECONDS, EVENT_INTERVAL_SECONDS, TimeUnit.SECONDS);


            countDownLatch.await();
            closeMarket(timeoutFuture, eventFuture);

        } catch (InterruptedException e) {
            log.info("Trading interrupted.");
            Thread.currentThread().interrupt();
        }
    }

    public void randomEventOccurs() {

        if (!isRunning()) {
            return;
        }

        Events event = Events.getRandomEvent();
        String percentageChange = DoubleUtil.format((event.getModifier() - 1) * 100);
        log.info(" External event {} occurred, all stock prices changed to {}%", event, percentageChange);
        allStocks.forEach(stock -> stock.applyEvent(event));
        updateIndex();
    }

    public void updateIndex() {

        Double newIndex = allStocks.stream().mapToDouble(Stock::getPrice).average().orElse(index.get());

        index.set(newIndex);
        log.debug("Market Index updated: {}", DoubleUtil.format(newIndex));

        Double percentageChange = ((initialIndex - newIndex) / initialIndex) * 100;

        if (percentageChange >= indexThreshold) {
            isRunning.compareAndSet(true, false);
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
        return isRunning.get();
    }

    public void closeMarket(ScheduledFuture<?> timeoutFuture, ScheduledFuture<?> eventFuture) throws InterruptedException {

        try {
            if (eventFuture != null && !eventFuture.isDone()) {
                eventFuture.cancel(true);
            }
            if (timeoutFuture != null && !timeoutFuture.isDone()) {
                timeoutFuture.cancel(true);
            }
        } catch (Exception e) {
            log.error("Error cancelling scheduled tasks: {}", e.getMessage());
        }

        log.info("All brokers have finished trading.");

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
            Thread.currentThread().interrupt();
        } finally {
            scheduledExecutor.shutdownNow();
            executorService.shutdownNow();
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
