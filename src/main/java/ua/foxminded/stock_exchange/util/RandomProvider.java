package ua.foxminded.stock_exchange.util;

import java.util.Random;

public final class RandomProvider {
    private static final RandomProvider INSTANCE = new RandomProvider();
    private final Random random;

    private RandomProvider() {
        this.random = new Random();
    }

    public static Random random() {
        return INSTANCE.random;
    }
}