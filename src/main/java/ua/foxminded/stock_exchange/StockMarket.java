package ua.foxminded.stock_exchange;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.concurrent.*;
import java.util.stream.IntStream;

public class StockMarket {

    private static final Logger log = LoggerFactory.getLogger(StockMarket.class);
    private static final Integer MAX_BROKER_TRANSACTIONS = 20;

    private final String name;
    private final Integer indexThreshold;
    private final Integer initialStockTypeCount;
    private final Integer brokerCount;
    private final ExecutorService executorService = new ThreadPoolExecutor(
            5,
            20,
            60L,
            TimeUnit.SECONDS,
            new SynchronousQueue<>()
    );

    CopyOnWriteArrayList<Stock> stocks = new CopyOnWriteArrayList<>();
    private double index;
    private boolean isCrashed;

    public StockMarket(String name, Integer indexThreshold, Integer initialStockTypeCount, Integer brokerCount) {
        this.name = name;
        this.indexThreshold = indexThreshold;
        this.initialStockTypeCount = initialStockTypeCount;
        this.brokerCount = brokerCount;
    }

    public void run() {
        log.info("Starting Stock Market: {}", name);

        initializeStocks();
        log.info("Stocks in the market: {}", stocks.size());

        initializeBrokers();
        log.info("Brokers initialized: {}", brokerCount);

        updateIndex();
        log.info("Initial Stock Market index: {}", index);

        while (!isCrashed) {
            updateIndex();
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        executorService.shutdown();
        log.info("Stock Market closed");
    }

    public void initializeStocks() {
        stocks.addAll(
                Arrays.stream(Stocks.values())
                        .flatMap(stockEnum -> IntStream.range(0, initialStockTypeCount)
                                .mapToObj(i -> new Stock(
                                        stockEnum.toString(),
                                        stockEnum.getCompany(),
                                        stockEnum.getPrice()
                                )))
                        .toList()
        );
    }

    public void initializeBrokers() {
        IntStream.rangeClosed(1, brokerCount)
                .mapToObj(i -> new Broker(
                        "Broker-" + i,
                        this,
                        MAX_BROKER_TRANSACTIONS
                ))
                .forEach(executorService::submit);
    }

    public void updateIndex() {
        double newIndex = stocks.stream().mapToDouble(Stock::getPrice).average().orElse(index);

        // Check if index has dropped by more than threshold percentage

        double percentageChange = ((index - newIndex) / index) * 100;
        if (percentageChange >= indexThreshold) {
            isCrashed = true;
            log.warn("Stock Market has crashed! Index dropped by {}% (threshold: {}%)", String.format("%.2f", percentageChange), indexThreshold);
            log.warn("Previous index: {}, New index: {}", index, newIndex);
        }

        index = newIndex;
        log.info("Stock Market index updated to {}", index);
        log.info("Available stocks: {}", stocks.size());
    }

    public boolean isCrashed() {
        return isCrashed;
    }
}
