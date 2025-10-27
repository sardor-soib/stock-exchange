package ua.foxminded.stock_exchange;

import ua.foxminded.stock_exchange.config.AppConfig;

public enum Events {
    PRICE_DROP(RandomProvider.random().nextDouble(AppConfig.getEventPriceDropMin(), AppConfig.getEventPriceDropMax())), // drop 1-5%
    PRICE_RISE(RandomProvider.random().nextDouble(AppConfig.getEventPriceRiseMin(), AppConfig.getEventPriceRiseMax())); // rise 1-5%

    private final Double modifier;

    Events(Double modifier) {
        this.modifier = modifier;
    }

    public static Events getRandomEvent() {
        Events[] events = Events.values();
        int randomIndex = RandomProvider.random().nextInt(0, events.length);
        return events[randomIndex];
    }

    public Double getModifier() {
        return modifier;
    }
}
