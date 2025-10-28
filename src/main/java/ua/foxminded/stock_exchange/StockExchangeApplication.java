package ua.foxminded.stock_exchange;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.foxminded.stock_exchange.config.AppConfig;
import ua.foxminded.stock_exchange.enums.Stocks;
import ua.foxminded.stock_exchange.enums.TradingStyle;
import ua.foxminded.stock_exchange.service.Broker;
import ua.foxminded.stock_exchange.service.StockMarket;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.stream.IntStream;

class StockExchangeApplication {

    private static final Logger log = LoggerFactory.getLogger(StockExchangeApplication.class);

    private static final String MARKET_NAME = AppConfig.getMarketName();
    private static final Integer BROKER_COUNT = AppConfig.getBrokerCount();
    private static final Double BROKER_CAPITAL = AppConfig.getBrokerInitialCapital();
    private static final Integer INDEX_THRESHOLD = AppConfig.getMarketIndexThreshold();
    private static final Integer INITIAL_STOCK_QUANTITY = AppConfig.getInitialStockQuantity();
    private static final Long MARKET_TRADING_DURATION_SECONDS = AppConfig.getMarketTradingDurationSeconds();

    private static final CountDownLatch COUNT_DOWN_LATCH = new CountDownLatch(BROKER_COUNT);

    public static void main(String[] args) {

        try {
            StockMarket stockMarket = new StockMarket(
                    MARKET_NAME,
                    INDEX_THRESHOLD,
                    Stocks.getStocksList(INITIAL_STOCK_QUANTITY)
            );
            log.info("Stock Market '{}' initialized with index threshold of {}%", stockMarket.getName(), stockMarket.getIndexThreshold());

            List<Broker> brokers = initializeBrokers(stockMarket);

            stockMarket.startTrading(brokers, COUNT_DOWN_LATCH, MARKET_TRADING_DURATION_SECONDS);

        } catch (Exception e) {
            log.error("Stock Exchange App failed to start: {}", e.getMessage(), e);
        }
    }

    public static List<Broker> initializeBrokers(StockMarket stockMarket) {
        return IntStream.range(0, BROKER_COUNT)
                .mapToObj(i -> new Broker(
                        "Broker-" + i,
                        BROKER_CAPITAL,
                        stockMarket,
                        TradingStyle.getRandomTradeStyle(),
                        COUNT_DOWN_LATCH
                )).toList();
    }
}
