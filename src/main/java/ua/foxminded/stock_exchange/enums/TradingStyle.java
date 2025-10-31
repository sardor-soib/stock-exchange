package ua.foxminded.stock_exchange.enums;

import ua.foxminded.stock_exchange.config.AppConfig;
import ua.foxminded.stock_exchange.util.RandomProvider;

public enum TradingStyle {
    AGGRESSIVE(AppConfig.getBrokerMinSleepTime(), AppConfig.getAggressiveBrokerSleepTime(), false),
    CONSERVATIVE(AppConfig.getBrokerMinSleepTime(), AppConfig.getConservativeBrokerSleepTime(), true);

    private final Integer minSleepTime;
    private final Integer maxSleepTime;
    private final boolean tradeStable;

    TradingStyle(Integer minSleepTime, Integer maxSleepTime, boolean tradeVolatile) {
        this.minSleepTime = minSleepTime;
        this.maxSleepTime = maxSleepTime;
        this.tradeStable = tradeVolatile;
    }

    public static TradingStyle getRandomTradeStyle() {
        return RandomProvider.random().nextBoolean() ? AGGRESSIVE : CONSERVATIVE;
    }

    public Integer getTimeToWait() {
        return RandomProvider.random().nextInt(minSleepTime, maxSleepTime);
    }

    public boolean tradeStable() {
        return tradeStable;
    }
}
