package ua.foxminded.stock_exchange;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.IntStream;

class StockExchangeApplication {

    private static final Logger log = LoggerFactory.getLogger(StockExchangeApplication.class);

    public static void main(String[] args) {

        try {
            StockMarket stockMarket = new StockMarket("Local Stock Exchange", 10, Stocks.getStocksList(50));
            log.info("Stock Market '{}' initialized with index threshold of {}%", stockMarket.getName(), stockMarket.getIndexThreshold());

            List<Broker> brokers = initializeBrokers(20, 10000.00, stockMarket);

            stockMarket.startTrading(brokers);

        } catch (Exception e) {
            log.error("Stock Exchange App failed to start: {}", e.getMessage(), e);
        }
    }

    public static List<Broker> initializeBrokers(Integer count, Double initialBrokerCapital, StockMarket stockMarket) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> new Broker(
                        "Broker-" + i,
                        initialBrokerCapital,
                        stockMarket
                )).toList();
    }
}
