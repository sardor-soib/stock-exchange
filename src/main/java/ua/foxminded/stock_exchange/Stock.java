package ua.foxminded.stock_exchange;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.foxminded.stock_exchange.config.AppConfig;

import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;

public class Stock {

    private final Logger log = LoggerFactory.getLogger(Stock.class);
    private final String name;
    private final String company;
    private final Double basePrice;
    private final Double recoveryFactor = AppConfig.getStockRecoveryFactor();
    Random random = RandomProvider.random();
    private AtomicReference<Double> price;
    private Integer priceRiseCount = 0;
    private Integer priceDropCount = 0;
    private boolean isStable = true;

    public Stock(String name, String company, Double price) {
        this.name = name;
        this.company = company;
        this.basePrice = price;
        this.price = new AtomicReference<>(price);
    }

    public void updatePrice(Double modifier) {
        price.updateAndGet(p -> p * modifier);
    }

    void applyRecoveryFactor() {
        price.updateAndGet(p -> p * recoveryFactor + basePrice * (1 - recoveryFactor));
        log.info("{} price recovering towards base price: {}", this.name, getPrintablePrice());
    }

    public void stockBought() {
        updatePrice(random.nextDouble(AppConfig.getStockBuyPriceModifierMin(), AppConfig.getStockBuyPriceModifierMax()));
        priceRiseCount++;
        priceDropCount--;
        checkIfStable();
        log.info("{} price increased: {}", this.name, getPrintablePrice());
    }

    public void stockSold() {
        updatePrice(random.nextDouble(AppConfig.getStockSellPriceModifierMin(), AppConfig.getStockSellPriceModifierMax()));
        priceRiseCount--;
        priceDropCount++;
        checkIfStable();
        log.info("{} price dropped: {}", this.name, getPrintablePrice());
    }

    private void checkIfStable() {
        isStable = priceRiseCount >= priceDropCount;
    }

    public boolean isStable() {
        return isStable;
    }

    public void applyEvent(Events event) {
        updatePrice(event.getModifier());
    }

    public String getName() {
        return name;
    }

    public Double getPrice() {
        return price.get();
    }

    public String getPrintablePrice() {
        return DoubleUtil.format(price.get());
    }

    public String getCompany() {
        return company;
    }
}
