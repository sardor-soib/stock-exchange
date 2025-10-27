package ua.foxminded.stock_exchange;

public enum Events {
    PRICE_DROP(0.9),
    PRICE_RISE(1.1),
    MARKET_CRASH(0.5),
    MARKET_BOOM(1.5);

    private final Double modifier;

    Events(Double modifier) {
        this.modifier = modifier;
    }

    public static Events getRandomEvent() {
        Events[] events = Events.values();
        int randomIndex = RandomProvider.random().nextInt() * events.length;
        return events[randomIndex];
    }

    public Double getModifier() {
        return modifier;
    }
}
