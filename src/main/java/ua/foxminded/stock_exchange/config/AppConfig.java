package ua.foxminded.stock_exchange.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {

    private static final Logger log = LoggerFactory.getLogger(AppConfig.class);
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                log.error("Unable to find {}", CONFIG_FILE);
                throw new FileNotFoundException("Configuration file not found: " + CONFIG_FILE);
            }
            properties.load(input);
            log.info("Configuration loaded successfully from {}", CONFIG_FILE);
        } catch (IOException e) {
            log.error("Error loading configuration file: {}", e.getMessage(), e);
            throw new ExceptionInInitializerError("Failed to load configuration: " + e.getMessage());
        }
    }

    private AppConfig() {
        throw new AssertionError("Configuration class cannot be instantiated");
    }

    public static int getBrokerCount() {
        return Integer.parseInt(properties.getProperty("broker.count"));
    }

    public static double getBrokerInitialCapital() {
        return Double.parseDouble(properties.getProperty("broker.initial.capital"));
    }

    public static int getAggressiveBrokerSleepTime() {
        return Integer.parseInt(properties.getProperty("broker.aggressive.sleep.time"));
    }

    public static int getConservativeBrokerSleepTime() {
        return Integer.parseInt(properties.getProperty("broker.conservative.sleep.time"));
    }

    // Stock Market Configuration
    public static String getMarketName() {
        return properties.getProperty("market.name", "Local Stock Exchange");
    }

    public static int getMarketIndexThreshold() {
        return Integer.parseInt(properties.getProperty("market.index.threshold"));
    }

    public static int getMarketThreadPoolSize() {
        return Integer.parseInt(properties.getProperty("market.thread.pool.size"));
    }

    public static int getMarketShutdownTimeoutSeconds() {
        return Integer.parseInt(properties.getProperty("market.shutdown.timeout.seconds"));
    }

    public static int getInitialStockQuantity() {
        return Integer.parseInt(properties.getProperty("market.initial.stock.quantity"));
    }

    // Stock Price Configuration
    public static double getStockBuyPriceModifierMin() {
        return Double.parseDouble(properties.getProperty("stock.buy.price.modifier.min"));
    }

    public static double getStockBuyPriceModifierMax() {
        return Double.parseDouble(properties.getProperty("stock.buy.price.modifier.max"));
    }

    public static double getStockSellPriceModifierMin() {
        return Double.parseDouble(properties.getProperty("stock.sell.price.modifier.min"));
    }

    public static double getStockSellPriceModifierMax() {
        return Double.parseDouble(properties.getProperty("stock.sell.price.modifier.max"));
    }

    public static Double getStockRecoveryFactor() {
        return Double.parseDouble(properties.getProperty("stock.recovery.factor"));
    }

    // Market Events Configuration
    public static double getEventPriceDropMin() {
        return Double.parseDouble(properties.getProperty("event.price.drop.min"));
    }

    public static double getEventPriceDropMax() {
        return Double.parseDouble(properties.getProperty("event.price.drop.max"));
    }

    public static double getEventPriceRiseMin() {
        return Double.parseDouble(properties.getProperty("event.price.rise.min"));
    }

    public static double getEventPriceRiseMax() {
        return Double.parseDouble(properties.getProperty("event.price.rise.max"));
    }

    // Default Values
    public static double getMarketDefaultIndex() {
        return Double.parseDouble(properties.getProperty("market.default.index"));
    }

    public static int getPercentageMultiplier() {
        return Integer.parseInt(properties.getProperty("percentage.multiplier"));
    }

    public static String getDoubleFormatPattern() {
        return properties.getProperty("double.format.pattern", "%.2f");
    }
}

