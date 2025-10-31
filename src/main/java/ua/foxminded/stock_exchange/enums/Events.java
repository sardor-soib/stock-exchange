package ua.foxminded.stock_exchange.enums;

import ua.foxminded.stock_exchange.config.AppConfig;
import ua.foxminded.stock_exchange.util.RandomProvider;

public enum Events {
    PRICE_DROP(RandomProvider.random().nextDouble(AppConfig.getEventPriceDropMin(), 1.0)), //  drop 0 - value%
    PRICE_RISE(RandomProvider.random().nextDouble(1.0, AppConfig.getEventPriceRiseMax())); // rise 0 - value%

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
