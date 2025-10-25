package ua.foxminded.stock_exchange;

import java.util.Random;

public class Stock {

    private static final Random random = new Random();

    private final String name;
    private final String company;
    private Double price;

    public Stock(String name, String company, Double price) {
        this.name = name;
        this.company = company;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public Double getPrice() {
        return price;
    }

    public void updatePriceOnBuy() {
        price = price * random.nextDouble(1, 1.9);
    }

    public void updatePriceOnSell() {
        price = price * random.nextDouble(0.1, 1);
    }
}
