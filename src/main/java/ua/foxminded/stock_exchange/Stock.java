package ua.foxminded.stock_exchange;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicReference;

public class Stock {

    private final Logger log = LoggerFactory.getLogger(Stock.class);

    private final String name;
    private final String company;
    private AtomicReference<Double> price;

    public Stock(String name, String company, Double price) {
        this.name = name;
        this.company = company;
        this.price = new AtomicReference<>(price);
    }

    public String getName() {
        return name;
    }

    public Double getPrice() {
        return price.get();
    }

    public String getPrintablePrice() {
        return String.format("%.2f", price.get());
    }

    public void stockBought() {
        price.updateAndGet(p -> p * RandomProvider.random().nextDouble(1, 1.9));
        log.info("Stock price updated: {}", getPrintablePrice());
    }

    public void stockSold() {
        price.updateAndGet(p -> p * RandomProvider.random().nextDouble(0.1, 1));
        log.info("Stock price updated: {}", getPrintablePrice());
    }

    public void applyEvent(Double modifier) {
        price.updateAndGet(p -> p * modifier);
        log.info("Stock price updated due to event: {}", getPrintablePrice());
    }

    public String getCompany(){
        return company;
    }
}
