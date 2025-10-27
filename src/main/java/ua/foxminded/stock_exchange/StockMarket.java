package ua.foxminded.stock_exchange;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public class StockMarket {

    private static final Logger log = LoggerFactory.getLogger(StockMarket.class);

    private final String name;
    private final Integer indexThreshold;
    private final ExecutorService executorService = Executors.newFixedThreadPool(20);
    CopyOnWriteArrayList<Stock> stocks;
    volatile boolean isCrashed = false;
    private AtomicReference<Double> index;


    public StockMarket(String name, Integer indexThreshold, List<Stock> stocks) {
        this.name = name;
        this.indexThreshold = indexThreshold;
        this.stocks = new CopyOnWriteArrayList<>(stocks);
        updateIndex();
    }

    public void startTrading(List<Broker> brokers) {

        try {
            log.info("Trading started!");

            brokers.forEach(executorService::submit);

            while (!isCrashed) {
                TimeUnit.SECONDS.sleep(5);
                randomEventOccurs();
                Double newIndex = updateIndex();
                log.info("Updated Stock Market index: {}", String.format("%.2f", newIndex));
            }

            shutdown();
            log.info("Stock Market closed");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    public void randomEventOccurs() {
        Events event = Events.getRandomEvent();
        log.info(" External event {} occurred, all stock prices changed to {} modifier", event, event.getModifier());
        stocks.forEach(stock -> stock.applyEvent(event.getModifier()));
    }

    public Double updateIndex() {

        Double newIndex = stocks.stream().mapToDouble(Stock::getPrice).average().orElse(index.get());

        // Check if index has dropped by more than threshold percentage

        double percentageChange = ((index.get() - newIndex) / index.get()) * 100;
        if (percentageChange >= indexThreshold) {
            isCrashed = true;
            log.warn("Stock Market has crashed! Index dropped by {}% (threshold: {}%)", String.format("%.2f", percentageChange), indexThreshold);
            log.warn("Previous index: {}, New index: {}", index, newIndex);
        }
        index = new AtomicReference<>(newIndex);
        return index.get();
    }

    public boolean isCrashed() {
        return isCrashed;
    }

    public void shutdown() {
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            log.info("Shutdown interrupted, forcing shutdown now.");
            Thread.currentThread().interrupt();
        } finally {
            executorService.shutdownNow();
        }
    }

    public String getName() {
        return name;
    }

    public Integer getIndexThreshold() {
        return indexThreshold;
    }
}
