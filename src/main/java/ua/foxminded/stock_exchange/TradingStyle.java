package ua.foxminded.stock_exchange;

import ua.foxminded.stock_exchange.config.AppConfig;

public enum TradingStyle {
    AGGRESSIVE(RandomProvider.random().nextInt(AppConfig.getAggressiveBrokerSleepTime()), false),
    CONSERVATIVE(RandomProvider.random().nextInt(AppConfig.getConservativeBrokerSleepTime()), true);

    private final Integer timeToWait;
    private final boolean tradeStable;

    TradingStyle(Integer timeToWait, boolean tradeVolatile) {
        this.timeToWait = timeToWait;
        this.tradeStable = tradeVolatile;
    }

    public static TradingStyle getRandomTradeStyle() {
        return RandomProvider.random().nextBoolean() ? AGGRESSIVE : CONSERVATIVE;
    }

    public Integer getTimeToWait() {
        return timeToWait;
    }

    public boolean tradeStable() {
        return tradeStable;
    }
}
