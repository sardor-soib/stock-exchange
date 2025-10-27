package ua.foxminded.stock_exchange;

public enum TradingStyle {
    AGGRESSIVE(100, 1.1, 0.9),
    CONSERVATIVE(1000, 1.5, 0.5);

    private final Integer timetoWait;
    private final Double buyCondition;
    private final Double sellCondition;


    TradingStyle(Integer timeToWait, Double buyCondition, Double sellCondition) {
        this.timetoWait = timeToWait;
        this.buyCondition = buyCondition;
        this.sellCondition = sellCondition;
    }

    public Integer getTimetoWait() {
        return timetoWait;
    }

    public Double getBuyCondition() {
        return buyCondition;
    }

    public Double getSellCondition() {
        return sellCondition;
    }
}
