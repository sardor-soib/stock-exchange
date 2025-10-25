package ua.foxminded.stock_exchange;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class StockExchangeApplication {

    private static final Logger logger = LoggerFactory.getLogger(StockExchangeApplication.class);

    public static void main(String[] args) {

        StockMarket stockMarket = new StockMarket(
                "Local Stock Exchange",
                7,
                5,
                20);
        try {
            stockMarket.run();
        } catch (Exception e) {
            logger.error("Stock Exchange App failed to start: {}", e.getMessage(), e);
        }
    }
}
