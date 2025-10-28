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
    private static final Integer BROKER_COUNT = AppConfig.getBrokerCount();
    private static final Double BROKER_CAPITAL = AppConfig.getBrokerInitialCapital();
    private static final CountDownLatch countDownLatch = new CountDownLatch(BROKER_COUNT);

    public static void main(String[] args) {

        try {
            StockMarket stockMarket = new StockMarket(
                    AppConfig.getMarketName(),
                    AppConfig.getMarketIndexThreshold(),
                    Stocks.getStocksList(AppConfig.getInitialStockQuantity())
            );
            log.info("Stock Market '{}' initialized with index threshold of {}%", stockMarket.getName(), stockMarket.getIndexThreshold());

            List<Broker> brokers = initializeBrokers(BROKER_COUNT, BROKER_CAPITAL, stockMarket, countDownLatch);

            stockMarket.startTrading(brokers, countDownLatch, AppConfig.getMarketTradingDurationSeconds());

        } catch (Exception e) {
            log.error("Stock Exchange App failed to start: {}", e.getMessage(), e);
        }
    }

    public static List<Broker> initializeBrokers(Integer count, Double initialBrokerCapital, StockMarket stockMarket, CountDownLatch countDownLatch) {
        return IntStream.range(1, count)
                .mapToObj(i -> new Broker(
                        "Broker-" + i,
                        initialBrokerCapital,
                        stockMarket,
                        TradingStyle.getRandomTradeStyle(),
                        countDownLatch
                )).toList();
    }
}
